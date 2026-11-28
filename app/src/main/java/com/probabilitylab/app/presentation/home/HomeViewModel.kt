package com.probabilitylab.app.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.probabilitylab.app.data.local.ExperimentRecordEntity
import com.probabilitylab.app.data.local.TypeAggregate
import com.probabilitylab.app.data.repository.ExperimentRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class HomeUiState(
    val recordCount: Int = 0,
    val totalRounds: Long = 0,
    val aggregates: List<TypeAggregate> = emptyList(),
    val latest: ExperimentRecordEntity? = null,
    val recent: List<ExperimentRecordEntity> = emptyList()
) {
    val typeCount: Int get() = aggregates.count { it.totalRounds > 0 || it.recordCount > 0 }
}

class HomeViewModel(repository: ExperimentRepository) : ViewModel() {
    val state: StateFlow<HomeUiState> = combine(
        repository.recordCount,
        repository.totalRounds,
        repository.typeAggregates,
        repository.latestRecord,
        repository.recentRecords(4)
    ) { count, rounds, aggregates, latest, recent ->
        HomeUiState(
            recordCount = count,
            totalRounds = rounds,
            aggregates = aggregates,
            latest = latest,
            recent = recent
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState()
    )

    @Suppress("unused")
    private val keepFlowShape = MutableStateFlow(0)
}
