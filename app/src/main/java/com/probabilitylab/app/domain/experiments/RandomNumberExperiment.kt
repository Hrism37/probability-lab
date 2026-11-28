package com.probabilitylab.app.domain.experiments

import com.probabilitylab.app.domain.engine.RandomSource
import kotlin.math.abs

data class RandomNumberConfig(
    val min: Long = 1,
    val max: Long = 100,
    val count: Int = 10,
    val allowRepeat: Boolean = true
) {
    companion object {
        const val MAX_COUNT = 10_000
        const val MAX_ABS = 1_000_000_000L
    }
}

object RandomNumberExperiment {

    fun validate(config: RandomNumberConfig): String? {
        if (config.min > config.max) return "最小值不能大于最大值"
        if (abs(config.min) > RandomNumberConfig.MAX_ABS || abs(config.max) > RandomNumberConfig.MAX_ABS) {
            return "数值范围请控制在 ±1,000,000,000 之内"
        }
        if (config.count < 1) return "生成数量至少为 1"
        if (config.count > RandomNumberConfig.MAX_COUNT) return "单次最多生成 ${RandomNumberConfig.MAX_COUNT} 个数字"
        val rangeSize = config.max - config.min + 1
        if (!config.allowRepeat && rangeSize < config.count) {
            return "不重复模式下，区间内只有 $rangeSize 个数字，无法生成 ${config.count} 个"
        }
        return null
    }

    /** Generates values in [min, max]; unique mode never returns duplicates. */
    fun generate(config: RandomNumberConfig, random: RandomSource): List<Long> {
        val error = validate(config)
        require(error == null) { error ?: "" }
        val rangeSize = config.max - config.min + 1
        if (config.allowRepeat) {
            return List(config.count) { randomLongInRange(config.min, rangeSize, random) }
        }
        // Unique mode: partial Fisher-Yates for small ranges, rejection sampling for huge ones.
        if (rangeSize <= 2_000_000L) {
            val values = LongArray(rangeSize.toInt()) { config.min + it }
            val take = config.count
            for (index in 0 until take) {
                val swap = index + random.nextInt(rangeSize.toInt() - index)
                val tmp = values[index]
                values[index] = values[swap]
                values[swap] = tmp
            }
            return values.take(take)
        }
        val seen = LinkedHashSet<Long>(config.count * 2)
        var attempts = 0
        val maxAttempts = config.count * 200 + 1000
        while (seen.size < config.count) {
            require(attempts++ < maxAttempts) { "唯一随机数生成失败，请缩小范围或减少数量" }
            seen.add(randomLongInRange(config.min, rangeSize, random))
        }
        return seen.toList()
    }

    private fun randomLongInRange(min: Long, rangeSize: Long, random: RandomSource): Long =
        min + (random.nextDouble() * rangeSize).toLong().coerceIn(0, rangeSize - 1)

    /** Histogram of generated values with a readable number of buckets. */
    fun histogram(values: List<Long>, bucketCount: Int): List<com.probabilitylab.app.domain.stats.HistogramBin> {
        if (values.isEmpty()) return emptyList()
        val min = values.min()
        val max = values.max()
        if (min == max) {
            return listOf(
                com.probabilitylab.app.domain.stats.HistogramBin(min.toDouble(), max.toDouble(), values.size)
            )
        }
        val buckets = bucketCount.coerceIn(1, 30)
        val width = (max - min).toDouble() / buckets
        val bins = MutableList(buckets) { index ->
            com.probabilitylab.app.domain.stats.HistogramBin(
                start = min + width * index,
                end = min + width * (index + 1),
                count = 0
            )
        }
        values.forEach { value ->
            val index = ((value - min) / width).toInt().coerceIn(0, buckets - 1)
            bins[index] = bins[index].copy(count = bins[index].count + 1)
        }
        return bins
    }
}
