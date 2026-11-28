package com.probabilitylab.app.core.window

import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Width buckets aligned with Material 3 window size classes, but implemented locally so the
 * layout decision is a pure function that can be unit-tested without an Activity.
 */
enum class WindowWidthClass { COMPACT, MEDIUM, EXPANDED }

data class WindowInfo(
    val width: Dp = 0.dp,
    val height: Dp = 0.dp,
    val widthClass: WindowWidthClass = WindowWidthClass.COMPACT,
    val isLandscape: Boolean = false
) {
    val isTablet: Boolean get() = widthClass != WindowWidthClass.COMPACT
}

val LocalWindowInfo = staticCompositionLocalOf { WindowInfo() }

/** 0..599dp phones, 600..839dp small tablets / split screen, 840dp+ large tablets. */
fun widthClassFor(width: Dp): WindowWidthClass = when {
    width < 600.dp -> WindowWidthClass.COMPACT
    width < 840.dp -> WindowWidthClass.MEDIUM
    else -> WindowWidthClass.EXPANDED
}

/** Number of dashboard cards per row for a given window. */
fun dashboardColumns(width: Dp): Int = when {
    width < 600.dp -> 1
    width < 1000.dp -> 2
    else -> 2
}

/** Width of the permanently visible navigation area. */
fun navigationRailWidth(width: Dp): Dp = if (width < 840.dp) 80.dp else 220.dp
