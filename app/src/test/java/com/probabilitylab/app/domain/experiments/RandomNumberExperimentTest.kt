package com.probabilitylab.app.domain.experiments

import com.probabilitylab.app.domain.engine.RandomSources
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class RandomNumberExperimentTest {

    @Test
    fun validationRejectsInvalidIntervals() {
        assertNotNull(RandomNumberExperiment.validate(RandomNumberConfig(min = 10, max = 5)))
        assertNotNull(RandomNumberExperiment.validate(RandomNumberConfig(count = 0)))
        assertNotNull(RandomNumberExperiment.validate(RandomNumberConfig(min = -2_000_000_000, max = 5)))
        assertNull(RandomNumberExperiment.validate(RandomNumberConfig(min = -5, max = 5, count = 11, allowRepeat = false)))
    }

    @Test
    fun repeatModeStaysInRange() {
        val config = RandomNumberConfig(min = -20, max = 20, count = 500, allowRepeat = true)
        val values = RandomNumberExperiment.generate(config, RandomSources.seeded(1L))
        assertEquals(500, values.size)
        values.forEach { assertTrue(it in -20..20) }
    }

    @Test
    fun uniqueModeNeverDuplicates() {
        val config = RandomNumberConfig(min = 1, max = 50, count = 50, allowRepeat = false)
        val values = RandomNumberExperiment.generate(config, RandomSources.seeded(2L))
        assertEquals(50, values.size)
        assertEquals(50, values.distinct().size)
        assertEquals((1L..50L).toSet(), values.toSet())
    }

    @Test
    fun uniqueModeRejectsOversizedRequest() {
        assertNotNull(RandomNumberExperiment.validate(RandomNumberConfig(min = 1, max = 3, count = 4, allowRepeat = false)))
    }

    @Test
    fun histogramCoversEveryValue() {
        val bins = RandomNumberExperiment.histogram((1L..100L).toList(), bucketCount = 5)
        assertEquals(5, bins.size)
        assertEquals(100, bins.sumOf { it.count })
    }
}
