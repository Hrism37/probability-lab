package com.probabilitylab.app.data.preferences

import android.content.Context
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException

private val Context.labDataStore by preferencesDataStore(name = "lab_settings")

/** 用户偏好，全部保存在本机 DataStore。 */
data class LabPreferences(
    val themeMode: String = "SYSTEM",
    val animationsEnabled: Boolean = true,
    val showGrid: Boolean = true,
    val showTheoryOverlay: Boolean = true,
    val defaultExperiment: String = "wheel",
    val saveRecords: Boolean = true,
    val defaultBatchSize: Int = 100,
    val luckValue: Int = 0,
    val fastMode: Boolean = false,
    val fixedSeed: Boolean = false
) {
    companion object {
        val DEFAULT = LabPreferences()
        const val THEME_DARK = "DARK"
        const val THEME_LIGHT = "LIGHT"
        const val THEME_SYSTEM = "SYSTEM"
    }
}

class SettingsRepository(context: Context) {
    private val dataStore = context.applicationContext.labDataStore

    val preferences: Flow<LabPreferences> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map(::toPreferences)

    suspend fun setThemeMode(value: String) = edit { it[Keys.THEME] = normalizeTheme(value) }
    suspend fun setAnimationsEnabled(value: Boolean) = edit { it[Keys.ANIMATIONS] = value }
    suspend fun setShowGrid(value: Boolean) = edit { it[Keys.GRID] = value }
    suspend fun setShowTheoryOverlay(value: Boolean) = edit { it[Keys.THEORY] = value }
    suspend fun setDefaultExperiment(value: String) = edit { it[Keys.DEFAULT_EXPERIMENT] = value }
    suspend fun setSaveRecords(value: Boolean) = edit { it[Keys.SAVE_RECORDS] = value }
    suspend fun setDefaultBatchSize(value: Int) = edit { it[Keys.BATCH] = value.coerceIn(10, 10_000) }
    suspend fun setLuckValue(value: Int) = edit { it[Keys.LUCK] = value.coerceIn(-100, 100) }
    suspend fun setFastMode(value: Boolean) = edit { it[Keys.FAST_MODE] = value }
    suspend fun setFixedSeed(value: Boolean) = edit { it[Keys.FIXED_SEED] = value }

    private suspend fun edit(block: (androidx.datastore.preferences.core.MutablePreferences) -> Unit) {
        dataStore.edit { block(it) }
    }

    private fun toPreferences(prefs: Preferences): LabPreferences {
        val defaults = LabPreferences.DEFAULT
        return LabPreferences(
            themeMode = normalizeTheme(prefs[Keys.THEME] ?: defaults.themeMode),
            animationsEnabled = prefs[Keys.ANIMATIONS] ?: defaults.animationsEnabled,
            showGrid = prefs[Keys.GRID] ?: defaults.showGrid,
            showTheoryOverlay = prefs[Keys.THEORY] ?: defaults.showTheoryOverlay,
            defaultExperiment = prefs[Keys.DEFAULT_EXPERIMENT] ?: defaults.defaultExperiment,
            saveRecords = prefs[Keys.SAVE_RECORDS] ?: defaults.saveRecords,
            defaultBatchSize = (prefs[Keys.BATCH] ?: defaults.defaultBatchSize).coerceIn(10, 10_000),
            luckValue = (prefs[Keys.LUCK] ?: defaults.luckValue).coerceIn(-100, 100),
            fastMode = prefs[Keys.FAST_MODE] ?: defaults.fastMode,
            fixedSeed = prefs[Keys.FIXED_SEED] ?: defaults.fixedSeed
        )
    }

    private fun normalizeTheme(value: String): String = when (value.uppercase()) {
        LabPreferences.THEME_DARK -> LabPreferences.THEME_DARK
        LabPreferences.THEME_LIGHT -> LabPreferences.THEME_LIGHT
        else -> LabPreferences.THEME_SYSTEM
    }

    private object Keys {
        val THEME = stringPreferencesKey("theme_mode")
        val ANIMATIONS = booleanPreferencesKey("animations_enabled")
        val GRID = booleanPreferencesKey("chart_grid")
        val THEORY = booleanPreferencesKey("chart_theory")
        val DEFAULT_EXPERIMENT = stringPreferencesKey("default_experiment")
        val SAVE_RECORDS = booleanPreferencesKey("save_records")
        val BATCH = intPreferencesKey("default_batch_size")
        val LUCK = intPreferencesKey("luck_value")
        val FAST_MODE = booleanPreferencesKey("fast_mode")
        val FIXED_SEED = booleanPreferencesKey("fixed_seed")
    }
}
