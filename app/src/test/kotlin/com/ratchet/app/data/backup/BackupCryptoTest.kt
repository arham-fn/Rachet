package com.ratchet.app.data.backup

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Test

class BackupCryptoTest {
    @Test
    fun roundTripEncryptAndDecryptMatchesOriginalJson() {
        val json = """{"app":"ratchet","version":1,"tasks":[{"title":"gym"}]}"""
        val password = "workshop-strong-password".toCharArray()

        val encrypted = BackupCrypto.encrypt(json, password)
        assertNotEquals(json, encrypted)
        val decrypted = BackupCrypto.decrypt(encrypted, password)
        assertEquals(json, decrypted)
    }

    @Test(expected = Exception::class)
    fun wrongPasswordFailsAuthentication() {
        val encrypted = BackupCrypto.encrypt("secret", "correct".toCharArray())
        BackupCrypto.decrypt(encrypted, "wrong".toCharArray())
    }
}
