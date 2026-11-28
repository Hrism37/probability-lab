package com.probabilitylab.app.domain.engine

import kotlin.math.abs

/**
 * Correct weighted selection.
 *
 * Uses a single uniform double and a cumulative sum instead of `random % total`, which
 * would introduce modulo bias whenever the total is not a power of two. Weights must be
 * finite, non-negative and have a positive sum.
 */
object WeightedSelector {

    /** Returns normalized probabilities, or throws with a readable message for bad input. */
    fun normalize(weights: List<Double>): List<Double> {
        require(weights.isNotEmpty()) { "权重列表不能为空" }
        weights.forEachIndexed { index, weight ->
            require(weight.isFinite() && weight >= 0.0) { "第 ${index + 1} 个权重必须是有限的非负数" }
        }
        val sum = weights.sum()
        require(sum > 0.0 && sum.isFinite()) { "权重总和必须大于 0" }
        return weights.map { it / sum }
    }

    /** Picks an index according to the supplied weights. */
    fun pickIndex(weights: List<Double>, random: RandomSource): Int {
        val probabilities = normalize(weights)
        val roll = random.nextDouble().coerceIn(0.0, 0.9999999999999999)
        var cumulative = 0.0
        probabilities.forEachIndexed { index, probability ->
            cumulative += probability
            if (roll < cumulative) return index
        }
        return probabilities.lastIndex
    }

    /** Human-readable validation used by the wheel editor, returns null when valid. */
    fun validate(weights: List<Double>): String? {
        if (weights.size < 2) return "至少需要 2 个分区"
        if (weights.size > 12) return "最多支持 12 个分区"
        if (weights.any { !it.isFinite() || it < 0.0 }) return "权重必须是非负数"
        if (weights.all { abs(it) < 1e-12 }) return "权重总和必须大于 0"
        return null
    }
}
