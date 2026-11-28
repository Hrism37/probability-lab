package com.probabilitylab.app.domain.experiments

import com.probabilitylab.app.domain.engine.RandomSources
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class CardExperimentTest {

    @Test
    fun deckHasFiftyTwoUniqueCards() {
        val deck = CardExperiment.freshDeck()
        assertEquals(52, deck.size)
        assertEquals(52, deck.distinct().size)
    }

    @Test
    fun drawWithoutReplacementRemovesExactlyOneCard() {
        val random = RandomSources.seeded(11L)
        val result = CardExperiment.drawWithoutReplacement(CardExperiment.freshDeck(), random)
        assertTrue(result != null)
        val (card, remaining) = result!!
        assertEquals(51, remaining.size)
        assertTrue(card !in remaining)
        assertNull(CardExperiment.drawWithoutReplacement(emptyList(), random))
    }

    @Test
    fun initialEventProbabilitiesAreExact() {
        val deck = CardExperiment.freshDeck()
        assertEquals(0.5, CardExperiment.eventProbability(deck, "红色牌"), 1e-9)
        assertEquals(0.5, CardExperiment.eventProbability(deck, "黑色牌"), 1e-9)
        assertEquals(0.25, CardExperiment.eventProbability(deck, "红桃 ♥"), 1e-9)
        assertEquals(1.0 / 13.0, CardExperiment.eventProbability(deck, "点数 A"), 1e-9)
    }

    @Test
    fun shufflingKeepsEveryCard() {
        val shuffled = CardExperiment.shuffledDeck(RandomSources.seeded(3L))
        assertEquals(52, shuffled.size)
        assertEquals(CardExperiment.freshDeck().toSet(), shuffled.toSet())
    }

    @Test
    fun removingCardsUpdatesProbability() {
        val deck = CardExperiment.freshDeck().filter { !it.isRed }
        assertEquals(26, deck.size)
        assertEquals(0.0, CardExperiment.eventProbability(deck, "红色牌"), 1e-9)
        assertEquals(1.0, CardExperiment.eventProbability(deck, "黑色牌"), 1e-9)
    }
}
