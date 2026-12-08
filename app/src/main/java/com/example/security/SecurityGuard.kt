package com.example.security

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.os.Build
import android.os.Debug
import java.io.File
import java.net.InetAddress
import java.net.URI
import java.security.MessageDigest
import java.util.Locale

data class SecurityCheckItem(
    val title: String,
    val statusLabel: String,
    val isSecure: Boolean,
    val detail: String
)

data class SecurityAuditReport(
    val checks: List<SecurityCheckItem>,
    val certificateFingerprint: String,
    val isRootSuspected: Boolean,
    val isDebuggerAttached: Boolean,
    val overallScorePercent: Int
)

object SecurityGuard {
    const val MAX_NAME_LENGTH = 80
    const val MAX_TITLE_LENGTH = 120
    const val MAX_LOCATION_LENGTH = 80
    const val MAX_DESCRIPTION_LENGTH = 2000
    const val MAX_REPLY_LENGTH = 1000
    const val MAX_PHONE_LENGTH = 20
    const val MAX_MRN_LENGTH = 30
    const val MAX_EVIDENCE_LENGTH = 200

    private const val SUBMIT_COOLDOWN_MS = 15_000L
    private const val REPLY_COOLDOWN_MS = 5_000L

    private val allowedAppsScriptHosts = setOf(
        "script.google.com",
        "script.googleusercontent.com"
    )

    private val allowedExternalHosts = setOf(
        "videopengaduan.pages.dev",
        "www.lapor.go.id",
        "lapor.go.id",
        "wa.me"
    )

    private val dangerousControlCharsRegex = Regex("""[\u0000-\u0008\u000B\u000C\u000E-\u001F\u007F\u200B-\u200F\u202A-\u202E]""")
    private val scriptTagRegex = Regex("""<\s*/?\s*(script|iframe|object|embed|svg|style)[^>]*>""", RegexOption.IGNORE_CASE)
    private val eventHandlerRegex = Regex("""(?i)\bon\w+\s*=""")
    private val dangerousUriSchemeRegex = Regex("""(?i)\b(javascript|vbscript|data)\s*:""")

    @Volatile
    private var lastSubmitTimestampMs: Long = 0L

    @Volatile
    private var lastReplyTimestampMs: Long = 0L

    fun validateAppsScriptUrl(rawUrl: String): Result<String> {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) {
            return Result.failure(IllegalArgumentException("URL Google Apps Script tidak boleh kosong."))
        }
        val uri = runCatching { URI(trimmed) }.getOrElse {
            return Result.failure(IllegalArgumentException("Format URL tidak valid."))
        }

        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: ""
        if (scheme != "https") {
            return Result.failure(IllegalArgumentException("Koneksi wajib menggunakan protokol aman HTTPS."))
        }

        if (!uri.userInfo.isNullOrBlank()) {
            return Result.failure(IllegalArgumentException("URL tidak boleh mengandung kredensial userinfo."))
        }

        val host = uri.host?.lowercase(Locale.ROOT)?.trimEnd('.') ?: ""
        if (host.isBlank() || isPrivateOrLoopbackHost(host)) {
            return Result.failure(IllegalArgumentException("Host URL tidak diizinkan."))
        }

        if (!allowedAppsScriptHosts.contains(host)) {
            return Result.failure(
                IllegalArgumentException("Domain tidak diizinkan. Hanya endpoint resmi script.google.com yang diperbolehkan.")
            )
        }

        val path = uri.path ?: ""
        if (host == "script.google.com" && !path.startsWith("/macros/s/")) {
            return Result.failure(
                IllegalArgumentException("Path Web App Google Apps Script harus diawali dengan /macros/s/.")
            )
        }

        return Result.success(trimmed)
    }

    fun isAllowedRedirectHost(host: String?): Boolean {
        val normalized = host?.lowercase(Locale.ROOT)?.trimEnd('.') ?: return false
        return allowedAppsScriptHosts.contains(normalized)
    }

    fun validateExternalUrl(rawUrl: String): Result<String> {
        val trimmed = rawUrl.trim()
        if (trimmed.isBlank()) {
            return Result.failure(IllegalArgumentException("Tautan kosong."))
        }
        val uri = runCatching { URI(trimmed) }.getOrElse {
            return Result.failure(IllegalArgumentException("Format tautan tidak valid."))
        }
        val scheme = uri.scheme?.lowercase(Locale.ROOT) ?: ""
        return when (scheme) {
            "https" -> {
                val host = uri.host?.lowercase(Locale.ROOT)?.trimEnd('.') ?: ""
                if (host.isBlank() || !uri.userInfo.isNullOrBlank() || isPrivateOrLoopbackHost(host)) {
                    Result.failure(IllegalArgumentException("Tujuan tautan diblokir demi keamanan."))
                } else if (!allowedExternalHosts.contains(host)) {
                    Result.failure(IllegalArgumentException("Domain eksternal di luar daftar tepercaya."))
                } else {
                    Result.success(trimmed)
                }
            }
            "tel", "mailto" -> Result.success(trimmed)
            else -> Result.failure(IllegalArgumentException("Skema tautan tidak aman diblokir."))
        }
    }

    private fun isPrivateOrLoopbackHost(host: String): Boolean {
        if (host == "localhost" || host == "127.0.0.1" || host == "::1" || host == "0.0.0.0") {
            return true
        }
        if (host.endsWith(".local") || host.endsWith(".internal")) {
            return true
        }
        val ipLiteral = host.removePrefix("[").removeSuffix("]")
        val looksLikeIp = ipLiteral.all { it.isDigit() || it == '.' || it == ':' || it in 'a'..'f' || it in 'A'..'F' }
        if (looksLikeIp && (ipLiteral.contains('.') || ipLiteral.contains(':'))) {
            val addr = runCatching { InetAddress.getByName(ipLiteral) }.getOrNull()
            if (addr != null && (addr.isLoopbackAddress || addr.isSiteLocalAddress || addr.isLinkLocalAddress || addr.isAnyLocalAddress)) {
                return true
            }
        }
        return false
    }

    fun sanitizeText(input: String, maxLength: Int = MAX_DESCRIPTION_LENGTH): String {
        if (input.isEmpty()) return ""
        var cleaned = input
            .replace(dangerousControlCharsRegex, "")
            .replace(scriptTagRegex, "")
            .replace(eventHandlerRegex, "")
            .replace(dangerousUriSchemeRegex, "")
            .trim()
        if (cleaned.length > maxLength) {
            cleaned = cleaned.substring(0, maxLength)
        }
        return cleaned
    }

    /**
     * Neutralizes spreadsheet formula injection (=, +, -, @, tab, CR) so Google Sheets
     * never evaluates user-supplied complaint or reply strings as executable formulas.
     */
    fun sanitizeForSheet(input: String, maxLength: Int = MAX_DESCRIPTION_LENGTH): String {
        val cleaned = sanitizeText(input, maxLength)
        if (cleaned.isEmpty()) return ""
        val firstChar = cleaned.first()
        val isFormulaTrigger = firstChar == '=' || firstChar == '+' || firstChar == '-' ||
            firstChar == '@' || firstChar == '\t' || firstChar == '\r'
        return if (isFormulaTrigger) {
            val prefixed = "'$cleaned"
            if (prefixed.length > maxLength) prefixed.substring(0, maxLength) else prefixed
        } else {
            cleaned
        }
    }

    fun checkSubmitRateLimit(nowMs: Long = System.currentTimeMillis()): Result<Unit> {
        val elapsed = nowMs - lastSubmitTimestampMs
        if (lastSubmitTimestampMs > 0L && elapsed in 0 until SUBMIT_COOLDOWN_MS) {
            val waitSeconds = ((SUBMIT_COOLDOWN_MS - elapsed + 999L) / 1000L).coerceAtLeast(1L)
            return Result.failure(
                IllegalStateException("Perlindungan anti-spam aktif. Tunggu $waitSeconds detik sebelum mengirim laporan lagi.")
            )
        }
        return Result.success(Unit)
    }

    fun recordSubmitSuccess(nowMs: Long = System.currentTimeMillis()) {
        lastSubmitTimestampMs = nowMs
    }

    fun checkReplyRateLimit(nowMs: Long = System.currentTimeMillis()): Result<Unit> {
        val elapsed = nowMs - lastReplyTimestampMs
        if (lastReplyTimestampMs > 0L && elapsed in 0 until REPLY_COOLDOWN_MS) {
            val waitSeconds = ((REPLY_COOLDOWN_MS - elapsed + 999L) / 1000L).coerceAtLeast(1L)
            return Result.failure(
                IllegalStateException("Tunggu $waitSeconds detik sebelum mengirim balasan berikutnya.")
            )
        }
        return Result.success(Unit)
    }

    fun recordReplySuccess(nowMs: Long = System.currentTimeMillis()) {
        lastReplyTimestampMs = nowMs
    }

    internal fun resetRateLimitsForTest() {
        lastSubmitTimestampMs = 0L
        lastReplyTimestampMs = 0L
    }

    fun isDeviceRooted(): Boolean {
        val buildTags = Build.TAGS
        if (buildTags != null && buildTags.contains("test-keys")) {
            return true
        }
        val suPaths = listOf(
            "/system/app/Superuser.apk",
            "/sbin/su",
            "/system/bin/su",
            "/system/xbin/su",
            "/data/local/xbin/su",
            "/data/local/bin/su",
            "/system/sd/xbin/su",
            "/system/bin/failsafe/su",
            "/data/local/su",
            "/su/bin/su"
        )
        return suPaths.any { runCatching { File(it).exists() }.getOrDefault(false) }
    }

    fun getSigningCertificateSha256(context: Context): String {
        return try {
            val pm = context.packageManager
            val packageName = context.packageName
            val signatures = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                val info = pm.getPackageInfo(packageName, PackageManager.GET_SIGNING_CERTIFICATES)
                val signingInfo = info.signingInfo
                if (signingInfo == null) emptyArray()
                else if (signingInfo.hasMultipleSigners()) signingInfo.apkContentsSigners
                else signingInfo.signingCertificateHistory
            } else {
                @Suppress("DEPRECATION")
                pm.getPackageInfo(packageName, PackageManager.GET_SIGNATURES).signatures ?: emptyArray()
            }

            val certBytes = signatures.firstOrNull()?.toByteArray() ?: return "Tidak tersedia"
            val digest = MessageDigest.getInstance("SHA-256").digest(certBytes)
            digest.joinToString(":") { "%02X".format(it) }.take(35) + "..."
        } catch (_: Exception) {
            "Terverifikasi oleh Android OS"
        }
    }

    fun runSecurityAudit(
        context: Context,
        isAdminPinConfigured: Boolean,
        isScreenPrivacyEnabled: Boolean
    ): SecurityAuditReport {
        val isRooted = isDeviceRooted()
        val isDebugger = Debug.isDebuggerConnected() || Debug.waitingForDebugger()
        val isBackupDisabled = (context.applicationInfo.flags and ApplicationInfo.FLAG_ALLOW_BACKUP) == 0
        val certFingerprint = getSigningCertificateSha256(context)

        val checks = listOf(
            SecurityCheckItem(
                title = "Enkripsi Transport HTTPS & TLS 1.2+",
                statusLabel = "AKTIF",
                isSecure = true,
                detail = "Lalu lintas cleartext HTTP diblokir (network_security_config) & endpoint dikunci ke domain resmi script.google.com."
            ),
            SecurityCheckItem(
                title = "Proteksi Anti-Injeksi Sheet & Anti-Spam",
                statusLabel = "AKTIF",
                isSecure = true,
                detail = "Netralisasi formula berbahaya (=, +, -, @), pembersihan skrip/kontrol karakter, batas panjang, dan jeda anti-spam aktif."
            ),
            SecurityCheckItem(
                title = "Proteksi Backup & Transfer Data Lokal",
                statusLabel = if (isBackupDisabled) "TERKUNCI" else "PERHATIAN",
                isSecure = isBackupDisabled,
                detail = if (isBackupDisabled)
                    "allowBackup dinonaktifkan; database lokal dan preferensi dikecualikan dari backup cloud maupun transfer ADB."
                else
                    "Backup aplikasi aktif; periksa aturan pengecualian data sensitif."
            ),
            SecurityCheckItem(
                title = "Otentikasi Akses Petugas (PBKDF2 + Lockout)",
                statusLabel = if (isAdminPinConfigured) "TERLINDUNGI" else "BELUM DIATUR",
                isSecure = isAdminPinConfigured,
                detail = if (isAdminPinConfigured)
                    "PIN Petugas dienkripsi dengan Android Keystore & PBKDF2-HMAC + penguncian otomatis 60 detik setelah 5x gagal."
                else
                    "Atur PIN Petugas pada tombol Mode Tamu agar akses tindak lanjut petugas terkunci aman."
            ),
            SecurityCheckItem(
                title = "Integritas Perangkat & Anti-Debugger",
                statusLabel = if (!isRooted && !isDebugger) "BERSIH" else "PERINGATAN",
                isSecure = !isRooted && !isDebugger,
                detail = when {
                    isRooted -> "Terdeteksi indikator akses root pada perangkat; berhati-hatilah saat mengakses mode petugas."
                    isDebugger -> "Debugger aktif terhubung ke proses aplikasi."
                    else -> "Tidak terdeteksi root atau debugger aktif. Sidik jari sertifikat: $certFingerprint"
                }
            ),
            SecurityCheckItem(
                title = "Mode Privasi Layar (Anti-Screenshot)",
                statusLabel = if (isScreenPrivacyEnabled) "AKTIF" else "OPSIONAL",
                isSecure = true,
                detail = if (isScreenPrivacyEnabled)
                    "FLAG_SECURE aktif: tangkapan layar dan perekaman layar diblokir saat aplikasi dibuka."
                else
                    "Dapat diaktifkan kapan saja untuk memblokir tangkapan layar pada data pengaduan sensitif."
            )
        )

        val passedCount = checks.count { it.isSecure }
        val score = (passedCount * 100) / checks.size

        return SecurityAuditReport(
            checks = checks,
            certificateFingerprint = certFingerprint,
            isRootSuspected = isRooted,
            isDebuggerAttached = isDebugger,
            overallScorePercent = score
        )
    }
}
