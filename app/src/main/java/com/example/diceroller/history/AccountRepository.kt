package com.example.diceroller.history

import android.database.sqlite.SQLiteConstraintException

data class PlayerAccount(val id: Long, val username: String, val balance: Int)

sealed interface AccountResult {
    data class Success(val account: PlayerAccount) : AccountResult
    data class Failure(val message: String) : AccountResult
}

class AccountRepository(private val database: HistoryDatabase) {
    fun create(username: String, password: String): AccountResult {
        val normalized = normalizeUsername(username)
        return try {
            val id = database.writableDatabase.insertOrThrow(
                "players",
                null,
                android.content.ContentValues().apply {
                    put("username", normalized)
                    put("password_hash", hashPassword(password))
                    put("balance", 100)
                    put("created_at", System.currentTimeMillis())
                }
            )
            AccountResult.Success(PlayerAccount(id, normalized, 100))
        } catch (_: SQLiteConstraintException) {
            AccountResult.Failure("That username is already taken")
        }
    }

    fun authenticate(username: String, password: String): AccountResult {
        val normalized = normalizeUsername(username)
        database.readableDatabase.query(
            "players",
            arrayOf("id", "username", "balance", "password_hash"),
            "username = ?",
            arrayOf(normalized),
            null,
            null,
            null
        ).use { cursor ->
            if (!cursor.moveToFirst()) return AccountResult.Failure("Account not found")
            if (cursor.getString(3) != hashPassword(password)) {
                return AccountResult.Failure("Incorrect password")
            }
            return AccountResult.Success(
                PlayerAccount(cursor.getLong(0), cursor.getString(1), cursor.getInt(2))
            )
        }
    }

    fun updateBalance(playerId: Long, balance: Int) {
        database.writableDatabase.execSQL(
            "UPDATE players SET balance = ? WHERE id = ?",
            arrayOf<Any>(balance, playerId)
        )
    }
}
