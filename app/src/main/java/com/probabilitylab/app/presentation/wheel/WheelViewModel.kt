package com.probabilitylab.app.presentation.wheel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.probabilitylab.app.data.preferences.SettingsRepository
import com.probabilitylab.app.data.repository.ExperimentRepository
import com.probabilitylab.app.domain.engine.RandomSources
import com.probabilitylab.app.domain.experiments.WheelExperiment
import com.probabilitylab.app.domain.experiments.WheelSegment
import com.probabilitylab.app.domain.experiments.WheelSpinResult
import com.probabilitylab.app.domain.model.ExperimentType
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class WheelUiState(
    val segments: List<WheelSegment> = defaultWheelSegments(),
    val equalMode: Boolean = true,
    val spinning: Boolean = false,
    val pendingIndex: Int? = null,
    val spinNonce: Int = 0,
    val lastResult: WheelSpinResult? = null,
    val counts: List<Int> = List(defaultWheelSegments().size) { 0 },
    val totalSpins: Int = 0
) {
    val probabilities: List<Double> get() = WheelExperiment.probabilities(segments, equalMode)
    val validationError: String? get() = WheelExperiment.validate(segments, equalMode)

    fun observed(index: Int): Double =
        if (totalSpins == 0) 0.0 else (counts.getOrElse(index) { 0 }).toDouble() / totalSpins
}

fun defaultWheelSegments(): List<WheelSegment> = listOf(
    WheelSegment("蓝", 1.0, 0),
    WheelSegment("青", 1.0, 1),
    WheelSegment("绿", 1.0, 2),
    WheelSegment("黄", 1.0, 3),
    WheelSegment("橙", 1.0, 4),
    WheelSegment("粉", 1.0, 5)
)

/**
 * Drives one wheel session. The winning slice is decided by the engine *before* the animation
 * starts, so the slice that stops under the pointer is always the slice recorded in statistics.
 */
class WheelViewModel(
    private val repository: ExperimentRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val random = RandomSources.system()
    private val _state = MutableStateFlow(WheelUiState())
    val state: StateFlow<WheelUiState> = _state.asStateFlow()
    private var saveRecords = true

    init {
        viewModelScope.launch {
            settingsRepository.preferences
                .map { it.saveRecords }
                .distinctUntilChanged()
                .collect { saveRecords = it }
        }
    }

    fun setEqualMode(enabled: Boolean) {
        if (_state.value.spinning) return
        _state.update { it.copy(equalMode = enabled) }
    }

    fun setSegmentCount(count: Int) {
        if (_state.value.spinning) return
        val target = count.coerceIn(WheelExperiment.MIN_SEGMENTS, WheelExperiment.MAX_SEGMENTS)
        _state.update { current ->
            val segments = List(target) { index ->
                current.segments.getOrNull(index) ?: WheelSegment(
                    label = defaultLabel(index),
                    weight = 1.0,
                    colorIndex = index
                )
            }
            current.copy(
                segments = segments,
                counts = List(target) { 0 },
                totalSpins = 0,
                lastResult = null
            )
        }
    }

    fun updateSegmentLabel(index: Int, label: String) {
        if (_state.value.spinning) return
        _state.update { current ->
            if (index !in current.segments.indices) return@update current
            val segments = current.segments.toMutableList()
            segments[index] = segments[index].copy(label = label.take(10))
            current.copy(segments = segments)
        }
    }

    fun updateSegmentWeight(index: Int, weight: Float) {
        if (_state.value.spinning) return
        _state.update { current ->
            if (index !in current.segments.indices) return@update current
            val segments = current.segments.toMutableList()
            segments[index] = segments[index].copy(weight = weight.toDouble().coerceIn(0.0, 10.0))
            current.copy(segments = segments)
        }
    }

    fun resetStatistics() {
        if (_state.value.spinning) return
        _state.update { it.copy(counts = List(it.segments.size) { 0 }, totalSpins = 0, lastResult = null) }
    }

    /** Spins once and resolves the visual state after [durationMs] so stats and motion agree. */
    fun spin(durationMs: Int) {
        val current = _state.value
        if (current.spinning) return
        val segments = current.segments
        if (WheelExperiment.validate(segments, current.equalMode) != null) return

        val result = WheelExperiment.spin(segments, current.equalMode, random)
        val projectedCount = current.counts.getOrElse(result.index) { 0 } + 1
        val projectedTotal = current.totalSpins + 1

        _state.update {
            it.copy(spinning = true, pendingIndex = result.index, spinNonce = it.spinNonce + 1, lastResult = null)
        }

        if (saveRecords) {
            viewModelScope.launch {
                repository.addExperiment(
                    type = ExperimentType.WHEEL,
                    title = "随机转盘 · 单次",
                    outcome = "落在「${result.label}」分区",
                    rounds = 1,
                    theoreticalProbability = result.probability,
                    observedFrequency = projectedCount.toDouble() / projectedTotal,
                    detailsJson = """{"segment":"${result.label}","index":${result.index}}"""
                )
            }
        }

        viewModelScope.launch {
            delay(durationMs.toLong())
            _state.update { latest ->
                if (latest.segments.size != segments.size) {
                    latest.copy(spinning = false, pendingIndex = null)
                } else {
                    val counts = latest.counts.toMutableList()
                    if (result.index in counts.indices) counts[result.index] = counts[result.index] + 1
                    latest.copy(
                        spinning = false,
                        pendingIndex = null,
                        lastResult = result,
                        counts = counts,
                        totalSpins = latest.totalSpins + 1
                    )
                }
            }
        }
    }

    private fun defaultLabel(index: Int): String {
        val base = listOf("蓝", "青", "绿", "黄", "橙", "粉", "紫", "灰", "金", "银", "白", "黑")
        return base.getOrElse(index) { "分区${index + 1}" }
    }
}
