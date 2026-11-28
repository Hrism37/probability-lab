package com.probabilitylab.app.domain.experiments

import com.probabilitylab.app.domain.engine.RandomSource
import com.probabilitylab.app.domain.engine.WeightedSelector

/** One slice of the experimental wheel. Weights only describe experiment parameters. */
data class WheelSegment(
    val label: String,
    val weight: Double,
    val colorIndex: Int = 0
)

data class WheelSpinResult(
    val index: Int,
    val label: String,
    val colorIndex: Int,
    val probability: Double
)

object WheelExperiment {

    const val MIN_SEGMENTS = 2
    const val MAX_SEGMENTS = 12

    /** Returns an error message, or null when the configuration can be used. */
    fun validate(segments: List<WheelSegment>, equalMode: Boolean): String? {
        if (segments.size < MIN_SEGMENTS) return "至少需要 $MIN_SEGMENTS 个分区"
        if (segments.size > MAX_SEGMENTS) return "最多支持 $MAX_SEGMENTS 个分区"
        val labels = segments.map { it.label.trim() }
        if (labels.any { it.isEmpty() }) return "分区标签不能为空"
        if (labels.any { it.length > 10 }) return "分区标签最多 10 个字符"
        if (labels.distinct().size != labels.size) return "分区标签不能重复"
        if (!equalMode) {
            WeightedSelector.validate(segments.map { it.weight })?.let { return it }
        }
        return null
    }

    /** Theoretical probability for every segment, in order. */
    fun probabilities(segments: List<WheelSegment>, equalMode: Boolean): List<Double> {
        if (segments.isEmpty()) return emptyList()
        if (equalMode) return segments.map { 1.0 / segments.size }
        val sum = segments.sumOf { it.weight }
        if (sum <= 0.0) return segments.map { 1.0 / segments.size }
        return segments.map { it.weight / sum }
    }

    fun probabilityOf(segments: List<WheelSegment>, equalMode: Boolean, index: Int): Double =
        probabilities(segments, equalMode).getOrElse(index) { 0.0 }

    /** Spins once, always returning a result consistent with the recorded statistics. */
    fun spin(segments: List<WheelSegment>, equalMode: Boolean, random: RandomSource): WheelSpinResult {
        require(segments.isNotEmpty()) { "转盘至少需要一个分区" }
        val probabilities = probabilities(segments, equalMode)
        val index = if (equalMode) {
            random.nextInt(segments.size)
        } else {
            WeightedSelector.pickIndex(segments.map { it.weight }, random)
        }
        val segment = segments[index]
        return WheelSpinResult(
            index = index,
            label = segment.label,
            colorIndex = segment.colorIndex,
            probability = probabilities[index]
        )
    }
}
