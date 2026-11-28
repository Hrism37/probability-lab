package com.probabilitylab.app.presentation.random

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.probabilitylab.app.data.preferences.SettingsRepository
import com.probabilitylab.app.data.repository.ExperimentRepository
import com.probabilitylab.app.domain.engine.RandomSources
import com.probabilitylab.app.domain.experiments.RandomNumberConfig
import com.probabilitylab.app.domain.experiments.RandomNumberExperiment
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

data class RandomUiState(
    val minText: String = "1",
    val maxText: String = "100",
    val countText: String = "10",
    val allowRepeat: Boolean = true,
    val generating: Boolean = false,
    val values: List<Long> = emptyList(),
    val generationNonce: Int = 0,
    val lastError: String? = null
) {
    private fun parsedMin(): Long? = minText.trim().toLongOrNull()
    private fun parsedMax(): Long? = maxText.trim().toLongOrNull()
    private fun parsedCount(): Int? = countText.trim().toIntOrNull()

    val validationError: String?
        get() {
            val min = parsedMin() ?: return "最小值必须是整数"
            val max = parsedMax() ?: return "最大值必须是整数"
            val count = parsedCount() ?: return "数量必须是整数"
            return RandomNumberExperiment.validate(
                RandomNumberConfig(min = min, max = max, count = count, allowRepeat = allowRepeat)
            )
        }

    val config: RandomNumberConfig?
        get() {
            if (validationError != null) return null
            val min = parsedMin() ?: return null
            val max = parsedMax() ?: return null
            val count = parsedCount() ?: return null
            return RandomNumberConfig(min = min, max = max, count = count, allowRepeat = allowRepeat)
        }
}

class RandomNumberViewModel(
    private val repository: ExperimentRepository,
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _state = MutableStateFlow(RandomUiState())
    val state: StateFlow<RandomUiState> = _state.asStateFlow()
    private var saveRecords = true

    init {
        viewModelScope.launch {
            settingsRepository.preferences.map { it.saveRecords }.distinctUntilChanged()
                .collect { saveRecords = it }
        }
    }

    fun setMin(text: String) = _state.update { it.copy(minText = text.take(12)) }
    fun setMax(text: String) = _state.update { it.copy(maxText = text.take(12)) }
    fun setCount(text: String) = _state.update { it.copy(countText = text.take(6)) }
    fun setAllowRepeat(value: Boolean) = _state.update { it.copy(allowRepeat = value) }

    fun generate() {
        val current = _state.value
        if (current.generating) return
        val config = current.config ?: return
        _state.update { it.copy(generating = true, lastError = null) }
        viewModelScope.launch {
            val values = withContext(Dispatchers.Default) {
                RandomNumberExperiment.generate(config, RandomSources.system())
            }
            _state.update {
                it.copy(
                    generating = false,
                    values = values,
                    generationNonce = it.generationNonce + 1
                )
            }
            if (saveRecords) {
                repository.addExperiment(
                    type = ExperimentType.RANDOM_NUMBER,
                    title = "随机数实验 · ${config.min}..${config.max}",
                    outcome = "生成 ${values.size} 个数字${if (config.allowRepeat) "" else "（不重复）"}",
                    rounds = values.size,
                    detailsJson = """{"min":${config.min},"max":${config.max},"count":${config.count},"repeat":${config.allowRepeat}}"""
                )
            }
        }
    }

    fun clear() {
        if (_state.value.generating) return
        _state.update { it.copy(values = emptyList()) }
    }
}
