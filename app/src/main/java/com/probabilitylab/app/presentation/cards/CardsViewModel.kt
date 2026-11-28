package com.probabilitylab.app.presentation.cards

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.probabilitylab.app.data.preferences.SettingsRepository
import com.probabilitylab.app.data.repository.ExperimentRepository
import com.probabilitylab.app.domain.engine.RandomSources
import com.probabilitylab.app.domain.experiments.CardExperiment
import com.probabilitylab.app.domain.experiments.CardSuit
import com.probabilitylab.app.domain.experiments.PlayingCard
import com.probabilitylab.app.domain.model.ExperimentType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CardsUiState(
    val remaining: List<PlayingCard> = CardExperiment.freshDeck(),
    val drawn: List<PlayingCard> = emptyList(),
    val selectedEvent: String = "红色牌",
    val drawing: Boolean = false,
    val drawNonce: Int = 0,
    val lastCard: PlayingCard? = null,
    val shuffled: Boolean = false
) {
    val deckSize: Int get() = remaining.size
    val drawnCount: Int get() = drawn.size
    val currentProbability: Double get() = eventProbability(remaining, selectedEvent)
    val theoreticalForSelected: Double get() = currentProbability

    fun hitsFor(event: String): Int = drawn.count { matches(it, event) }
    fun observedFor(event: String): Double = if (drawn.isEmpty()) 0.0 else hitsFor(event).toDouble() / drawn.size
}

fun matches(card: PlayingCard, event: String): Boolean = when {
    event == "红色牌" -> card.isRed
    event == "黑色牌" -> !card.isRed
    event.startsWith("点数 ") -> card.rank.label == event.removePrefix("点数 ")
    else -> CardSuit.entries.firstOrNull { event.startsWith(it.label) }?.let { card.suit == it } ?: false
}

fun eventProbability(remaining: List<PlayingCard>, event: String): Double {
    if (remaining.isEmpty()) return 0.0
    return remaining.count { matches(it, event) }.toDouble() / remaining.size
}

class CardsViewModel(
    private val repository: ExperimentRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val random = RandomSources.system()
    private val _state = MutableStateFlow(CardsUiState())
    val state: StateFlow<CardsUiState> = _state.asStateFlow()
    private var saveRecords = true

    init {
        // Start with a properly shuffled deck instead of an ordered one.
        _state.update { it.copy(remaining = CardExperiment.shuffledDeck(random), shuffled = true) }
        viewModelScope.launch {
            settingsRepository.preferences.map { it.saveRecords }.distinctUntilChanged()
                .collect { saveRecords = it }
        }
    }

    fun selectEvent(event: String) {
        _state.update { it.copy(selectedEvent = event) }
    }

    fun draw() {
        val current = _state.value
        if (current.drawing || current.remaining.isEmpty()) return
        val probabilityBefore = current.currentProbability
        val event = current.selectedEvent
        val result = CardExperiment.drawWithoutReplacement(current.remaining, random) ?: return
        val (card, next) = result
        _state.update {
            it.copy(
                remaining = next,
                drawn = it.drawn + card,
                drawing = true,
                drawNonce = it.drawNonce + 1,
                lastCard = card
            )
        }
        viewModelScope.launch {
            delay(520)
            _state.update { it.copy(drawing = false) }
        }
        if (saveRecords) {
            viewModelScope.launch {
                repository.addExperiment(
                    type = ExperimentType.CARDS,
                    title = "扑克牌抽取 · 不放回",
                    outcome = "抽到 ${card.label}（${card.colorLabel}）",
                    rounds = 1,
                    theoreticalProbability = probabilityBefore,
                    observedFrequency = if (matches(card, event)) 1.0 else 0.0,
                    detailsJson = """{"event":"$event","card":"${card.label}","remaining":${next.size}}"""
                )
            }
        }
    }

    fun resetDeck() {
        if (_state.value.drawing) return
        _state.update {
            it.copy(
                remaining = CardExperiment.shuffledDeck(random),
                drawn = emptyList(),
                lastCard = null,
                drawNonce = it.drawNonce + 1
            )
        }
    }
}
