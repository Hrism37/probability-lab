package com.probabilitylab.app.domain.casino

import com.probabilitylab.app.domain.engine.LuckProfile
import com.probabilitylab.app.domain.engine.RandomSource
import kotlin.math.max
import kotlin.math.min

/**
 * Batch simulator for the casino tables. Units are valueless experiment tokens: there is
 * no purchase, no cash-out and no reward. The point is to visualise expected value and
 * the probability of ruin over many rounds.
 */
object CasinoSimulator {

    const val DEFAULT_STARTING_UNITS = 100.0
    const val MAX_ROUNDS = 20_000
    private const val MAX_SERIES_POINTS = 4_000

    fun simulate(
        bet: CasinoBet,
        rounds: Int,
        luck: LuckProfile,
        startingBankroll: Double = DEFAULT_STARTING_UNITS,
        random: RandomSource,
        collectSeries: Boolean = true
    ): CasinoSessionResult {
        require(rounds in 1..MAX_ROUNDS) { "模拟次数必须在 1 到 $MAX_ROUNDS 之间" }
        require(startingBankroll > 0.0) { "初始模拟代币必须大于 0" }
        val normalized = CasinoRules.normalize(bet)
        val trueProbability = CasinoRules.trueWinProbability(normalized)
        val adjustedProbability = CasinoRules.adjustedWinProbability(normalized, luck)
        val averagePayout = CasinoRules.averageWinPayout(normalized)

        var bankroll = startingBankroll
        var peak = startingBankroll
        var lowest = startingBankroll
        var wins = 0
        var losses = 0
        var longestWinStreak = 0
        var longestLossStreak = 0
        var currentWinStreak = 0
        var currentLossStreak = 0
        var played = 0
        var ruined = false
        val series = ArrayList<Double>(min(rounds, MAX_SERIES_POINTS) + 1)
        if (collectSeries) series.add(bankroll)
        val sampleStep = max(1, rounds / MAX_SERIES_POINTS)

        for (round in 1..rounds) {
            if (bankroll < 1.0) {
                ruined = true
                break
            }
            val result = CasinoRules.play(normalized, luck, random)
            bankroll += result.net
            played++
            if (result.win) {
                wins++
                currentWinStreak++
                currentLossStreak = 0
                longestWinStreak = max(longestWinStreak, currentWinStreak)
            } else {
                losses++
                currentLossStreak++
                currentWinStreak = 0
                longestLossStreak = max(longestLossStreak, currentLossStreak)
            }
            peak = max(peak, bankroll)
            lowest = min(lowest, bankroll)
            if (collectSeries && (round % sampleStep == 0 || round == rounds)) {
                series.add(bankroll)
            }
            if (bankroll <= 0.0) {
                ruined = true
                break
            }
        }

        if (collectSeries && series.lastOrNull() != bankroll) series.add(bankroll)

        return CasinoSessionResult(
            bet = normalized,
            luck = luck,
            startingBankroll = startingBankroll,
            roundsRequested = rounds,
            roundsPlayed = played,
            wins = wins,
            losses = losses,
            net = bankroll - startingBankroll,
            finalBankroll = bankroll,
            peakBankroll = peak,
            lowestBankroll = lowest,
            ruined = ruined || bankroll <= 0.0,
            bankrollSeries = if (collectSeries) series else emptyList(),
            longestWinStreak = longestWinStreak,
            longestLossStreak = longestLossStreak,
            observedWinRate = if (played == 0) 0.0 else wins.toDouble() / played,
            trueWinProbability = trueProbability,
            adjustedWinProbability = adjustedProbability,
            trueExpectedValue = CasinoRules.trueExpectedValue(normalized),
            adjustedExpectedValue = CasinoRules.adjustedExpectedValue(normalized, luck),
            averageWinPayout = averagePayout
        )
    }

    /** Runs many independent sessions to estimate the chance of finishing ahead or ruined. */
    fun sessionStatistics(
        bet: CasinoBet,
        rounds: Int,
        luck: LuckProfile,
        sessions: Int,
        startingBankroll: Double = DEFAULT_STARTING_UNITS,
        random: RandomSource
    ): CasinoSessionStatistics {
        require(sessions in 1..500) { "模拟会话数必须在 1 到 500 之间" }
        var endingAhead = 0
        var ruined = 0
        var totalFinal = 0.0
        var best = Double.NEGATIVE_INFINITY
        var worst = Double.POSITIVE_INFINITY
        repeat(sessions) {
            val result = simulate(
                bet = bet,
                rounds = rounds,
                luck = luck,
                startingBankroll = startingBankroll,
                random = random,
                collectSeries = false
            )
            if (result.finalBankroll > startingBankroll) endingAhead++
            if (result.ruined) ruined++
            totalFinal += result.finalBankroll
            best = max(best, result.finalBankroll)
            worst = min(worst, result.finalBankroll)
        }
        return CasinoSessionStatistics(
            sessions = sessions,
            endingAhead = endingAhead,
            ruined = ruined,
            averageFinal = totalFinal / sessions,
            bestFinal = if (best.isFinite()) best else 0.0,
            worstFinal = if (worst.isFinite()) worst else 0.0
        )
    }
}
