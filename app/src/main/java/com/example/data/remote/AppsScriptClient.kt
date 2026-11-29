package com.example.data.remote

import com.example.data.local.ComplaintEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object AppsScriptClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .followRedirects(true)
        .followSslRedirects(true)
        .build()

    suspend fun fetchDashboardData(webAppUrl: String): Result<List<ComplaintEntity>> = withContext(Dispatchers.IO) {
        try {
            val cleanUrl = webAppUrl.trim()
            if (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://")) {
                return@withContext Result.failure(IllegalArgumentException("URL harus diawali dengan https://"))
            }

            val request = Request.Builder()
                .url(cleanUrl)
                .header("Accept", "application/json")
                .build()

            val response = client.newCall(request).execute()
            if (!response.isSuccessful) {
                return@withContext Result.failure(Exception("HTTP Error: ${response.code}"))
            }

            val responseBody = response.body?.string() ?: ""
            if (responseBody.isBlank()) {
                return@withContext Result.failure(Exception("Respons dari Google Apps Script kosong"))
            }

            // Parse JSON response matching getDashboardData()
            val json = JSONObject(responseBody)
            val success = json.optBoolean("success", false)
            if (!success) {
                val errorMsg = json.optString("error", "Gagal memuat data dari spreadsheet")
                return@withContext Result.failure(Exception(errorMsg))
            }

            val tableArray = json.optJSONArray("tableData") ?: return@withContext Result.success(emptyList())
            val list = mutableListOf<ComplaintEntity>()

            for (i in 0 until tableArray.length()) {
                val item = tableArray.getJSONObject(i)
                val id = item.optString("id", "")
                if (id.isBlank()) continue

                val nama = item.optString("nama", "Anonim")
                val jenisAduan = item.optString("jenisAduan", "Lainnya")
                val hal = item.optString("hal", "")
                val isi = item.optString("isi", "")
                val jenisJawaban = item.optString("jenisJawaban", "")
                val jawaban = item.optString("jawaban", "")
                val bulanTahun = item.optString("bulanTahun", "")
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
                        isArchived = true, // Semua item dari Master_Arsip di Apps Script berstatus arsip
                        status = if (jenisJawaban.isNotBlank()) "Selesai Ditindaklanjuti" else "Sedang Diproses",
                        assignedUnit = "Unit Pengaduan Masyarakat (UPM) RSUD",
                        createdAt = tanggalRaw,
                        updatedAt = tanggalRaw
                    )
                )
            }

            Result.success(list)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
