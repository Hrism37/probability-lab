package com.probabilitylab.app.domain.casino

import com.probabilitylab.app.domain.engine.LuckProfile

/** The five simulator tables. All of them use valueless experiment units only. */
enum class CasinoGameId(val key: String, val title: String, val tagline: String) {
    ROULETTE("roulette", "轮盘", "37 个号码，红黑、单双、大小或单号"),
    SIC_BO("sicbo", "骰宝", "三颗骰子，买大买小或围骰"),
    DRAGON_TIGER("dragon_tiger", "龙虎斗", "龙虎各一张牌，点数大者胜"),
    SLOT("slot", "老虎机", "三轴同符号即中奖"),
    LUCKY_NUMBER("lucky_number", "幸运号码", "十选一，命中赔付 8 倍")
}

/** A selectable wager type. Payouts are expressed as net profit multipliers per unit. */
data class CasinoBetOption(
    val type: String,
    val label: String,
    val payoutText: String,
    val selectionLabel: String? = null,
    val selectionRange: IntRange? = null,
    val defaultSelection: Int = 0
)

data class CasinoBet(
    val game: CasinoGameId,
    val type: String,
    val selection: Int = 0
)

/** Result of a single simulated round. */
data class CasinoRoundResult(
    val win: Boolean,
    val net: Double,
    val headline: String,
    val detail: String,
    val tokens: List<String> = emptyList()
)

/** Result of a batch simulation session. */
data class CasinoSessionResult(
    val bet: CasinoBet,
    val luck: LuckProfile,
    val startingBankroll: Double,
    val roundsRequested: Int,
    val roundsPlayed: Int,
    val wins: Int,
    val losses: Int,
    val net: Double,
    val finalBankroll: Double,
    val peakBankroll: Double,
    val lowestBankroll: Double,
    val ruined: Boolean,
    val bankrollSeries: List<Double>,
    val longestWinStreak: Int,
    val longestLossStreak: Int,
    val observedWinRate: Double,
    val trueWinProbability: Double,
    val adjustedWinProbability: Double,
    val trueExpectedValue: Double,
    val adjustedExpectedValue: Double,
    val averageWinPayout: Double
) {
    val houseEdge: Double get() = -trueExpectedValue
}

/** Aggregated outcome of many independent sessions (Monte Carlo ruin analysis). */
data class CasinoSessionStatistics(
    val sessions: Int,
    val endingAhead: Int,
    val ruined: Int,
    val averageFinal: Double,
    val bestFinal: Double,
    val worstFinal: Double
) {
    val aheadRate: Double get() = if (sessions == 0) 0.0 else endingAhead.toDouble() / sessions
    val ruinRate: Double get() = if (sessions == 0) 0.0 else ruined.toDouble() / sessions
}

/** Visual token for a slot symbol. */
data class SlotSymbol(val glyph: String, val name: String, val payout: Double)
