package com.probabilitylab.app.core.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.probabilitylab.app.core.design.LocalPalette

/**
 * Ambient background: a deep vertical gradient, two extremely soft coloured glows and a
 * whisper of noise. Everything stays below 6% opacity so text contrast is untouched.
 */
@Composable
fun LabBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val palette = LocalPalette.current
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    0f to palette.backgroundElevated,
                    0.45f to palette.background,
                    1f to palette.background
                )
            )
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val glowRadius = size.maxDimension * 0.55f
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.accent.copy(alpha = if (palette.isDark) 0.075f else 0.05f), Color.Transparent),
                    center = Offset(size.width * 0.08f, size.height * 0.02f),
                    radius = glowRadius
                ),
                radius = glowRadius,
                center = Offset(size.width * 0.08f, size.height * 0.02f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.teal.copy(alpha = if (palette.isDark) 0.045f else 0.03f), Color.Transparent),
                    center = Offset(size.width * 0.95f, size.height * 0.16f),
                    radius = glowRadius * 0.7f
                ),
                radius = glowRadius * 0.7f,
                center = Offset(size.width * 0.95f, size.height * 0.16f)
            )
            if (palette.isDark) {
                drawNoise()
            }
        }
        content()
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNoise() {
    val step = 23f
    var y = 4f
    var row = 0
    while (y < size.height) {
        var x = if (row % 2 == 0) 3f else 14f
        while (x < size.width) {
            // Deterministic pseudo-random placement, no allocation and no per-frame randomness.
            val hash = ((x * 31f + y * 17f + row * 13f).toInt() * 1103515245 + 12345)
            val jitter = (hash and 0xFF) / 255f
            drawCircle(
                color = Color.White.copy(alpha = 0.012f + jitter * 0.018f),
                radius = 0.6f + jitter * 0.7f,
                center = Offset(x + jitter * 4f, y + jitter * 3f)
            )
            x += step
        }
        y += step
        row++
    }
}
