package com.example.diceroller.history

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import com.example.diceroller.game.Round

data class RoundHistory(
    val difficulty: String,
    val bet: Int,
    val payout: Int,
    val status: String,
    val steps: Int,
    val createdAt: Long,
    val finalMultiplier: Double = 0.0
)

class HistoryDatabase(context: Context) : SQLiteOpenHelper(context, "crossing_history.db", null, 3) {
    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE players (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                username TEXT NOT NULL UNIQUE,
                password_hash TEXT NOT NULL,
                balance INTEGER NOT NULL DEFAULT 100,
                created_at INTEGER NOT NULL
            )"""
        )
        db.execSQL(
            """CREATE TABLE rounds (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                player_id INTEGER,
                difficulty TEXT NOT NULL,
                bet INTEGER NOT NULL,
                payout INTEGER NOT NULL,
                status TEXT NOT NULL,
                steps INTEGER NOT NULL,
                final_multiplier REAL NOT NULL DEFAULT 0,
                created_at INTEGER NOT NULL
            )"""
        )
        createTransactionsTable(db)
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        if (oldVersion < 2) {
            db.execSQL(
                """CREATE TABLE players (
                    id INTEGER PRIMARY KEY AUTOINCREMENT,
                    username TEXT NOT NULL UNIQUE,
                    password_hash TEXT NOT NULL,
                    balance INTEGER NOT NULL DEFAULT 100,
                    created_at INTEGER NOT NULL
                )"""
            )
            db.execSQL("ALTER TABLE rounds ADD COLUMN player_id INTEGER")
        }
        if (oldVersion < 3) {
            db.execSQL("ALTER TABLE rounds ADD COLUMN final_multiplier REAL NOT NULL DEFAULT 0")
            createTransactionsTable(db)
        }
    }

    private fun createTransactionsTable(db: SQLiteDatabase) {
        db.execSQL(
            """CREATE TABLE IF NOT EXISTS transactions (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                player_id INTEGER NOT NULL,
                round_id INTEGER,
                type TEXT NOT NULL,
                amount INTEGER NOT NULL,
                balance_after INTEGER NOT NULL,
                created_at INTEGER NOT NULL
            )"""
        )
    }
}

class RoundHistoryRepository(private val database: HistoryDatabase) {
    fun record(round: Round) = record(null, round)

    fun record(playerId: Long?, round: Round) {
        database.writableDatabase.execSQL(
            "INSERT INTO rounds(player_id, difficulty, bet, payout, status, steps, final_multiplier, created_at) VALUES (?, ?, ?, ?, ?, ?, ?, ?)",
            arrayOf<Any?>(
                playerId,
                round.difficulty.label,
                round.bet,
                round.payout,
                round.status.name,
                round.stepsCleared,
                round.currentMultiplier,
                System.currentTimeMillis()
            )
        )
    }

    fun recordDeposit(playerId: Long, amount: Int, balanceAfter: Int) {
        val db = database.writableDatabase
        db.beginTransaction()
        try {
            updatePlayerBalance(playerId, balanceAfter)
            recordTransaction(playerId, null, "DEPOSIT", amount, balanceAfter)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun recordBet(playerId: Long, amount: Int, balanceAfter: Int) {
        val db = database.writableDatabase
        db.beginTransaction()
        try {
            updatePlayerBalance(playerId, balanceAfter)
            recordTransaction(playerId, null, "BET", -amount, balanceAfter)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    fun recordSettledRound(playerId: Long, round: Round, balanceAfter: Int) {
        val db = database.writableDatabase
        db.beginTransaction()
        try {
            val roundId = db.insertOrThrow(
                "rounds",
                null,
                android.content.ContentValues().apply {
                    put("player_id", playerId)
                    put("difficulty", round.difficulty.label)
                    put("bet", round.bet)
                    put("payout", round.payout)
                    put("status", round.status.name)
                    put("steps", round.stepsCleared)
                    put("final_multiplier", round.currentMultiplier)
                    put("created_at", System.currentTimeMillis())
                }
            )
            val type = if (round.payout > 0) "PAYOUT" else "LOSS"
            updatePlayerBalance(playerId, balanceAfter)
            recordTransaction(playerId, roundId, type, round.payout, balanceAfter)
            db.setTransactionSuccessful()
        } finally {
            db.endTransaction()
        }
    }

    private fun recordTransaction(
        playerId: Long,
        roundId: Long?,
        type: String,
        amount: Int,
        balanceAfter: Int
    ) {
        database.writableDatabase.execSQL(
            "INSERT INTO transactions(player_id, round_id, type, amount, balance_after, created_at) VALUES (?, ?, ?, ?, ?, ?)",
            arrayOf<Any?>(playerId, roundId, type, amount, balanceAfter, System.currentTimeMillis())
        )
    }

    private fun updatePlayerBalance(playerId: Long, balanceAfter: Int) {
        database.writableDatabase.execSQL(
            "UPDATE players SET balance = ? WHERE id = ?",
            arrayOf<Any>(balanceAfter, playerId)
        )
    }

    fun recent(playerId: Long?, limit: Int = 20): List<RoundHistory> {
        val result = mutableListOf<RoundHistory>()
        database.readableDatabase.query(
            "rounds",
            arrayOf("difficulty", "bet", "payout", "status", "steps", "final_multiplier", "created_at"),
            if (playerId == null) "player_id IS NULL" else "player_id = ?",
            if (playerId == null) null else arrayOf(playerId.toString()),
            null,
            null,
            "created_at DESC",
            limit.toString()
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += RoundHistory(
                    difficulty = cursor.getString(0),
                    bet = cursor.getInt(1),
                    payout = cursor.getInt(2),
                    status = cursor.getString(3),
                    steps = cursor.getInt(4),
                    finalMultiplier = cursor.getDouble(5),
                    createdAt = cursor.getLong(6)
                )
            }
        }
        return result
    }

    fun recent(limit: Int = 20): List<RoundHistory> = recent(null, limit)

    fun transactions(playerId: Long, limit: Int = 50): List<WalletTransaction> {
        val result = mutableListOf<WalletTransaction>()
        database.readableDatabase.query(
            "transactions",
            arrayOf("type", "amount", "created_at"),
            "player_id = ?",
            arrayOf(playerId.toString()),
            null,
            null,
            "created_at DESC",
            limit.toString()
        ).use { cursor ->
            while (cursor.moveToNext()) {
                result += WalletTransaction(cursor.getString(0), cursor.getInt(1), cursor.getLong(2))
            }
        }
        return result
    }

    fun stats(playerId: Long): PlayerStats = calculatePlayerStats(recent(playerId), transactions(playerId))
}
