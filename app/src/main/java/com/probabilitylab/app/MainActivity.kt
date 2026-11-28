package com.probabilitylab.app

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.probabilitylab.app.core.design.ChartPreferences
import com.probabilitylab.app.core.design.ProbabilityLabTheme
import com.probabilitylab.app.core.design.ThemeMode
import com.probabilitylab.app.data.preferences.LabPreferences
import com.probabilitylab.app.presentation.ProbabilityLabRoot

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        val app = application as ProbabilityLabApplication
        setContent {
            val preferences by app.settingsRepository.preferences
                .collectAsStateWithLifecycle(initialValue = LabPreferences.DEFAULT)
            ProbabilityLabTheme(
                themeMode = when (preferences.themeMode) {
                    LabPreferences.THEME_DARK -> ThemeMode.DARK
                    LabPreferences.THEME_LIGHT -> ThemeMode.LIGHT
                    else -> ThemeMode.SYSTEM
                },
                animationsEnabled = preferences.animationsEnabled,
                chartPreferences = ChartPreferences(
                    animationsEnabled = preferences.animationsEnabled,
                    showGrid = preferences.showGrid,
                    showTheoryOverlay = preferences.showTheoryOverlay
                )
            ) {
                ProbabilityLabRoot(app)
            }
        }
    }
}
