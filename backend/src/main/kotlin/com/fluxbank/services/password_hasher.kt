package com.fluxbank.services

import java.security.SecureRandom
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.PBEKeySpec
import java.util.Base64

object PasswordHasher {
    private const val ITERATIONS = 120_000
    private const val KEY_LENGTH = 256
    private const val SALT_LENGTH = 16
    private val random = SecureRandom()

    fun hash(password: String): String {
        require(password.isNotBlank()) { "password is required" }
        val salt = ByteArray(SALT_LENGTH)
        random.nextBytes(salt)
        val derived = pbkdf2(password.toCharArray(), salt, ITERATIONS, KEY_LENGTH)
        return "pbkdf2$ITERATIONS$${Base64.getEncoder().encodeToString(salt)}$${Base64.getEncoder().encodeToString(derived)}"
    }

    fun verify(password: String, encoded: String): Boolean {
        if (password.isBlank() || encoded.isBlank()) return false
        val parts = encoded.split("$")
        if (parts.size != 4 || parts[0] != "pbkdf2") return false
        val iterations = parts[1].toIntOrNull() ?: return false
        val salt = runCatching { Base64.getDecoder().decode(parts[2]) }.getOrNull() ?: return false
        val expected = runCatching { Base64.getDecoder().decode(parts[3]) }.getOrNull() ?: return false
        val actual = pbkdf2(password.toCharArray(), salt, iterations, expected.size * 8)
        return constantTimeEquals(expected, actual)
    }

    private fun pbkdf2(password: CharArray, salt: ByteArray, iterations: Int, keyLength: Int): ByteArray {
        val spec = PBEKeySpec(password, salt, iterations, keyLength)
        return SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).encoded
    }

    private fun constantTimeEquals(a: ByteArray, b: ByteArray): Boolean {
        if (a.size != b.size) return false
        var result = 0
        for (i in a.indices) result = result or (a[i].toInt() xor b[i].toInt())
        return result == 0
    }
}
