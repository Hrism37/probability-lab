package com.probabilitylab.app.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface ExperimentDao {
    @Insert
    suspend fun insert(record: ExperimentRecordEntity): Long

    @Insert
    suspend fun insertAll(records: List<ExperimentRecordEntity>)

    @Query("SELECT * FROM experiment_records ORDER BY createdAt DESC LIMIT :limit")
    fun observeRecent(limit: Int): Flow<List<ExperimentRecordEntity>>

    @Query("SELECT * FROM experiment_records ORDER BY createdAt DESC")
    suspend fun all(): List<ExperimentRecordEntity>

    @Query("SELECT COUNT(*) FROM experiment_records")
    fun observeRecordCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(rounds), 0) FROM experiment_records")
    fun observeTotalRounds(): Flow<Long>

    @Query("SELECT * FROM experiment_records ORDER BY createdAt DESC LIMIT 1")
    fun observeLatest(): Flow<ExperimentRecordEntity?>

    @Query(
        "SELECT type, COUNT(*) AS recordCount, COALESCE(SUM(rounds), 0) AS totalRounds " +
            "FROM experiment_records GROUP BY type ORDER BY totalRounds DESC"
    )
    fun observeTypeAggregates(): Flow<List<TypeAggregate>>

    @Query("SELECT * FROM experiment_records ORDER BY createdAt ASC")
    suspend fun allChronological(): List<ExperimentRecordEntity>

    @Query("DELETE FROM experiment_records")
    suspend fun clearAll()

    @Query("SELECT COUNT(*) FROM experiment_records")
    suspend fun count(): Int
}
