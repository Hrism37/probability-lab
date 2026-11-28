package com.probabilitylab.app.domain.experiments

import com.probabilitylab.app.domain.engine.RandomSource

/** Outcome of rolling one or more six-sided dice. */
data class DiceRoll(val values: List<Int>) {
    val sum: Int get() = values.sum()
    val isDouble: Boolean get() = values.size == 2
}

object DiceExperiment {

    const val SIDES = 6
    const val MIN_DICE = 1
    const val MAX_DICE = 2

    fun roll(diceCount: Int, random: RandomSource): DiceRoll {
        require(diceCount in MIN_DICE..MAX_DICE) { "骰子数量必须在 1 到 2 之间" }
        return DiceRoll(List(diceCount) { random.nextInt(SIDES) + 1 })
    }

    fun rollMany(diceCount: Int, rolls: Int, random: RandomSource): List<DiceRoll> {
        require(rolls >= 0) { "实验次数不能为负数" }
        return List(rolls) { roll(diceCount, random) }
    }

    /** Uniform theoretical probability for each face of a single die. */
    fun singleDieProbabilities(): List<Double> = List(SIDES) { 1.0 / SIDES }

    /** Exact ordered-outcome counts for the sum of [diceCount] dice. */
    fun sumCounts(diceCount: Int): Map<Int, Int> {
        require(diceCount in MIN_DICE..MAX_DICE) { "骰子数量必须在 1 到 2 之间" }
        var counts = mapOf(0 to 1)
        repeat(diceCount) {
            val next = mutableMapOf<Int, Int>()
            counts.forEach { (sum, count) ->
                for (face in 1..SIDES) {
                    next[sum + face] = (next[sum + face] ?: 0) + count
                }
            }
            counts = next
        }
        return counts.toSortedMap()
    }

    fun sumProbabilities(diceCount: Int): Map<Int, Double> {
        val counts = sumCounts(diceCount)
        val total = counts.values.sum().toDouble()
        return counts.mapValues { (_, count) -> count / total }
    }

    /** Distribution of a single die as counts (1..6). */
    fun faceCounts(rolls: List<DiceRoll>): Map<Int, Int> {
        val counts = (1..SIDES).associateWith { 0 }.toMutableMap()
        rolls.forEach { roll -> roll.values.forEach { value -> counts[value] = (counts[value] ?: 0) + 1 } }
        return counts
    }

    fun sumCountsOfRolls(rolls: List<DiceRoll>): Map<Int, Int> {
        val counts = sortedMapOf<Int, Int>()
        rolls.forEach { roll -> counts[roll.sum] = (counts[roll.sum] ?: 0) + 1 }
        return counts
    }
}
