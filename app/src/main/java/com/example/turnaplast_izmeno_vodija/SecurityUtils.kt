package com.example.turnaplast_izmeno_vodija

import java.security.MessageDigest
import java.security.SecureRandom

object SecurityUtils {

    fun generateSalt(): String {
        val random = SecureRandom()
        val salt = ByteArray(16)
        random.nextBytes(salt)
        return salt.toHexString()
    }

    fun hashPassword(password: String, salt: String): String {
        val saltedPassword = salt + password
        val bytes = MessageDigest.getInstance("SHA-256").digest(saltedPassword.toByteArray())
        return bytes.toHexString()
    }

    fun verifyPassword(inputPassword: String, storedHash: String, salt: String): Boolean {
        val inputHash = hashPassword(inputPassword, salt)
        return inputHash == storedHash
    }

    private fun ByteArray.toHexString(): String {
        return joinToString("") { "%02x".format(it) }
    }
}