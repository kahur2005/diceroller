package com.example.diceroller.history

data class WalletTransaction(
    val type: String,
    val amount: Int,
    val createdAt: Long
)

data class PlayerStats(
    val totalRounds: Int,
    val wins: Int,
    val losses: Int,
    val totalDeposited: Int,
    val totalPayouts: Int,
    val bestMultiplier: Double,
    val winRatePercent: Double
)

fun calculatePlayerStats(
    rounds: List<RoundHistory>,
    transactions: List<WalletTransaction>
): PlayerStats {
    val wins = rounds.count { it.status == "CASHED_OUT" || it.status == "CLEARED" }
    val losses = rounds.count { it.status == "HIT" }
    val totalRounds = rounds.size
    return PlayerStats(
        totalRounds = totalRounds,
        wins = wins,
        losses = losses,
        totalDeposited = transactions.filter { it.type == "DEPOSIT" }.sumOf { it.amount },
        totalPayouts = transactions.filter { it.type == "PAYOUT" }.sumOf { it.amount },
        bestMultiplier = rounds.maxOfOrNull { it.finalMultiplier } ?: 0.0,
        winRatePercent = if (totalRounds == 0) 0.0 else wins * 100.0 / totalRounds
    )
}
