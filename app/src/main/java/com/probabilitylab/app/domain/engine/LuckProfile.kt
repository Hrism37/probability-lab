package com.probabilitylab.app.domain.engine

/**
 * The fictional "luck" parameter used by the casino simulations.
 *
 * Real randomness has no memory and no favouritism: zero is the only honest setting and
 * is therefore the default. A positive value inflates the win probability of a bet by up
 * to 30%, a negative value deflates it by the same amount. It exists purely to demonstrate
 * how sensitive expected value is to probability assumptions — never to imply that luck
 * can be bought, stored or relied on.
 */
data class LuckProfile(val value: Int) {

    init {
        require(value in MIN..MAX) { "运气值必须在 $MIN 到 $MAX 之间" }
    }

    /** -1.0 (worst) .. 0.0 (honest) .. 1.0 (best). */
    val normalized: Double get() = value / 100.0

    /** Multiplier applied to the true win probability. */
    val winProbabilityMultiplier: Double get() = 1.0 + MAX_BIAS * normalized

    open class LuckProfileException(message: String) : IllegalArgumentException(message)

    companion object {
        const val MIN = -100
        const val MAX = 100
        const val DEFAULT = 0
        const val MAX_BIAS = 0.10

        fun clamp(value: Int): LuckProfile = LuckProfile(value.coerceIn(MIN, MAX))
    }
}

object LuckEngine {

    /** Win probability after the (fictional) luck adjustment, kept strictly inside (0, 1). */
    fun adjustedProbability(trueProbability: Double, luck: LuckProfile): Double {
        val p = trueProbability.coerceIn(0.0, 1.0)
        return (p * luck.winProbabilityMultiplier).coerceIn(0.0001, 0.9999)
    }

    /** Expected net profit per 1 unit staked, given a win payout multiplier. */
    fun expectedValue(winProbability: Double, winPayoutMultiplier: Double): Double =
        winProbability * winPayoutMultiplier - (1.0 - winProbability)

    /** How much luck would be needed for the bet to reach a non-negative expectation. */
    fun requiredLuck(trueProbability: Double, winPayoutMultiplier: Double): Int? {
        if (trueProbability <= 0.0) return null
        val breakEvenProbability = 1.0 / (1.0 + winPayoutMultiplier)
        if (trueProbability >= breakEvenProbability) return 0
        val requiredMultiplier = breakEvenProbability / trueProbability
        val normalized = (requiredMultiplier - 1.0) / LuckProfile.MAX_BIAS
        val value = kotlin.math.ceil(normalized * 100.0).toInt()
        return if (value > LuckProfile.MAX) null else value
    }
}
