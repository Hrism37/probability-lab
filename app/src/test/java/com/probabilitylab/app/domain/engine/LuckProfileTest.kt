package com.probabilitylab.app.domain.engine

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LuckProfileTest {

    @Test
    fun zeroLuckKeepsTrueProbability() {
        assertEquals(0.5, LuckEngine.adjustedProbability(0.5, LuckProfile(0)), 1e-9)
    }

    @Test
    fun luckIsBoundedAndClamped() {
        assertEquals(100, LuckProfile.clamp(250).value)
        assertEquals(-100, LuckProfile.clamp(-250).value)
        assertEquals(0, LuckProfile.DEFAULT)
    }

    @Test(expected = IllegalArgumentException::class)
    fun outOfRangeLuckThrows() {
        LuckProfile(101)
    }

    @Test
    fun positiveLuckRaisesWinProbability() {
        val adjusted = LuckEngine.adjustedProbability(0.5, LuckProfile(100))
        assertEquals(0.55, adjusted, 1e-9)
        val worsened = LuckEngine.adjustedProbability(0.5, LuckProfile(-100))
        assertEquals(0.45, worsened, 1e-9)
    }

    @Test
    fun probabilityStaysInsideOpenUnitInterval() {
        assertTrue(LuckEngine.adjustedProbability(0.0, LuckProfile(100)) > 0.0)
        assertTrue(LuckEngine.adjustedProbability(1.0, LuckProfile(100)) < 1.0)
    }

    @Test
    fun expectedValueFormula() {
        assertEquals(0.0, LuckEngine.expectedValue(0.5, 1.0), 1e-9)
        assertTrue(LuckEngine.expectedValue(18.0 / 37.0, 1.0) < 0.0)
    }

    @Test
    fun requiredLuckIsFiniteForNearFairGames() {
        val required = LuckEngine.requiredLuck(0.47, 1.0)
        assertNotNull(required)
        assertTrue(required!! in -100..100)
    }
}
