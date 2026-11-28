package com.probabilitylab.app.presentation.dice

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.probabilitylab.app.data.preferences.SettingsRepository
import com.probabilitylab.app.data.repository.ExperimentRepository
import com.probabilitylab.app.domain.engine.RandomSources
import com.probabilitylab.app.domain.experiments.DiceExperiment
import com.probabilitylab.app.domain.experiments.DiceRoll
import com.probabilitylab.app.domain.model.ExperimentType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

enum class DiceMode { SINGLE, DOUBLE }

data class DiceUiState(
    val mode: DiceMode = DiceMode.SINGLE,
    val rolling: Boolean = false,
    val rollNonce: Int = 0,
    val lastRoll: DiceRoll? = null,
    val faceCounts: Map<Int, Int> = (1..6).associateWith { 0 },
    val sumCounts: Map<Int, Int> = emptyMap(),
    val comboCounts: Map<Int, Int> = emptyMap(),
    val totalRolls: Int = 0,
    val totalDice: Int = 0,
    val batchInput: String = "100",
    val batchRunning: Boolean = false,
    val lastBatchSize: Int? = null
) {
    val diceCount: Int get() = if (mode == DiceMode.SINGLE) 1 else 2
    val faceObserved: List<Double> get() = (1..6).map { face ->
        if (totalDice == 0) 0.0 else (faceCounts[face] ?: 0).toDouble() / totalDice
    }
    val sumObserved: List<Double> get() = if (mode == DiceMode.DOUBLE) {
        (2..12).map { sum ->
            if (totalRolls == 0) 0.0 else (sumCounts[sum] ?: 0).toDouble() / totalRolls
        }
    } else emptyList()
}

class DiceViewModel(
    private val repository: ExperimentRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val random = RandomSources.system()
    private val _state = MutableStateFlow(DiceUiState())
    val state: StateFlow<DiceUiState> = _state.asStateFlow()
    private var saveRecords = true

    init {
        viewModelScope.launch {
            settingsRepository.preferences.map { it.saveRecords }.distinctUntilChanged()
                .collect { saveRecords = it }
        }
    }

    fun setMode(mode: DiceMode) {
        if (_state.value.rolling || _state.value.batchRunning) return
        _state.update { it.copy(mode = mode) }
    }

    fun setBatchInput(text: String) {
        _state.update { it.copy(batchInput = text.take(6)) }
    }

    fun roll() {
        val current = _state.value
        if (current.rolling || current.batchRunning) return
        val diceCount = current.diceCount
        val roll = DiceExperiment.roll(diceCount, random)
        _state.update { state ->
            val faceCounts = state.faceCounts.toMutableMap()
            roll.values.forEach { face -> faceCounts[face] = (faceCounts[face] ?: 0) + 1 }
            val sumCounts = state.sumCounts.toMutableMap()
            sumCounts[roll.sum] = (sumCounts[roll.sum] ?: 0) + 1
            val comboCounts = state.comboCounts.toMutableMap()
            if (roll.values.size == 2) {
                val key = roll.values[0] * 10 + roll.values[1]
                comboCounts[key] = (comboCounts[key] ?: 0) + 1
            }
            state.copy(
                rolling = true,
                rollNonce = state.rollNonce + 1,
                lastRoll = roll,
                faceCounts = faceCounts,
                sumCounts = sumCounts,
                comboCounts = comboCounts,
                totalRolls = state.totalRolls + 1,
                totalDice = state.totalDice + diceCount
            )
        }
        viewModelScope.launch {
            kotlinx.coroutines.delay(260)
            _state.update { it.copy(rolling = false) }
        }
        if (saveRecords) {
            viewModelScope.launch {
                repository.addExperiment(
                    type = ExperimentType.DICE,
                    title = if (diceCount == 1) "骰子实验 · 单骰" else "骰子实验 · 双骰",
                    outcome = if (diceCount == 1) "点数 ${roll.values[0]}" else "点数 ${roll.values.joinToString(" + ")} = ${roll.sum}",
                    rounds = 1,
                    detailsJson = """{"values":[${roll.values.joinToString(",")}],"sum":${roll.sum}}"""
                )
            }
        }
    }

    fun runBatch() {
        val current = _state.value
        if (current.rolling || current.batchRunning) return
        val count = current.batchInput.trim().toIntOrNull()
        val error = validateBatch(count)
        if (error != null || count == null) return
        val diceCount = current.diceCount
        val mode = current.mode
        _state.update { it.copy(batchRunning = true) }

        viewModelScope.launch {
            val rolls = withContext(Dispatchers.Default) {
                DiceExperiment.rollMany(diceCount, count, RandomSources.system())
            }
            val faceCounts = (1..6).associateWith { 0 }.toMutableMap()
            val sumCounts = sortedMapOf<Int, Int>()
            val comboCounts = mutableMapOf<Int, Int>()
            rolls.forEach { roll ->
                roll.values.forEach { face -> faceCounts[face] = (faceCounts[face] ?: 0) + 1 }
                sumCounts[roll.sum] = (sumCounts[roll.sum] ?: 0) + 1
                if (roll.values.size == 2) {
                    val key = roll.values[0] * 10 + roll.values[1]
                    comboCounts[key] = (comboCounts[key] ?: 0) + 1
                }
            }
            _state.update { state ->
                val mergedFaces = state.faceCounts.toMutableMap()
                faceCounts.forEach { (face, value) -> mergedFaces[face] = (mergedFaces[face] ?: 0) + value }
                val mergedSums = state.sumCounts.toMutableMap()
                sumCounts.forEach { (sum, value) -> mergedSums[sum] = (mergedSums[sum] ?: 0) + value }
                val mergedCombos = state.comboCounts.toMutableMap()
                comboCounts.forEach { (key, value) -> mergedCombos[key] = (mergedCombos[key] ?: 0) + value }
                state.copy(
                    batchRunning = false,
                    lastBatchSize = count,
                    faceCounts = mergedFaces,
                    sumCounts = mergedSums,
                    comboCounts = mergedCombos,
                    totalRolls = state.totalRolls + count,
                    totalDice = state.totalDice + count * diceCount
                )
            }
            if (saveRecords) {
                repository.addExperiment(
                    type = ExperimentType.DICE,
                    title = "骰子实验 · 批量 $count 次",
                    outcome = if (mode == DiceMode.SINGLE) "单骰分布已更新" else "双骰分布已更新",
                    rounds = count,
                    detailsJson = """{"count":$count,"dice":$diceCount,"faces":${faceCounts.values.sum()}}"""
                )
            }
        }
    }

    fun reset() {
        if (_state.value.rolling || _state.value.batchRunning) return
        _state.update {
            it.copy(
                lastRoll = null,
                faceCounts = (1..6).associateWith { 0 },
                sumCounts = emptyMap(),
                comboCounts = emptyMap(),
                totalRolls = 0,
                totalDice = 0,
                lastBatchSize = null
            )
        }
    }

    companion object {
        const val MAX_BATCH = 10_000

        fun validateBatch(count: Int?): String? = when {
            count == null -> "请输入有效的实验次数"
            count < 1 -> "实验次数至少为 1"
            count > MAX_BATCH -> "单次批量最多 $MAX_BATCH 次"
            else -> null
        }

        fun faceDeviation(count: Int, total: Int): Double =
            if (total == 0) 0.0 else abs(count.toDouble() / total - 1.0 / 6.0) * 100.0
    }
}
