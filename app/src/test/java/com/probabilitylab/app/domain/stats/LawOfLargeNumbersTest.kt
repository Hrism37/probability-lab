package com.probabilitylab.app.domain.stats

import com.probabilitylab.app.domain.engine.RandomSources
import org.junit.Assert.assertTrue
import org.junit.Test

class LawOfLargeNumbersTest {

    @Test
    fun coinFlipFrequencyConverges() {
        val random = RandomSources.seeded(2024L)
        var heads = 0
        repeat(20_000) {
            if (random.nextDouble() < 0.5) heads++
        }
        val frequency = heads / 20_000.0
        assertTrue("实际频率 $frequency 偏离过大", kotlin.math.abs(frequency - 0.5) < 0.02)
    }

    @Test
    fun diceSixFrequencyConverges() {
        val random = RandomSources.seeded(11L)
        var sixes = 0
        repeat(30_000) {
            if (random.nextInt(6) == 0) sixes++
        }
        val frequency = sixes / 30_000.0
        assertTrue(kotlin.math.abs(frequency - 1.0 / 6.0) < 0.02)
    }
}
