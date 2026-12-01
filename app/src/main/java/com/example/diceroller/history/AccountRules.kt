package com.example.diceroller.history

import java.security.MessageDigest

fun normalizeUsername(username: String): String = username.trim().lowercase()

fun hashPassword(password: String): String = MessageDigest
    .getInstance("SHA-256")
    .digest(password.toByteArray(Charsets.UTF_8))
    .joinToString("") { "%02x".format(it) }

fun validateCredentials(username: String, password: String, confirmation: String): String? {
    if (normalizeUsername(username).isBlank()) return "Username is required"
    if (password.length < 6) return "Password must be at least 6 characters"
    if (password != confirmation) return "Passwords do not match"
    return null
}
