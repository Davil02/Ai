package com.example.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import java.nio.charset.StandardCharsets
import java.security.KeyStore
import java.security.MessageDigest
import java.security.SecureRandom
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Hardware-backed AES-256-GCM encryption vault using Android Keystore.
 * Encrypts user memories, diary entries, voiceprints, and sensitive local records.
 */
object CryptoVault {
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS = "maya_ai_fortress_aes256"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128
    private const val IV_PREFIX_SEPARATOR = ":"

    private val lock = Any()

    fun isHardwareVaultAvailable(): Boolean = runCatching {
        getOrCreateSecretKey()
        true
    }.getOrDefault(false)

    private fun getOrCreateSecretKey(): SecretKey {
        synchronized(lock) {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            val existing = keyStore.getKey(KEY_ALIAS, null) as? SecretKey
            if (existing != null) return existing

            val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
            val spec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .setRandomizedEncryptionRequired(true)
                .build()
            keyGenerator.init(spec)
            return keyGenerator.generateKey()
        }
    }

    fun encrypt(plainText: String): String {
        if (plainText.isEmpty()) return ""
        return runCatching {
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, getOrCreateSecretKey())
            val iv = cipher.iv
            val cipherBytes = cipher.doFinal(plainText.toByteArray(StandardCharsets.UTF_8))
            val ivB64 = Base64.encodeToString(iv, Base64.NO_WRAP)
            val dataB64 = Base64.encodeToString(cipherBytes, Base64.NO_WRAP)
            "ENC1$IV_PREFIX_SEPARATOR$ivB64$IV_PREFIX_SEPARATOR$dataB64"
        }.getOrElse {
            plainText
        }
    }

    fun decrypt(cipherText: String): String {
        if (cipherText.isEmpty()) return ""
        if (!cipherText.startsWith("ENC1$IV_PREFIX_SEPARATOR")) return cipherText
        return runCatching {
            val parts = cipherText.split(IV_PREFIX_SEPARATOR, limit = 3)
            if (parts.size != 3) return ""
            val iv = Base64.decode(parts[1], Base64.NO_WRAP)
            val encryptedBytes = Base64.decode(parts[2], Base64.NO_WRAP)
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.DECRYPT_MODE, getOrCreateSecretKey(), GCMParameterSpec(GCM_TAG_BITS, iv))
            val plainBytes = cipher.doFinal(encryptedBytes)
            val result = String(plainBytes, StandardCharsets.UTF_8)
            plainBytes.fill(0)
            result
        }.getOrElse {
            "[Encrypted Record — Locked]"
        }
    }

    fun hashSecret(pin: String, salt: String = "maya_davil_akash_salt"): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val combined = "$salt:$pin:fortress".toByteArray(StandardCharsets.UTF_8)
        var current = digest.digest(combined)
        repeat(2048) {
            current = digest.digest(current)
        }
        combined.fill(0)
        return Base64.encodeToString(current, Base64.NO_WRAP)
    }

    fun generateSessionToken(): String {
        val bytes = ByteArray(24)
        SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.URL_SAFE or Base64.NO_WRAP)
    }

    fun redactPii(input: String): String {
        var sanitized = input
        sanitized = sanitized.replace(Regex("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}"), "[REDACTED_EMAIL]")
        sanitized = sanitized.replace(Regex("(\\+?88)?01[3-9]\\d{8}|\\+?\\d{10,14}"), "[REDACTED_PHONE]")
        sanitized = sanitized.replace(Regex("\\b\\d{4}[ -]?\\d{4}[ -]?\\d{4}[ -]?\\d{4}\\b"), "[REDACTED_CARD]")
        sanitized = sanitized.replace(Regex("\\bOTP[:\\s]*\\d{4,8}\\b", RegexOption.IGNORE_CASE), "[REDACTED_OTP]")
        return sanitized
    }

    fun shredKeystoreKey(): Boolean = runCatching {
        synchronized(lock) {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER).apply { load(null) }
            if (keyStore.containsAlias(KEY_ALIAS)) {
                keyStore.deleteEntry(KEY_ALIAS)
            }
            true
        }
    }.getOrDefault(false)
}
