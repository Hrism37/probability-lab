package com.probabilitylab.app.domain.stats

import kotlin.math.sqrt

/** Observed frequency of one category. */
data class Frequency(val label: String, val count: Int, val probability: Double)

/** Summary of a numeric sample. */
data class NumericSummary(
    val count: Int,
    val mean: Double,
    val median: Double,
    val min: Double,
    val max: Double,
    val stdDev: Double,
    val variance: Double
) {
    val range: Double get() = max - min
}

/** A single histogram bucket. */
data class HistogramBin(val start: Double, val end: Double, val count: Int)

object Statistics {

    val EMPTY_SUMMARY = NumericSummary(0, 0.0, 0.0, 0.0, 0.0, 0.0, 0.0)

    /** Summarizes a sample using the sample standard deviation (n - 1). */
    fun summarize(values: List<Double>): NumericSummary {
        if (values.isEmpty()) return EMPTY_SUMMARY
        val sorted = values.sorted()
        val size = sorted.size
        val mean = values.sum() / size
        val median = if (size % 2 == 1) {
            sorted[size / 2]
        } else {
            (sorted[size / 2 - 1] + sorted[size / 2]) / 2.0
        }
        val variance = if (size > 1) {
            values.sumOf { value -> (value - mean) * (value - mean) } / (size - 1)
        } else {
            0.0
        }
        return NumericSummary(
            count = size,
            mean = mean,
            median = median,
            min = sorted.first(),
            max = sorted.last(),
            stdDev = sqrt(variance),
            variance = variance
        )
    }

    /** Counts integer categories and derives relative frequencies. */
    fun frequencies(values: List<Int>): List<Frequency> {
        if (values.isEmpty()) return emptyList()
        val counts = LinkedHashMap<Int, Int>()
        values.forEach { value -> counts[value] = (counts[value] ?: 0) + 1 }
        val total = values.size.toDouble()
        return counts.entries
            .sortedBy { it.key }
            .map { (label, count) -> Frequency(label.toString(), count, count / total) }
    }

    /** Builds evenly spaced histogram buckets, inclusive of min and max. */
    fun histogram(values: List<Double>, binCount: Int): List<HistogramBin> {
        if (values.isEmpty() || binCount <= 0) return emptyList()
        val min = values.min()
        val max = values.max()
        if (min == max) return listOf(HistogramBin(min, max, values.size))
        val width = (max - min) / binCount
        val bins = MutableList(binCount) { index ->
            HistogramBin(min + width * index, min + width * (index + 1), 0)
        }
        values.forEach { value ->
            val raw = ((value - min) / width).toInt().coerceIn(0, binCount - 1)
            val bin = bins[raw]
            bins[raw] = bin.copy(count = bin.count + 1)
        }
        return bins
    }

    /** Absolute difference in percentage points. */
    fun deviationPercentagePoints(observed: Double, theoretical: Double): Double =
        (observed - theoretical) * 100.0

    /** Relative error, guarding against a zero theoretical probability. */
    fun relativeError(observed: Double, theoretical: Double): Double? =
        if (theoretical == 0.0) null else (observed - theoretical) / theoretical
}
