package com.probabilitylab.app.domain.experiments

import com.probabilitylab.app.domain.engine.RandomSources
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class DiceExperimentTest {

    @Test
    fun rollStaysWithinFaces() {
        val random = RandomSources.seeded(7L)
        repeat(500) {
            val roll = DiceExperiment.roll(2, random)
            assertEquals(2, roll.values.size)
            roll.values.forEach { value -> assertTrue(value in 1..6) }
            assertEquals(roll.values.sum(), roll.sum)
        }
    }

    @Test
    fun sumDistributionIsCorrect() {
        val probabilities = DiceExperiment.sumProbabilities(2)
        assertEquals(1.0, probabilities.values.sum(), 1e-9)
        assertEquals(6.0 / 36.0, probabilities.getValue(7), 1e-9)
        assertEquals(1.0 / 36.0, probabilities.getValue(2), 1e-9)
    }

    @Test
    fun rollManyUsesOneRandomStream() {
        val rolls = DiceExperiment.rollMany(1, 6000, RandomSources.seeded(99L))
        assertEquals(6000, rolls.size)
        val counts = DiceExperiment.faceCounts(rolls)
        (1..6).forEach { face ->
            val expected = 1.0 / 6.0
            assertEquals(expected, counts.getValue(face) / 6000.0, 0.02)
        }
    }

    @Test
    fun doubleDiceCombinationDistributionSumsToOne() {
        val counts = DiceExperiment.sumCounts(2)
        assertEquals(36, counts.values.sum())
        assertEquals(1, counts.getValue(2))
        assertEquals(6, counts.getValue(7))
    }

    @Test
    fun seededRunsAreReproducible() {
        val first = DiceExperiment.rollMany(2, 50, RandomSources.seeded(123L))
        val second = DiceExperiment.rollMany(2, 50, RandomSources.seeded(123L))
        assertEquals(first, second)
    }
}
