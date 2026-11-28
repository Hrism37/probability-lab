package com.probabilitylab.app.presentation.casino

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.probabilitylab.app.data.preferences.SettingsRepository
import com.probabilitylab.app.data.repository.ExperimentRepository
import com.probabilitylab.app.domain.casino.CasinoBet
import com.probabilitylab.app.domain.casino.CasinoGameId
import com.probabilitylab.app.domain.casino.CasinoRules
import com.probabilitylab.app.domain.casino.CasinoRoundResult
import com.probabilitylab.app.domain.casino.CasinoSessionResult
import com.probabilitylab.app.domain.casino.CasinoSessionStatistics
import com.probabilitylab.app.domain.casino.CasinoSimulator
import com.probabilitylab.app.domain.engine.LuckProfile
import com.probabilitylab.app.domain.engine.RandomSources
import com.probabilitylab.app.domain.model.ExperimentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class CasinoUiState(
    val game: CasinoGameId = CasinoGameId.ROULETTE,
    val betType: String = "RED",
    val selection: Int = 0,
    val luckValue: Int = 0,
    val bankroll: Double = CasinoSimulator.DEFAULT_STARTING_UNITS,
    val lastRound: CasinoRoundResult? = null,
    val totalRounds: Int = 0,
    val wins: Int = 0,
    val losses: Int = 0,
    val peakBankroll: Double = CasinoSimulator.DEFAULT_STARTING_UNITS,
    val lowestBankroll: Double = CasinoSimulator.DEFAULT_STARTING_UNITS,
    val roundsText: String = "100",
    val simulating: Boolean = false,
    val session: CasinoSessionResult? = null,
    val statistics: CasinoSessionStatistics? = null,
    val message: String? = null
) {
    val bet: CasinoBet get() = CasinoRules.normalize(CasinoBet(game, betType, selection))
    val option get() = CasinoRules.option(bet)
    val luck: LuckProfile get() = LuckProfile(luckValue)
    val trueWinProbability: Double get() = CasinoRules.trueWinProbability(bet)
    val adjustedWinProbability: Double get() = CasinoRules.adjustedWinProbability(bet, luck)
    val averagePayout: Double get() = CasinoRules.averageWinPayout(bet)
    val trueExpectedValue: Double get() = CasinoRules.trueExpectedValue(bet)
    val adjustedExpectedValue: Double get() = CasinoRules.adjustedExpectedValue(bet, luck)
    val requiredLuck: Int? get() = CasinoRules.requiredLuck(bet)
    val canPlay: Boolean get() = bankroll >= 1.0 && !simulating
    val winRate: Double get() = if (totalRounds == 0) 0.0 else wins.toDouble() / totalRounds
}

class CasinoViewModel(
    private val repository: ExperimentRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val random = RandomSources.system()
    private val _state = MutableStateFlow(CasinoUiState())
    val state: StateFlow<CasinoUiState> = _state.asStateFlow()
    private var saveRecords = true

    init {
        viewModelScope.launch {
            val prefs = settingsRepository.preferences.first()
            _state.update { it.copy(luckValue = prefs.luckValue) }
        }
        viewModelScope.launch {
            settingsRepository.preferences.map { it.saveRecords }.distinctUntilChanged()
                .collect { saveRecords = it }
        }
    }

    fun selectGame(game: CasinoGameId) {
        if (_state.value.simulating) return
        val option = CasinoRules.options(game).first()
        _state.update {
            it.copy(
                game = game,
                betType = option.type,
                selection = option.defaultSelection,
                session = null,
                statistics = null,
                lastRound = null,
                message = null
            )
        }
    }

    fun selectBetType(type: String) {
        if (_state.value.simulating) return
        val option = CasinoRules.options(_state.value.game).firstOrNull { it.type == type } ?: return
        _state.update {
            it.copy(
                betType = type,
                selection = option.defaultSelection,
                session = null,
                statistics = null,
                message = null
            )
        }
    }

    fun setSelection(value: Int) {
        val range = _state.value.option.selectionRange ?: return
        _state.update { it.copy(selection = value.coerceIn(range.first, range.last)) }
    }

    fun setLuck(value: Int) {
        _state.update { it.copy(luckValue = value.coerceIn(LuckProfile.MIN, LuckProfile.MAX)) }
        viewModelScope.launch { settingsRepository.setLuckValue(_state.value.luckValue) }
    }

    fun resetLuck() = setLuck(0)

    fun setRounds(text: String) {
        _state.update { it.copy(roundsText = text.take(5)) }
    }

    fun playOne() {
        val current = _state.value
        if (!current.canPlay) return
        val result = CasinoRules.play(current.bet, current.luck, random)
        val bankroll = current.bankroll + result.net
        _state.update {
            it.copy(
                bankroll = bankroll,
                lastRound = result,
                totalRounds = it.totalRounds + 1,
                wins = it.wins + if (result.win) 1 else 0,
                losses = it.losses + if (result.win) 0 else 1,
                peakBankroll = maxOf(it.peakBankroll, bankroll),
                lowestBankroll = minOf(it.lowestBankroll, bankroll)
            )
        }
        if (saveRecords) {
            viewModelScope.launch {
                repository.addExperiment(
                    type = ExperimentType.CASINO,
                    title = "概率赌桌 · ${current.game.title}",
                    outcome = "${CasinoRules.label(current.bet)} → ${result.headline}",
                    rounds = 1,
                    theoreticalProbability = current.adjustedWinProbability,
                    observedFrequency = if (result.win) 1.0 else 0.0,
                    luckValue = current.luckValue,
                    netUnits = result.net,
                    detailsJson = """{"game":"${current.game.key}","bet":"${current.bet.type}","win":${result.win}}"""
                )
            }
        }
    }

    fun runSimulation() {
        val current = _state.value
        if (current.simulating) return
        val rounds = current.roundsText.trim().toIntOrNull()
        if (rounds == null || rounds < 1 || rounds > CasinoSimulator.MAX_ROUNDS) {
            _state.update { it.copy(message = "模拟次数需在 1–${CasinoSimulator.MAX_ROUNDS} 之间") }
            return
        }
        _state.update { it.copy(simulating = true, message = null, session = null, statistics = null) }
        val bet = current.bet
        val luck = current.luck
        viewModelScope.launch {
            val outcome = withContext(Dispatchers.Default) {
                val session = CasinoSimulator.simulate(
                    bet = bet,
                    rounds = rounds,
                    luck = luck,
                    random = RandomSources.system()
                )
                val statistics = CasinoSimulator.sessionStatistics(
                    bet = bet,
                    rounds = rounds.coerceAtMost(1000),
                    luck = luck,
                    sessions = 100,
                    random = RandomSources.system()
                )
                session to statistics
            }
            _state.update {
                it.copy(
                    simulating = false,
                    session = outcome.first,
                    statistics = outcome.second
                )
            }
            if (saveRecords) {
                val session = outcome.first
                repository.addExperiment(
                    type = ExperimentType.CASINO,
                    title = "概率赌桌 · ${session.bet.game.title} · 长期模拟",
                    outcome = "最终 ${"%.1f".format(session.finalBankroll)} 代币，${if (session.ruined) "中途破产" else "完成模拟"}",
                    rounds = session.roundsPlayed,
                    theoreticalProbability = session.adjustedWinProbability,
                    observedFrequency = session.observedWinRate,
                    luckValue = luck.value,
                    netUnits = session.net,
                    detailsJson = """{"rounds":${session.roundsPlayed},"ruined":${session.ruined}}"""
                )
            }
        }
    }

    fun resetBankroll() {
        if (_state.value.simulating) return
        _state.update {
            it.copy(
                bankroll = CasinoSimulator.DEFAULT_STARTING_UNITS,
                lastRound = null,
                totalRounds = 0,
                wins = 0,
                losses = 0,
                peakBankroll = CasinoSimulator.DEFAULT_STARTING_UNITS,
                lowestBankroll = CasinoSimulator.DEFAULT_STARTING_UNITS,
                session = null,
                statistics = null,
                message = null
            )
        }
    }
}
