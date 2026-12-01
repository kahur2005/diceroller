package com.example.diceroller.history

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class AccountRulesTest {
    @Test
    fun normalizeUsernameTrimsAndIgnoresCase() {
        assertEquals("crossy", normalizeUsername("  Crossy "))
    }

    @Test
    fun passwordHashIsStableButNotPlainText() {
        val hash = hashPassword("secret123")
        assertEquals(hash, hashPassword("secret123"))
        assertNotEquals("secret123", hash)
        assertTrue(hash.length >= 64)
    }

    @Test
    fun credentialsRejectBlankAndMismatchedPasswords() {
        assertEquals("Username is required", validateCredentials("", "secret123", "secret123"))
        assertEquals("Password must be at least 6 characters", validateCredentials("crossy", "123", "123"))
        assertEquals("Passwords do not match", validateCredentials("crossy", "secret123", "secret321"))
        assertEquals(null, validateCredentials("crossy", "secret123", "secret123"))
    }
}
