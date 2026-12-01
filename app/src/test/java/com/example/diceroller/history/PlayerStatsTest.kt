package com.example.diceroller.history

import org.junit.Assert.assertEquals
import org.junit.Test

class PlayerStatsTest {
    @Test
    fun calculatesWinsLossesDepositsPayoutsAndBestMultiplier() {
        val rounds = listOf(
            RoundHistory("Easy", 10, 20, "CASHED_OUT", 2, 1L, 2.0),
            RoundHistory("Medium", 15, 0, "HIT", 1, 2L, 0.0),
            RoundHistory("Hard", 20, 80, "CLEARED", 4, 3L, 4.0)
        )
        val transactions = listOf(
            WalletTransaction("DEPOSIT", 100, 100L),
            WalletTransaction("PAYOUT", 20, 101L),
            WalletTransaction("PAYOUT", 80, 102L)
        )

        val stats = calculatePlayerStats(rounds, transactions)

        assertEquals(3, stats.totalRounds)
        assertEquals(2, stats.wins)
        assertEquals(1, stats.losses)
        assertEquals(100, stats.totalDeposited)
        assertEquals(100, stats.totalPayouts)
        assertEquals(4.0, stats.bestMultiplier, 0.001)
        assertEquals(66.7, stats.winRatePercent, 0.1)
    }
}
