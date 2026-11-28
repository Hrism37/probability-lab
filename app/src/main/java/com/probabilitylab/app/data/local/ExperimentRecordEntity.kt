package com.probabilitylab.app.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

/**
 * 一条本地实验记录。所有数据只保存在设备内，不会上传。
 */
@Entity(
    tableName = "experiment_records",
    indices = [Index("createdAt"), Index("type")]
)
data class ExperimentRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    /** 见 [com.probabilitylab.app.domain.model.ExperimentType.storageKey]。 */
    val type: String,
    val createdAt: Long,
    val title: String,
    val outcome: String,
    val rounds: Int,
    val theoreticalProbability: Double? = null,
    val observedFrequency: Double? = null,
    /** 该记录产生时的运气值；普通实验为 null。 */
    val luckValue: Int? = null,
    /** 赌场模拟的净代币变化；普通实验为 null。 */
    val netUnits: Double? = null,
    /** 实验的附加明细，JSON 字符串。 */
    val detailsJson: String = "{}"
)

/** 按实验类型聚合的统计结果。 */
data class TypeAggregate(
    val type: String,
    val recordCount: Int,
    val totalRounds: Long
)
