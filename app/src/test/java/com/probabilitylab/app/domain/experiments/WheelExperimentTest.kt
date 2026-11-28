package com.probabilitylab.app.domain.experiments

import com.probabilitylab.app.domain.engine.RandomSources
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WheelExperimentTest {

    private fun segments(vararg weights: Double): List<WheelSegment> =
        weights.mapIndexed { index, weight -> WheelSegment("P$index", weight, index) }

    @Test
    fun equalModeIgnoresWeights() {
        val probabilities = WheelExperiment.probabilities(segments(10.0, 1.0, 1.0, 1.0), equalMode = true)
        probabilities.forEach { assertEquals(0.25, it, 1e-9) }
    }

    @Test
    fun weightedModeNormalizes() {
        val probabilities = WheelExperiment.probabilities(segments(1.0, 3.0), equalMode = false)
        assertEquals(listOf(0.25, 0.75), probabilities)
    }

    @Test
    fun spinResultMatchesSelectedSegmentAndProbability() {
        val random = RandomSources.seeded(5L)
        val segments = segments(1.0, 1.0, 2.0)
        repeat(200) {
            val result = WheelExperiment.spin(segments, equalMode = false, random = random)
            assertTrue(result.index in segments.indices)
            assertEquals(segments[result.index].label, result.label)
            assertEquals(WheelExperiment.probabilityOf(segments, false, result.index), result.probability, 1e-12)
        }
    }

    @Test
    fun validationChecksLabelsAndWeights() {
        assertNotNull(WheelExperiment.validate(segments(1.0), equalMode = true))
        assertNotNull(WheelExperiment.validate(listOf(WheelSegment("A", 1.0), WheelSegment("A", 1.0)), false))
        assertNotNull(WheelExperiment.validate(listOf(WheelSegment("A", 0.0), WheelSegment("B", 0.0)), false))
        assertNull(WheelExperiment.validate(segments(1.0, 2.0), equalMode = false))
    }

    @Test
    fun thirtySixSeededSpinsExposeEverySegment() {
        val random = RandomSources.seeded(77L)
        val segments = segments(1.0, 1.0)
        val seen = (1..100).map { WheelExperiment.spin(segments, true, random).index }.toSet()
        assertEquals(setOf(0, 1), seen)
    }
}
