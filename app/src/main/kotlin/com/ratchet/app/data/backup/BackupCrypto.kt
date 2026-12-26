package com.ratchet.app.data.backup

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.PBEKeySpec
import javax.crypto.spec.SecretKeySpec

/**
 * Optional password-based encryption for Ratchet JSON backups.
 * AES-256-GCM with PBKDF2-HMAC-SHA256 (310,000 iterations).
 *
 * Warning: A lost password means an unrecoverable backup.
 */
object BackupCrypto {
    private const val SALT_BYTES = 16
    private const val IV_BYTES = 12
    private const val KEY_BITS = 256
    private const val TAG_BITS = 128
    private const val ITERATIONS = 310_000
    private const val VERSION_PREFIX = "RATCHET_ENC_V1"

    fun encrypt(plaintextUtf8: String, password: CharArray): String {
        val random = SecureRandom()
        val salt = ByteArray(SALT_BYTES).also { random.nextBytes(it) }
        val iv = ByteArray(IV_BYTES).also { random.nextBytes(it) }
        val key = deriveKey(password, salt)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        val ciphertext = cipher.doFinal(plaintextUtf8.toByteArray(Charsets.UTF_8))

        val b64 = Base64.getEncoder()
        return listOf(
            VERSION_PREFIX,
            b64.encodeToString(salt),
            b64.encodeToString(iv),
            b64.encodeToString(ciphertext)
        ).joinToString(":")
    }

    fun decrypt(payload: String, password: CharArray): String {
        val parts = payload.split(":")
        require(parts.size == 4 && parts[0] == VERSION_PREFIX) { "Invalid encrypted backup format" }
        val b64 = Base64.getDecoder()
        val salt = b64.decode(parts[1])
        val iv = b64.decode(parts[2])
        val ciphertext = b64.decode(parts[3])
        val key = deriveKey(password, salt)

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(TAG_BITS, iv))
        val plain = cipher.doFinal(ciphertext)
        return String(plain, Charsets.UTF_8)
    }

    private fun deriveKey(password: CharArray, salt: ByteArray): SecretKeySpec {
        val spec = PBEKeySpec(password, salt, ITERATIONS, KEY_BITS)
        val factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256")
        val bytes = factory.generateSecret(spec).encoded
        return SecretKeySpec(bytes, "AES")
    }
}
