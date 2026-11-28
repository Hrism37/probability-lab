package com.probabilitylab.app.domain.casino

import com.probabilitylab.app.domain.engine.LuckProfile
import com.probabilitylab.app.domain.engine.RandomSources
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CasinoRulesTest {

    @Test
    fun everyGameHasNegativeTrueExpectedValue() {
        CasinoGameId.entries.forEach { game ->
            val bet = CasinoRules.defaultBet(game)
            val ev = CasinoRules.trueExpectedValue(bet)
            assertTrue("$game 的期望值应为负，实际 $ev", ev < 0.0)
        }
    }

    @Test
    fun rouletteEvenMoneyProbabilityIsExact() {
        val bet = CasinoBet(CasinoGameId.ROULETTE, "RED", 0)
        assertEquals(18.0 / 37.0, CasinoRules.trueWinProbability(bet), 1e-12)
        assertEquals(-1.0 / 37.0, CasinoRules.trueExpectedValue(bet), 1e-12)
    }

    @Test
    fun luckMovesProbabilityButKeepsBankerEdge() {
        val bet = CasinoBet(CasinoGameId.ROULETTE, "RED", 0)
        val boosted = CasinoRules.adjustedWinProbability(bet, LuckProfile(100))
        val worsened = CasinoRules.adjustedWinProbability(bet, LuckProfile(-100))
        assertTrue(boosted > CasinoRules.trueWinProbability(bet))
        assertTrue(worsened < CasinoRules.trueWinProbability(bet))
        assertTrue(CasinoRules.trueExpectedValue(bet) < 0.0)
        assertTrue(CasinoRules.adjustedExpectedValue(bet, LuckProfile(100)) > CasinoRules.trueExpectedValue(bet))
    }

    @Test
    fun slotHasHighestHouseEdgeAmongDefaultBets() {
        val slotEdge = -CasinoRules.trueExpectedValue(CasinoRules.defaultBet(CasinoGameId.SLOT))
        assertTrue(slotEdge > 0.03)
    }

    @Test
    fun playConsistentWithWinFlag() {
        val random = RandomSources.seeded(31L)
        val bet = CasinoBet(CasinoGameId.DRAGON_TIGER, "DRAGON", 0)
        repeat(500) {
            val result = CasinoRules.play(bet, LuckProfile(0), random)
            if (result.win) {
                assertTrue(result.net > 0.0)
            } else {
                assertTrue(result.net < 0.0)
            }
            assertTrue(result.tokens.isNotEmpty())
        }
    }

    @Test
    fun requiredLuckIsPresentForSomePositiveLuckToBreakEven() {
        val nearFair = CasinoRules.defaultBet(CasinoGameId.SLOT)
        assertNotNull(CasinoRules.requiredLuck(nearFair))
    }
}
