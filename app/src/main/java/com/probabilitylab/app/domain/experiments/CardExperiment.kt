package com.probabilitylab.app.domain.experiments

import com.probabilitylab.app.domain.engine.RandomSource

enum class CardSuit(val symbol: String, val label: String, val isRed: Boolean) {
    SPADES("♠", "黑桃", false),
    HEARTS("♥", "红桃", true),
    DIAMONDS("♦", "方块", true),
    CLUBS("♣", "梅花", false)
}

enum class CardRank(val value: Int, val label: String) {
    TWO(2, "2"), THREE(3, "3"), FOUR(4, "4"), FIVE(5, "5"), SIX(6, "6"),
    SEVEN(7, "7"), EIGHT(8, "8"), NINE(9, "9"), TEN(10, "10"),
    JACK(11, "J"), QUEEN(12, "Q"), KING(13, "K"), ACE(14, "A");

    companion object {
        fun fromValue(value: Int): CardRank? = entries.firstOrNull { it.value == value }
    }
}

data class PlayingCard(val rank: CardRank, val suit: CardSuit) {
    val label: String get() = "${rank.label}${suit.symbol}"
    val isRed: Boolean get() = suit.isRed
    val colorLabel: String get() = if (isRed) "红色" else "黑色"
}

object CardExperiment {

    const val DECK_SIZE = 52

    fun freshDeck(): List<PlayingCard> =
        CardSuit.entries.flatMap { suit -> CardRank.entries.map { rank -> PlayingCard(rank, suit) } }

    /** Fisher-Yates shuffle — each permutation is equally likely. */
    fun shuffledDeck(random: RandomSource): List<PlayingCard> {
        val deck = freshDeck().toMutableList()
        for (index in deck.lastIndex downTo 1) {
            val swap = random.nextInt(index + 1)
            val tmp = deck[index]
            deck[index] = deck[swap]
            deck[swap] = tmp
        }
        return deck
    }

    /** Draws one card without replacement and returns the new remaining list. */
    fun drawWithoutReplacement(
        remaining: List<PlayingCard>,
        random: RandomSource
    ): Pair<PlayingCard, List<PlayingCard>>? {
        if (remaining.isEmpty()) return null
        val index = random.nextInt(remaining.size)
        val card = remaining[index]
        val next = remaining.toMutableList().apply { removeAt(index) }
        return card to next
    }

    fun probability(remaining: List<PlayingCard>, predicate: (PlayingCard) -> Boolean): Double {
        if (remaining.isEmpty()) return 0.0
        return remaining.count(predicate).toDouble() / remaining.size
    }

    fun eventsFor(remaining: List<PlayingCard>): List<CardEvent> = listOf(
        CardEvent("红色牌", remaining.count { it.isRed }, remaining.size),
        CardEvent("黑色牌", remaining.count { !it.isRed }, remaining.size)
    ) + CardSuit.entries.map { suit ->
        CardEvent("${suit.label} ${suit.symbol}", remaining.count { it.suit == suit }, remaining.size)
    } + CardRank.entries.map { rank ->
        CardEvent("点数 ${rank.label}", remaining.count { it.rank == rank }, remaining.size)
    }

    fun eventProbability(remaining: List<PlayingCard>, label: String): Double {
        if (remaining.isEmpty()) return 0.0
        val count = when {
            label == "红色牌" -> remaining.count { it.isRed }
            label == "黑色牌" -> remaining.count { !it.isRed }
            label.startsWith("点数 ") -> {
                val rankLabel = label.removePrefix("点数 ")
                remaining.count { it.rank.label == rankLabel }
            }
            else -> {
                val suit = CardSuit.entries.firstOrNull { label.startsWith(it.label) } ?: return 0.0
                remaining.count { it.suit == suit }
            }
        }
        return count.toDouble() / remaining.size
    }
}

/** One selectable card experiment event (a subset of the deck). */
data class CardEvent(val label: String, val matchingCards: Int, val deckSize: Int) {
    val probability: Double get() = if (deckSize == 0) 0.0 else matchingCards.toDouble() / deckSize
}
