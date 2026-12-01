package com.example.diceroller.history

import android.database.sqlite.SQLiteDatabase
import androidx.test.platform.app.InstrumentationRegistry
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class AccountDatabaseTest {
    private lateinit var database: HistoryDatabase
    private lateinit var repository: AccountRepository
    private lateinit var history: RoundHistoryRepository

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        context.deleteDatabase("crossing_history.db")
        database = HistoryDatabase(context)
        repository = AccountRepository(database)
        history = RoundHistoryRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun accountCanBeCreatedAuthenticatedAndUpdated() {
        val created = repository.create("Crossy", "secret123") as AccountResult.Success
        assertEquals("crossy", created.account.username)
        assertEquals(100, created.account.balance)

        val loggedIn = repository.authenticate(" CROSSY ", "secret123") as AccountResult.Success
        assertEquals(created.account.id, loggedIn.account.id)

        repository.updateBalance(loggedIn.account.id, 250)
        val refreshed = repository.authenticate("crossy", "secret123") as AccountResult.Success
        assertEquals(250, refreshed.account.balance)
    }

    @Test
    fun duplicateUsernameAndWrongPasswordAreRejected() {
        assertTrue(repository.create("Crossy", "secret123") is AccountResult.Success)
        val duplicate = repository.create(" crossy ", "another1") as AccountResult.Failure
        assertEquals("That username is already taken", duplicate.message)
        val wrongPassword = repository.authenticate("crossy", "incorrect") as AccountResult.Failure
        assertEquals("Incorrect password", wrongPassword.message)
    }

    @Test
    fun ledgerAndStatsAreScopedToPlayer() {
        val first = (repository.create("First", "secret123") as AccountResult.Success).account
        val second = (repository.create("Second", "secret123") as AccountResult.Success).account
        history.recordDeposit(first.id, 50, 150)
        history.recordBet(first.id, 10, 140)
        val hazards = BooleanArray(20).apply { this[19] = true }
        val round = com.example.diceroller.game.GameSession(com.example.diceroller.game.Wallet(100))
            .startRound(10, com.example.diceroller.game.Difficulty.EASY, hazards)
        round.hop()
        round.cashOut()
        history.recordSettledRound(first.id, round, 160)

        assertEquals(3, history.transactions(first.id).size)
        assertEquals(0, history.transactions(second.id).size)
        assertEquals(1, history.stats(first.id).totalRounds)
        assertEquals(0, history.stats(second.id).totalRounds)
    }

    @Test
    fun versionTwoDatabaseMigratesWithoutDroppingPlayersOrRounds() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database.close()
        context.deleteDatabase("crossing_history.db")
        val legacy = SQLiteDatabase.openOrCreateDatabase(context.getDatabasePath("crossing_history.db"), null)
        legacy.execSQL("CREATE TABLE players (id INTEGER PRIMARY KEY AUTOINCREMENT, username TEXT NOT NULL UNIQUE, password_hash TEXT NOT NULL, balance INTEGER NOT NULL, created_at INTEGER NOT NULL)")
        legacy.execSQL("CREATE TABLE rounds (id INTEGER PRIMARY KEY AUTOINCREMENT, player_id INTEGER, difficulty TEXT NOT NULL, bet INTEGER NOT NULL, payout INTEGER NOT NULL, status TEXT NOT NULL, steps INTEGER NOT NULL, created_at INTEGER NOT NULL)")
        legacy.execSQL("INSERT INTO players(username, password_hash, balance, created_at) VALUES ('legacy', 'hash', 125, 1)")
        legacy.execSQL("INSERT INTO rounds(player_id, difficulty, bet, payout, status, steps, created_at) VALUES (1, 'Easy', 10, 20, 'CASHED_OUT', 1, 1)")
        legacy.version = 2
        legacy.close()

        database = HistoryDatabase(context)
        val account = AccountRepository(database).authenticate("legacy", "wrong") as AccountResult.Failure
        assertEquals("Incorrect password", account.message)
        val columns = database.readableDatabase.rawQuery("PRAGMA table_info(rounds)", null).use { cursor ->
            generateSequence { if (cursor.moveToNext()) cursor.getString(1) else null }.toSet()
        }
        assertTrue(columns.contains("final_multiplier"))
        assertEquals(1, RoundHistoryRepository(database).recent(1L).size)
    }
}
