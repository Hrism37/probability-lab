package com.probabilitylab.app.presentation.analytics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.probabilitylab.app.data.local.ExperimentRecordEntity
import com.probabilitylab.app.data.local.TypeAggregate
import com.probabilitylab.app.data.repository.ExperimentRepository
import com.probabilitylab.app.domain.engine.RandomSources
import com.probabilitylab.app.domain.engine.RandomSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.pow
import kotlin.math.roundToInt

data class AnalyticsOverview(
    val recordCount: Int = 0,
    val totalRounds: Long = 0,
    val aggregates: List<TypeAggregate> = emptyList(),
    val recent: List<ExperimentRecordEntity> = emptyList()
) {
    val typeCount: Int get() = aggregates.size
    val latest: ExperimentRecordEntity? get() = recent.firstOrNull()
}

/** One point on the law-of-large-numbers convergence curve. */
data class ConvergencePoint(val sampleSize: Int, val frequency: Double)

enum class ConvergenceScenario(val label: String, val probability: Double) {
    COIN("抛硬币正面", 0.5),
    DIE_SIX("掷出 6 点", 1.0 / 6.0),
    ROULETTE_RED("轮盘红色", 18.0 / 37.0),
    CARD_RED("抽到红牌（放回）", 0.5)
}

data class ConvergenceResult(
    val scenario: ConvergenceScenario,
    val trials: Int,
    val theoretical: Double,
    val finalFrequency: Double,
    val points: List<ConvergencePoint>
)

data class LawUiState(
    val scenario: ConvergenceScenario = ConvergenceScenario.COIN,
    val trials: Int = 1000,
    val running: Boolean = false,
    val result: ConvergenceResult? = null
)

class AnalyticsViewModel(private val repository: ExperimentRepository) : ViewModel() {

    val overview: StateFlow<AnalyticsOverview> = combine(
        repository.recordCount,
        repository.totalRounds,
        repository.typeAggregates,
        repository.recentRecords(120)
    ) { count, rounds, aggregates, recent ->
        AnalyticsOverview(count, rounds, aggregates, recent)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AnalyticsOverview())

    private val _law = MutableStateFlow(LawUiState())
    val law: StateFlow<LawUiState> = _law.asStateFlow()

    fun setTrials(trials: Int) {
        _law.update { it.copy(trials = trials.coerceIn(10, 200_000), result = null) }
    }

    fun setScenario(scenario: ConvergenceScenario) {
        _law.update { it.copy(scenario = scenario, result = null) }
    }

    fun runLaw() {
        val current = _law.value
        if (current.running) return
        val scenario = current.scenario
        val trials = current.trials
        _law.update { it.copy(running = true) }
        viewModelScope.launch {
            val result = withContext(Dispatchers.Default) { simulate(scenario, trials, RandomSources.system()) }
            _law.update { it.copy(running = false, result = result) }
            repository.addExperiment(
                type = com.probabilitylab.app.domain.model.ExperimentType.RANDOM_NUMBER,
                title = "大数定律 · ${scenario.label}",
                outcome = "模拟 $trials 次，实际频率 ${"%.4f".format(result.finalFrequency)}",
                rounds = trials,
                theoreticalProbability = scenario.probability,
                observedFrequency = result.finalFrequency,
                detailsJson = """{"scenario":"${scenario.name}","trials":$trials}"""
            )
        }
    }

    companion object {
        val trialOptions = listOf(100, 1_000, 10_000, 100_000)

        private const val POINT_COUNT = 24

        fun simulate(scenario: ConvergenceScenario, trials: Int, random: RandomSource): ConvergenceResult {
            require(trials >= 1)
            val checkpoints = (1..POINT_COUNT).map { index ->
                (10.0.pow(index.toDouble() / POINT_COUNT * kotlin.math.log10(trials.toDouble())))
                    .roundToInt().coerceIn(1, trials)
            }.distinct().sorted()
            val points = ArrayList<ConvergencePoint>(checkpoints.size)
            var successes = 0
            var checkpointIndex = 0
            for (trial in 1..trials) {
                if (random.nextDouble() < scenario.probability) successes++
                while (checkpointIndex < checkpoints.size && checkpoints[checkpointIndex] == trial) {
                    points.add(ConvergencePoint(trial, successes.toDouble() / trial))
                    checkpointIndex++
                }
            }
            return ConvergenceResult(
                scenario = scenario,
                trials = trials,
                theoretical = scenario.probability,
                finalFrequency = successes.toDouble() / trials,
                points = points
            )
        }
    }
}
