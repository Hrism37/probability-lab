package com.probabilitylab.app.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class WeightedSelectorTest {

    private class FixedRandom(private val value: Double) : RandomSource {
        override fun nextDouble(): Double = value
        override fun nextInt(bound: Int): Int = 0
        override fun nextLong(): Long = 0L
    }

    @Test
    fun normalizeProducesUnitSum() {
        val probabilities = WeightedSelector.normalize(listOf(1.0, 1.0, 2.0))
        assertEquals(listOf(0.25, 0.25, 0.5), probabilities)
        assertEquals(1.0, probabilities.sum(), 1e-12)
    }

    @Test
    fun cumulativeSelectionFollowsWeights() {
        val weights = listOf(1.0, 3.0)
        assertEquals(0, WeightedSelector.pickIndex(weights, FixedRandom(0.0)))
        assertEquals(0, WeightedSelector.pickIndex(weights, FixedRandom(0.24)))
        assertEquals(1, WeightedSelector.pickIndex(weights, FixedRandom(0.25)))
        assertEquals(1, WeightedSelector.pickIndex(weights, FixedRandom(0.99)))
    }

    @Test
    fun empiricalDistributionIsCloseToWeights() {
        val random = RandomSources.seeded(42L)
        val weights = listOf(1.0, 3.0)
        val counts = IntArray(2)
        repeat(10_000) { counts[WeightedSelector.pickIndex(weights, random)]++ }
        assertEquals(0.25, counts[0] / 10_000.0, 0.02)
        assertEquals(0.75, counts[1] / 10_000.0, 0.02)
    }

    @Test
    fun validateRejectsBadInput() {
        assertNotNull(WeightedSelector.validate(listOf(1.0)))
        assertNotNull(WeightedSelector.validate(listOf(0.0, 0.0)))
        assertNotNull(WeightedSelector.validate(listOf(-1.0, 2.0)))
        assertNull(WeightedSelector.validate(listOf(1.0, 1.0)))
    }

    @Test(expected = IllegalArgumentException::class)
    fun zeroSumThrows() {
        WeightedSelector.normalize(listOf(0.0, 0.0))
    }

    @Test
    fun nonPositiveWeightIsRejected() {
        assertTrue(WeightedSelector.validate(listOf(1.0, Double.NaN)) != null)
    }
}
