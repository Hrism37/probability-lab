package com.probabilitylab.app.data.repository

import com.probabilitylab.app.data.local.ExperimentDao
import com.probabilitylab.app.data.local.ExperimentRecordEntity
import com.probabilitylab.app.data.local.TypeAggregate
import com.probabilitylab.app.data.transfer.TransferCodec
import com.probabilitylab.app.domain.model.ExperimentType
import kotlinx.coroutines.flow.Flow

/**
 * 实验记录的唯一数据入口：读写都由这里完成，界面层不直接接触 Room。
 */
class ExperimentRepository(private val dao: ExperimentDao) {
    val recordCount: Flow<Int> = dao.observeRecordCount()
    val totalRounds: Flow<Long> = dao.observeTotalRounds()
    val typeAggregates: Flow<List<TypeAggregate>> = dao.observeTypeAggregates()
    val latestRecord: Flow<ExperimentRecordEntity?> = dao.observeLatest()

    fun recentRecords(limit: Int = 20): Flow<List<ExperimentRecordEntity>> = dao.observeRecent(limit)

    suspend fun add(record: ExperimentRecordEntity): Long = dao.insert(record)

    suspend fun addExperiment(
        type: ExperimentType,
        title: String,
        outcome: String,
        rounds: Int,
        theoreticalProbability: Double? = null,
        observedFrequency: Double? = null,
        luckValue: Int? = null,
        netUnits: Double? = null,
        detailsJson: String = "{}"
    ): Long = dao.insert(
        ExperimentRecordEntity(
            type = type.storageKey,
            createdAt = System.currentTimeMillis(),
            title = title,
            outcome = outcome,
            rounds = rounds,
            theoreticalProbability = theoreticalProbability,
            observedFrequency = observedFrequency,
            luckValue = luckValue,
            netUnits = netUnits,
            detailsJson = detailsJson
        )
    )

    suspend fun exportJson(): String = TransferCodec.toJson(dao.all())

    suspend fun exportCsv(): String = TransferCodec.toCsv(dao.allChronological())

    suspend fun importJson(text: String): TransferCodec.ImportSummary {
        val records = TransferCodec.fromJson(text)
        dao.insertAll(records)
        return TransferCodec.ImportSummary(imported = records.size, skipped = 0)
    }

    suspend fun importCsv(text: String): TransferCodec.ImportSummary {
        val records = TransferCodec.fromCsv(text)
        dao.insertAll(records)
        return TransferCodec.ImportSummary(imported = records.size, skipped = 0)
    }

    suspend fun clearAll() = dao.clearAll()

    suspend fun recordCountNow(): Int = dao.count()

    suspend fun allRecords(): List<ExperimentRecordEntity> = dao.allChronological()

    suspend fun aggregatesNow(): List<TypeAggregate> {
        val records = dao.allChronological()
        return records.groupBy { it.type }.map { (type, list) ->
            TypeAggregate(type = type, recordCount = list.size, totalRounds = list.sumOf { it.rounds.toLong() })
        }.sortedByDescending { it.totalRounds }
    }
}
