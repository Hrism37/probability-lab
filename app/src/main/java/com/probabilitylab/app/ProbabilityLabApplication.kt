package com.probabilitylab.app

import android.app.Application
import com.probabilitylab.app.data.local.LabDatabase
import com.probabilitylab.app.data.preferences.SettingsRepository
import com.probabilitylab.app.data.repository.ExperimentRepository

/**
 * 极简手动依赖容器。应用完全离线，没有任何网络客户端。
 */
class ProbabilityLabApplication : Application() {
    val database: LabDatabase by lazy { LabDatabase.get(this) }
    val experimentRepository: ExperimentRepository by lazy { ExperimentRepository(database.experimentDao()) }
    val settingsRepository: SettingsRepository by lazy { SettingsRepository(this) }
}
