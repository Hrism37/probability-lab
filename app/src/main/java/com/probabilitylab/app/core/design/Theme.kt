package com.probabilitylab.app.core.design

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

/** Theme mode selected by the user. */
enum class ThemeMode { DARK, LIGHT, SYSTEM }

/** Chart-related user preferences, exposed to chart composables. */
data class ChartPreferences(
    val animationsEnabled: Boolean = true,
    val showGrid: Boolean = true,
    val showTheoryOverlay: Boolean = true
)

val LocalLabColors = staticCompositionLocalOf { LabColors }
val LocalChartPreferences = staticCompositionLocalOf { ChartPreferences() }
val LocalReducedMotion = staticCompositionLocalOf { false }

/**
 * Resolved semantic palette used by every screen. Keeping this in one place makes the
 * light and dark variants interchangeable without sprinkling conditionals across the UI.
 */
data class LabPalette(
    val background: Color,
    val backgroundElevated: Color,
    val surface: Color,
    val surfaceCard: Color,
    val surfaceCardHover: Color,
    val border: Color,
    val borderStrong: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val textTertiary: Color,
    val accent: Color,
    val accentMuted: Color,
    val accentSoft: Color,
    val teal: Color,
    val tealMuted: Color,
    val tealSoft: Color,
    val warning: Color,
    val danger: Color,
    val success: Color,
    val isDark: Boolean
)

fun darkPalette() = LabPalette(
    background = LabColors.Background,
    backgroundElevated = LabColors.BackgroundElevated,
    surface = LabColors.Surface,
    surfaceCard = LabColors.SurfaceCard,
    surfaceCardHover = LabColors.SurfaceCardHover,
    border = LabColors.Border,
    borderStrong = LabColors.BorderStrong,
    textPrimary = LabColors.TextPrimary,
    textSecondary = LabColors.TextSecondary,
    textTertiary = LabColors.TextTertiary,
    accent = LabColors.Accent,
    accentMuted = LabColors.AccentMuted,
    accentSoft = LabColors.AccentSoft,
    teal = LabColors.Teal,
    tealMuted = LabColors.TealMuted,
    tealSoft = LabColors.TealSoft,
    warning = LabColors.Warning,
    danger = LabColors.Danger,
    success = LabColors.Success,
    isDark = true
)

fun lightPalette() = LabPalette(
    background = LabColors.LightBackground,
    backgroundElevated = Color(0xFFEEF1F6),
    surface = LabColors.LightSurface,
    surfaceCard = LabColors.LightSurfaceCard,
    surfaceCardHover = Color(0xFFF4F6FA),
    border = LabColors.LightBorder,
    borderStrong = Color(0xFFC4CCD8),
    textPrimary = LabColors.LightTextPrimary,
    textSecondary = LabColors.LightTextSecondary,
    textTertiary = LabColors.LightTextTertiary,
    accent = LabColors.LightAccent,
    accentMuted = Color(0xFF8A9BD0),
    accentSoft = LabColors.LightAccentSoft,
    teal = LabColors.LightTeal,
    tealMuted = Color(0xFF7CBBAF),
    tealSoft = LabColors.LightTealSoft,
    warning = Color(0xFF9A6B1E),
    danger = Color(0xFFB04545),
    success = LabColors.LightTeal,
    isDark = false
)

val LocalPalette = staticCompositionLocalOf { darkPalette() }

@Composable
fun ProbabilityLabTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    animationsEnabled: Boolean = true,
    chartPreferences: ChartPreferences = ChartPreferences(),
    content: @Composable () -> Unit
) {
    val dark = when (themeMode) {
        ThemeMode.DARK -> true
        ThemeMode.LIGHT -> false
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }
    val palette = if (dark) darkPalette() else lightPalette()
    val scheme = if (dark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = Color(0xFF0A0E16),
            secondary = palette.teal,
            onSecondary = Color(0xFF06110F),
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceCard,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border,
            error = palette.danger
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = Color.White,
            secondary = palette.teal,
            onSecondary = Color.White,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.surface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.surfaceCard,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.border,
            error = palette.danger
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !dark
                isAppearanceLightNavigationBars = !dark
            }
        }
    }

    CompositionLocalProvider(
        LocalPalette provides palette,
        LocalLabColors provides LabColors,
        LocalChartPreferences provides chartPreferences,
        LocalReducedMotion provides !animationsEnabled
    ) {
        MaterialTheme(
            colorScheme = scheme,
            typography = labTypography(),
            content = content
        )
    }
}
