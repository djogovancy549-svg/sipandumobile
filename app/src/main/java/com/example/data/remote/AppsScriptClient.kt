package com.example.data.remote

import com.example.data.local.ComplaintEntity
import com.example.data.local.DiscussionEntity
import com.example.security.SecurityGuard
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.ConnectionSpec
import okhttp3.FormBody
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

data class SubmitComplaintResponse(
    val status: String,
    val message: String,
    val aiReply: String? = null
)

data class FeedSyncResult(
    val complaints: List<ComplaintEntity>,
    val discussions: List<DiscussionEntity>
)

object AppsScriptClient {
    const val DEFAULT_APPS_SCRIPT_URL =
        "https://script.google.com/macros/s/AKfycbzrzPJj76qLWu3d_7nFrVIPpeRSe5NrAbxeTkQqskBzboKvLZqMoXbA_aZkxaEijGmY/exec"

    private val client = OkHttpClient.Builder()
        .connectTimeout(20, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .cache(null)
        .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
        .addNetworkInterceptor { chain ->
            val request = chain.request()
            if (!request.isHttps) {
                throw IOException("Koneksi non-HTTPS diblokir oleh kebijakan keamanan.")
            }
            val host = request.url.host
            if (!SecurityGuard.isAllowedRedirectHost(host)) {
                if (host.contains("accounts.google.com", ignoreCase = true)) {
                    throw IOException("Web App Apps Script meminta login Google. Pastikan akses deployment diatur ke 'Anyone'.")
                }
                throw IOException("Redirect ke domain tidak tepercaya ($host) diblokir demi keamanan.")
            }
            chain.proceed(request)
        }
        .build()

    private fun validateUrl(webAppUrl: String): String {
        val candidate = webAppUrl.trim().ifBlank { DEFAULT_APPS_SCRIPT_URL }
        return SecurityGuard.validateAppsScriptUrl(candidate).getOrThrow()
    }

    private fun currentBulanTahun(): String {
        val bulanNama = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agu", "Sep", "Okt", "Nov", "Des")
        val cal = Calendar.getInstance()
        return "${bulanNama[cal.get(Calendar.MONTH)]} ${cal.get(Calendar.YEAR)}"
    }

    internal fun mapSheetStatus(rawStatus: String): String {
        val upper = rawStatus.trim().uppercase(Locale.getDefault())
        return when {
            upper.contains("SELESAI") -> "Selesai Ditindaklanjuti"
            upper.contains("DITOLAK") -> "Tidak Memenuhi Kriteria"
            upper.contains("MENUNGGU") -> "Menunggu Verifikasi"
            upper.contains("PROSES") -> "Sedang Diproses"
            rawStatus.isNotBlank() -> SecurityGuard.sanitizeText(rawStatus, 60)
            else -> "Sedang Diproses"
        }
    }

    internal fun extractLocationAndMessage(rawPesan: String): Pair<String, String> {
        val trimmed = SecurityGuard.sanitizeText(rawPesan, SecurityGuard.MAX_DESCRIPTION_LENGTH + 120)
        val regex = Regex("""^\[Lokasi:\s*(.*?)\]\s*(.*)$""", RegexOption.DOT_MATCHES_ALL)
        val match = regex.find(trimmed)
        return if (match != null) {
            val loc = SecurityGuard.sanitizeText(match.groupValues[1], SecurityGuard.MAX_LOCATION_LENGTH)
                .ifBlank { "Tidak Disebutkan" }
            val body = SecurityGuard.sanitizeText(match.groupValues[2], SecurityGuard.MAX_DESCRIPTION_LENGTH)
                .ifBlank { trimmed }
            loc to body
        } else {
            "RSUD Aeramo" to trimmed
        }
    }

    internal fun parseDiscussionsFromJawaban(ticketNumber: String, rawJawaban: String): List<DiscussionEntity> {
        if (rawJawaban.isBlank()) return emptyList()
        val processed = rawJawaban.replace("\\n\\n", "\n\n")
        val chunks = processed.split("\n\n").map { it.trim() }.filter { it.isNotBlank() }
        val regExp = Regex("""^\[(.*?)\]\s*(.*)$""", RegexOption.DOT_MATCHES_ALL)
        val dateFormat = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        val baseTime = System.currentTimeMillis() - (chunks.size * 60_000L)

        return chunks.mapIndexed { index, item ->
            val match = regExp.find(item)
            if (match != null) {
                val dateLabel = SecurityGuard.sanitizeText(match.groupValues[1], 40)
                val rawBody = SecurityGuard.sanitizeText(
                    match.groupValues[2].split(" | IMG: ")[0],
                    SecurityGuard.MAX_REPLY_LENGTH
                )
                val parsedTs = runCatching {
                    dateFormat.parse(dateLabel)?.time
                }.getOrNull() ?: (baseTime + index * 60_000L)

                DiscussionEntity(
                    ticketNumber = ticketNumber,
                    senderName = if (dateLabel.isNotBlank()) "Tanggapan RS ($dateLabel)" else "Petugas RSUD",
                    isHospitalStaff = true,
                    message = rawBody.ifBlank { SecurityGuard.sanitizeText(item, SecurityGuard.MAX_REPLY_LENGTH) },
                    timestamp = parsedTs
                )
            } else {
                DiscussionEntity(
                    ticketNumber = ticketNumber,
                    senderName = "Tanggapan RSUD",
                    isHospitalStaff = true,
                    message = SecurityGuard.sanitizeText(item.split(" | IMG: ")[0], SecurityGuard.MAX_REPLY_LENGTH),
                    timestamp = baseTime + index * 60_000L
                )
            }
        }
    }

    suspend fun submitComplaint(
        webAppUrl: String,
        nama: String,
        kategori: String,
        ruangan: String,
        detail: String
    ): Result<SubmitComplaintResponse> = withContext(Dispatchers.IO) {
        try {
            val cleanUrl = validateUrl(webAppUrl)
            val effectiveName = SecurityGuard.sanitizeForSheet(
                nama.trim().ifBlank { "Anonim" },
                SecurityGuard.MAX_NAME_LENGTH
            )
            val effectiveCategory = SecurityGuard.sanitizeForSheet(
                kategori.trim().ifBlank { "Umum" },
                SecurityGuard.MAX_TITLE_LENGTH
            )
            val effectiveRoom = SecurityGuard.sanitizeText(
                ruangan.trim().ifBlank { "Tidak Disebutkan" },
                SecurityGuard.MAX_LOCATION_LENGTH
            )
            val cleanDetail = SecurityGuard.sanitizeText(detail, SecurityGuard.MAX_DESCRIPTION_LENGTH)
            val formattedLaporan = SecurityGuard.sanitizeForSheet(
                "[Lokasi: $effectiveRoom]\n\n$cleanDetail",
                SecurityGuard.MAX_DESCRIPTION_LENGTH + 120
            )

            val formBody = FormBody.Builder()
                .add("action", "submit")
                .add("nama", effectiveName)
                .add("kategori", effectiveCategory)
                .add("laporan", formattedLaporan)
                .add("pesan", formattedLaporan)
                .build()

            val request = Request.Builder()
                .url(cleanUrl)
                .post(formBody)
                .header("Accept", "application/json")
                .header("Cache-Control", "no-store")
                .build()

            client.newCall(request).execute().use { response ->
                val finalHost = response.request.url.host
                if (!SecurityGuard.isAllowedRedirectHost(finalHost)) {
                    return@withContext Result.failure(
                        Exception("Koneksi diarahkan ke host tidak dikenal dan diblokir demi keamanan.")
                    )
                }

                if (!response.isSuccessful && response.code != 302) {
                    return@withContext Result.failure(Exception("HTTP Error: ${response.code}"))
                }

                val responseBody = response.body?.string()?.trim() ?: ""
                if (responseBody.isBlank()) {
                    return@withContext Result.success(
                        SubmitComplaintResponse(
                            status = "success",
                            message = "Laporan berhasil dikirim ke Google Sheet!"
                        )
                    )
                }

                return@withContext try {
                    val json = JSONObject(responseBody)
                    val status = json.optString("status", "")
                    if (status.equals("success", ignoreCase = true) || json.optBoolean("success", false)) {
                        val msg = SecurityGuard.sanitizeText(
                            json.optString("message", "Laporan berhasil dikirim ke Google Sheet!"),
                            300
                        )
                        val aiReply = json.optString("ai_reply", "")
                            .takeIf { it.isNotBlank() && it != "null" }
                            ?.let { SecurityGuard.sanitizeText(it, SecurityGuard.MAX_REPLY_LENGTH) }
                        Result.success(SubmitComplaintResponse("success", msg, aiReply))
                    } else {
                        val errMsg = SecurityGuard.sanitizeText(
                            json.optString("message", json.optString("error", "Gagal memproses data di server.")),
                            300
                        )
                        Result.failure(Exception(errMsg))
                    }
                } catch (_: Exception) {
                    if (responseBody.contains("ServiceLogin", ignoreCase = true) ||
                        responseBody.contains("Script function not found", ignoreCase = true)
                    ) {
                        Result.failure(Exception("Web App Apps Script mengembalikan halaman error/login."))
                    } else {
                        Result.success(
                            SubmitComplaintResponse(
                                status = "success",
                                message = "Laporan berhasil dikirim ke Google Sheet!"
                            )
                        )
                    }
                }
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun replyComplaint(
        webAppUrl: String,
        id: String,
        pesan: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val cleanUrl = validateUrl(webAppUrl)
            val cleanId = SecurityGuard.sanitizeText(id, 40)
            val cleanPesan = SecurityGuard.sanitizeForSheet(pesan, SecurityGuard.MAX_REPLY_LENGTH)

            val formBody = FormBody.Builder()
                .add("action", "reply")
                .add("id", cleanId)
                .add("pesan", cleanPesan)
                .build()

            val request = Request.Builder()
                .url(cleanUrl)
                .post(formBody)
                .header("Accept", "application/json")
                .header("Cache-Control", "no-store")
                .build()

            client.newCall(request).execute().use { response ->
                val finalHost = response.request.url.host
                if (!SecurityGuard.isAllowedRedirectHost(finalHost)) {
                    return@withContext Result.failure(
                        Exception("Koneksi diarahkan ke host tidak dikenal dan diblokir demi keamanan.")
                    )
                }

                if (!response.isSuccessful && response.code != 302) {
                    return@withContext Result.failure(Exception("HTTP Error: ${response.code}"))
                }
                val responseBody = response.body?.string()?.trim() ?: ""
                if (responseBody.isNotBlank()) {
                    try {
                        val json = JSONObject(responseBody)
                        val status = json.optString("status", "")
                        if (status.equals("error", ignoreCase = true)) {
                            val errMsg = SecurityGuard.sanitizeText(
                                json.optString("message", "Gagal mengirim balasan."),
                                300
                            )
                            return@withContext Result.failure(Exception(errMsg))
                        }
                        val msg = SecurityGuard.sanitizeText(json.optString("message", ""), 300)
                        if (msg.isNotBlank()) return@withContext Result.success(msg)
                    } catch (_: Exception) {
                        if (responseBody.contains("ServiceLogin", ignoreCase = true)) {
                            return@withContext Result.failure(Exception("Web App Apps Script meminta login Google."))
                        }
                    }
                }
                Result.success("Balasan berhasil dikirim ke Google Sheet!")
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchFeed(webAppUrl: String): Result<FeedSyncResult> = withContext(Dispatchers.IO) {
        try {
            val cleanUrl = validateUrl(webAppUrl)
            val feedUrl = if (cleanUrl.contains("?")) "$cleanUrl&action=getFeed" else "$cleanUrl?action=getFeed"

            val request = Request.Builder()
                .url(feedUrl)
                .get()
                .header("Accept", "application/json")
                .header("Cache-Control", "no-store")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful && response.code != 302) {
                    return@withContext Result.failure(Exception("HTTP Error: ${response.code}"))
                }

                val responseBody = response.body?.string() ?: ""
                if (responseBody.isBlank()) {
                    return@withContext Result.failure(Exception("Respons dari Google Apps Script kosong"))
                }

                val json = JSONObject(responseBody)
                val statusStr = json.optString("status", "")
                if (!statusStr.equals("success", ignoreCase = true)) {
                    val errorMsg = SecurityGuard.sanitizeText(
                        json.optString("message", "Gagal memuat papan transparansi"),
                        300
                    )
                    return@withContext Result.failure(Exception(errorMsg))
                }

                val dataArray = json.optJSONArray("data") ?: return@withContext Result.success(
                    FeedSyncResult(emptyList(), emptyList())
                )

                val complaints = mutableListOf<ComplaintEntity>()
                val discussions = mutableListOf<DiscussionEntity>()
                val bulanTahun = currentBulanTahun()
                val now = System.currentTimeMillis()
                val dateStr = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(now)
                val timeStr = SimpleDateFormat("HH:mm 'WIB'", Locale("id", "ID")).format(now)

                for (i in 0 until dataArray.length()) {
                    val item = dataArray.optJSONObject(i) ?: continue
                    val rawId = SecurityGuard.sanitizeText(item.optString("id", ""), 40)
                    val id = rawId.ifBlank { "SHEET-${i + 1}" }

                    val rawNama = SecurityGuard.sanitizeText(item.optString("nama", ""), SecurityGuard.MAX_NAME_LENGTH)
                    val isAnon = rawNama.isBlank() || rawNama.equals("Anonim", ignoreCase = true)
                    val nama = if (isAnon) "Anonim" else rawNama
                    val kategori = SecurityGuard.sanitizeText(
                        item.optString("kategori", "Umum"),
                        SecurityGuard.MAX_TITLE_LENGTH
                    ).ifBlank { "Umum" }
                    val rawPesan = SecurityGuard.sanitizeText(
                        item.optString("pesan", ""),
                        SecurityGuard.MAX_DESCRIPTION_LENGTH + 120
                    )
                    val (location, cleanMessage) = extractLocationAndMessage(rawPesan)

                    val firstLine = cleanMessage.lines().firstOrNull { it.isNotBlank() } ?: cleanMessage
                    val title = if (firstLine.length > 72) firstLine.take(69) + "..." else firstLine.ifBlank { "Laporan $kategori" }

                    val rawStatus = item.optString("status", "PROSES")
                    val mappedStatus = mapSheetStatus(rawStatus)
                    val rawJawaban = SecurityGuard.sanitizeText(
                        item.optString("jawaban", "").replace("\\n\\n", "\n\n"),
                        SecurityGuard.MAX_DESCRIPTION_LENGTH
                    )

                    val itemTimestamp = now - (i * 60_000L)
                    complaints.add(
                        ComplaintEntity(
                            ticketNumber = id,
                            reporterName = nama,
                            category = kategori,
                            title = title,
                            description = cleanMessage.ifBlank { rawPesan },
                            responseType = if (rawJawaban.isNotBlank()) "Tanggapan RS" else "",
                            officialResponse = rawJawaban.ifBlank { "Laporan sudah masuk ke server Google Sheet dan sedang diproses oleh petugas." },
                            timeStamp = itemTimestamp,
                            bulanTahun = bulanTahun,
                            isArchived = false,
                            location = location,
                            urgency = "Sedang (Kendala Layanan)",
                            incidentDate = dateStr,
                            incidentTime = timeStr,
                            isAnonymous = isAnon,
                            status = mappedStatus,
                            assignedUnit = "Unit Pengaduan Masyarakat (UPM) RSUD",
                            createdAt = itemTimestamp,
                            updatedAt = itemTimestamp
                        )
                    )

                    if (rawJawaban.isNotBlank()) {
                        discussions.addAll(parseDiscussionsFromJawaban(id, rawJawaban))
                    }
                }

                Result.success(FeedSyncResult(complaints, discussions))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun fetchDashboardData(webAppUrl: String): Result<List<ComplaintEntity>> = withContext(Dispatchers.IO) {
        try {
            val cleanUrl = validateUrl(webAppUrl)
            val request = Request.Builder()
                .url(cleanUrl)
                .header("Accept", "application/json")
                .header("Cache-Control", "no-store")
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext Result.failure(Exception("HTTP Error: ${response.code}"))
                }

                val responseBody = response.body?.string() ?: ""
                if (responseBody.isBlank()) {
                    return@withContext Result.failure(Exception("Respons dari Google Apps Script kosong"))
                }

                val json = JSONObject(responseBody)
                val success = json.optBoolean("success", false)
                if (!success) {
                    val errorMsg = SecurityGuard.sanitizeText(
                        json.optString("error", "Gagal memuat data dari spreadsheet"),
                        300
                    )
                    return@withContext Result.failure(Exception(errorMsg))
                }

                val tableArray = json.optJSONArray("tableData") ?: return@withContext Result.success(emptyList())
                val list = mutableListOf<ComplaintEntity>()

                for (i in 0 until tableArray.length()) {
                    val item = tableArray.getJSONObject(i)
                    val id = SecurityGuard.sanitizeText(item.optString("id", ""), 40)
                    if (id.isBlank()) continue

                    val nama = SecurityGuard.sanitizeText(
                        item.optString("nama", "Anonim"),
                        SecurityGuard.MAX_NAME_LENGTH
                    ).ifBlank { "Anonim" }
                    val jenisAduan = SecurityGuard.sanitizeText(
                        item.optString("jenisAduan", "Lainnya"),
                        SecurityGuard.MAX_TITLE_LENGTH
                    ).ifBlank { "Lainnya" }
                    val hal = SecurityGuard.sanitizeText(item.optString("hal", ""), SecurityGuard.MAX_TITLE_LENGTH)
                    val isi = SecurityGuard.sanitizeText(item.optString("isi", ""), SecurityGuard.MAX_DESCRIPTION_LENGTH)
                    val jenisJawaban = SecurityGuard.sanitizeText(item.optString("jenisJawaban", ""), 60)
                    val jawaban = SecurityGuard.sanitizeText(item.optString("jawaban", ""), SecurityGuard.MAX_DESCRIPTION_LENGTH)
                    val bulanTahun = SecurityGuard.sanitizeText(item.optString("bulanTahun", ""), 30)
                    val tanggalRaw = item.optLong("tanggalRaw", System.currentTimeMillis())

                    list.add(
                        ComplaintEntity(
                            ticketNumber = id,
                            reporterName = nama,
                            category = jenisAduan,
                            title = hal,
                            description = isi,
                            responseType = jenisJawaban,
                            officialResponse = jawaban,
                            timeStamp = tanggalRaw,
                            bulanTahun = bulanTahun,
                            isArchived = true,
                            status = if (jenisJawaban.isNotBlank()) "Selesai Ditindaklanjuti" else "Sedang Diproses",
                            assignedUnit = "Unit Pengaduan Masyarakat (UPM) RSUD",
                            createdAt = tanggalRaw,
                            updatedAt = tanggalRaw
                        )
                    )
                }

                Result.success(list)
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
