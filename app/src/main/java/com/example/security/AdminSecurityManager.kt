package com.example.security

import android.content.Context
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec

sealed class PinVerificationResult {
    data object Success : PinVerificationResult()
    data class Failed(val remainingAttempts: Int) : PinVerificationResult()
    data class LockedOut(val remainingSeconds: Long) : PinVerificationResult()
    data object NotConfigured : PinVerificationResult()
}

class AdminSecurityManager(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val secureRandom = SecureRandom()

    fun isPinConfigured(): Boolean {
        return !prefs.getString(KEY_PIN_RECORD, null).isNullOrBlank()
    }

    fun isScreenPrivacyEnabled(): Boolean {
        return prefs.getBoolean(KEY_SCREEN_PRIVACY, false)
    }

    fun setScreenPrivacyEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SCREEN_PRIVACY, enabled).apply()
    }

    fun getLockoutRemainingSeconds(nowMs: Long = System.currentTimeMillis()): Long {
        val lockedUntil = prefs.getLong(KEY_LOCKED_UNTIL, 0L)
        if (lockedUntil <= nowMs) return 0L
        return ((lockedUntil - nowMs + 999L) / 1000L).coerceAtLeast(1L)
    }

    fun validateNewPinStrength(pin: String): Result<Unit> {
        val trimmed = pin.trim()
        if (trimmed.length < MIN_PIN_LENGTH || !trimmed.all { it.isDigit() }) {
            return Result.failure(
                IllegalArgumentException("PIN Petugas wajib terdiri dari minimal $MIN_PIN_LENGTH digit angka.")
            )
        }
        val allSame = trimmed.all { it == trimmed.first() }
        val isAscending = trimmed.zipWithNext().all { (a, b) -> b - a == 1 }
        val isDescending = trimmed.zipWithNext().all { (a, b) -> a - b == 1 }
        if (allSame || isAscending || isDescending) {
            return Result.failure(
                IllegalArgumentException("PIN terlalu lemah. Hindari angka berulang atau berurutan seperti 123456.")
            )
        }
        return Result.success(Unit)
    }

    fun configurePin(pin: String): Result<Unit> {
        val strengthCheck = validateNewPinStrength(pin)
        if (strengthCheck.isFailure) return strengthCheck

        val salt = ByteArray(16)
        secureRandom.nextBytes(salt)

        val (algorithm, derivedKey) = hashPin(pin.trim().toCharArray(), salt, PBKDF2_ITERATIONS)
        val saltB64 = Base64.encodeToString(salt, Base64.NO_WRAP)
        val hashB64 = Base64.encodeToString(derivedKey, Base64.NO_WRAP)
        val plainRecord = "$algorithm$$PBKDF2_ITERATIONS$$saltB64$$hashB64"
        val protectedRecord = encryptWithKeystoreIfAvailable(plainRecord)

        prefs.edit()
            .putString(KEY_PIN_RECORD, protectedRecord)
            .putInt(KEY_FAILED_ATTEMPTS, 0)
            .putLong(KEY_LOCKED_UNTIL, 0L)
            .apply()

        return Result.success(Unit)
    }

    fun verifyPin(pin: String, nowMs: Long = System.currentTimeMillis()): PinVerificationResult {
        val lockedSeconds = getLockoutRemainingSeconds(nowMs)
        if (lockedSeconds > 0L) {
            return PinVerificationResult.LockedOut(lockedSeconds)
        }

        val stored = prefs.getString(KEY_PIN_RECORD, null) ?: return PinVerificationResult.NotConfigured
        val decrypted = decryptWithKeystoreIfNeeded(stored) ?: return PinVerificationResult.NotConfigured

        val parts = decrypted.split("$")
        if (parts.size != 4) return PinVerificationResult.NotConfigured

        val algorithm = parts[0]
        val iterations = parts[1].toIntOrNull() ?: return PinVerificationResult.NotConfigured
        val salt = runCatching { Base64.decode(parts[2], Base64.NO_WRAP) }.getOrNull()
            ?: return PinVerificationResult.NotConfigured
        val expectedHash = runCatching { Base64.decode(parts[3], Base64.NO_WRAP) }.getOrNull()
            ?: return PinVerificationResult.NotConfigured

        val (_, candidateHash) = hashPinWithAlgorithm(algorithm, pin.trim().toCharArray(), salt, iterations)
        val matches = MessageDigest.isEqual(expectedHash, candidateHash)

        return if (matches) {
            prefs.edit()
                .putInt(KEY_FAILED_ATTEMPTS, 0)
                .putLong(KEY_LOCKED_UNTIL, 0L)
                .apply()
            PinVerificationResult.Success
        } else {
            val newFailures = prefs.getInt(KEY_FAILED_ATTEMPTS, 0) + 1
            if (newFailures >= MAX_FAILED_ATTEMPTS) {
                val lockoutUntil = nowMs + LOCKOUT_DURATION_MS
                prefs.edit()
                    .putInt(KEY_FAILED_ATTEMPTS, 0)
                    .putLong(KEY_LOCKED_UNTIL, lockoutUntil)
                    .apply()
                PinVerificationResult.LockedOut(LOCKOUT_DURATION_MS / 1000L)
            } else {
                prefs.edit().putInt(KEY_FAILED_ATTEMPTS, newFailures).apply()
                PinVerificationResult.Failed(MAX_FAILED_ATTEMPTS - newFailures)
            }
        }
    }

    private fun hashPin(pinChars: CharArray, salt: ByteArray, iterations: Int): Pair<String, ByteArray> {
        val preferred = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) ALG_SHA256 else ALG_SHA1
        return try {
            hashPinWithAlgorithm(preferred, pinChars, salt, iterations)
        } catch (_: Exception) {
            hashPinWithAlgorithm(ALG_SHA1, pinChars, salt, iterations)
        }
    }

    private fun hashPinWithAlgorithm(
        algorithm: String,
        pinChars: CharArray,
        salt: ByteArray,
        iterations: Int
    ): Pair<String, ByteArray> {
        val spec = PBEKeySpec(pinChars, salt, iterations, 256)
        return try {
            val factory = SecretKeyFactory.getInstance(algorithm)
            algorithm to factory.generateSecret(spec).encoded
        } finally {
            spec.clearPassword()
        }
    }

    private fun getOrCreateKeystoreSecretKey(): SecretKey? {
        return try {
            val keyStore = KeyStore.getInstance(ANDROID_KEYSTORE).apply { load(null) }
            val existing = keyStore.getKey(KEYSTORE_ALIAS, null) as? SecretKey
            if (existing != null) return existing

            val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            val spec = KeyGenParameterSpec.Builder(
                KEYSTORE_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            keyGenerator.init(spec)
            keyGenerator.generateKey()
        } catch (_: Exception) {
            null
        }
    }

    private fun encryptWithKeystoreIfAvailable(plainText: String): String {
        val key = getOrCreateKeystoreSecretKey() ?: return "$PLAIN_PREFIX$plainText"
        return try {
            val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val iv = cipher.iv
            val ciphertext = cipher.doFinal(plainText.toByteArray(Charsets.UTF_8))
            val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
            val ctB64 = Base64.encodeToString(ciphertext, Base64.NO_WRAP)
            "$KS_PREFIX$ivB64:$ctB64"
        } catch (_: Exception) {
            "$PLAIN_PREFIX$plainText"
        }
    }

    private fun decryptWithKeystoreIfNeeded(storedValue: String): String? {
        if (storedValue.startsWith(PLAIN_PREFIX)) {
            return storedValue.removePrefix(PLAIN_PREFIX)
        }
        if (!storedValue.startsWith(KS_PREFIX)) {
            return storedValue
        }
        val payload = storedValue.removePrefix(KS_PREFIX)
        val parts = payload.split(":")
        if (parts.size != 2) return null

        val key = getOrCreateKeystoreSecretKey() ?: return null
        return try {
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val ciphertext = Base64.decode(parts[1], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(AES_GCM_TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
            String(cipher.doFinal(ciphertext), Charsets.UTF_8)
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private const val PREFS_NAME = "epengaduan_security_prefs"
        private const val KEY_PIN_RECORD = "admin_pin_record"
        private const val KEY_FAILED_ATTEMPTS = "admin_failed_attempts"
        private const val KEY_LOCKED_UNTIL = "admin_locked_until"
        private const val KEY_SCREEN_PRIVACY = "screen_privacy_enabled"

        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val KEYSTORE_ALIAS = "epengaduan_admin_pin_aes_key"
        private const val AES_GCM_TRANSFORMATION = "AES/GCM/NoPadding"

        private const val KS_PREFIX = "KS1:"
        private const val PLAIN_PREFIX = "HASH1:"

        private const val ALG_SHA256 = "PBKDF2WithHmacSHA256"
        private const val ALG_SHA1 = "PBKDF2WithHmacSHA1"

        const val MIN_PIN_LENGTH = 6
        const val MAX_FAILED_ATTEMPTS = 5
        private const val LOCKOUT_DURATION_MS = 60_000L
        private const val PBKDF2_ITERATIONS = 60_000
    }
}
