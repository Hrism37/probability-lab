package com.probabilitylab.app.domain.stats

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class StatisticsTest {

    @Test
    fun summaryUsesSampleStandardDeviation() {
        val summary = Statistics.summarize(listOf(2.0, 4.0, 4.0, 4.0, 5.0, 5.0, 7.0, 9.0))
        assertEquals(8, summary.count)
        assertEquals(5.0, summary.mean, 1e-9)
        assertEquals(4.5, summary.median, 1e-9)
        assertEquals(2.0, summary.min, 1e-9)
        assertEquals(9.0, summary.max, 1e-9)
        assertEquals(7.0, summary.range, 1e-9)
        assertEquals(4.5714285714, summary.variance, 1e-6)
    }

    @Test
    fun emptySampleIsSafe() {
        assertEquals(Statistics.EMPTY_SUMMARY, Statistics.summarize(emptyList()))
        assertTrue(Statistics.frequencies(emptyList()).isEmpty())
    }

    @Test
    fun frequenciesAreSortedAndSumToOne() {
        val frequencies = Statistics.frequencies(listOf(3, 1, 3, 2, 3))
        assertEquals(listOf("1", "2", "3"), frequencies.map { it.label })
        assertEquals(0.6, frequencies.last().probability, 1e-9)
        assertEquals(1.0, frequencies.sumOf { it.probability }, 1e-9)
    }

    @Test
    fun histogramKeepsTotalCount() {
        val bins = Statistics.histogram(listOf(0.0, 0.5, 1.0, 1.5, 2.0), 2)
        assertEquals(2, bins.size)
        assertEquals(5, bins.sumOf { it.count })
    }

    @Test
    fun deviationHelpers() {
        assertEquals(2.0, Statistics.deviationPercentagePoints(0.52, 0.50), 1e-9)
        assertEquals(0.04, Statistics.relativeError(0.52, 0.50)!!, 1e-9)
        assertEquals(null, Statistics.relativeError(0.5, 0.0))
    }
}
