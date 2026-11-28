package com.probabilitylab.app.core.design

import androidx.compose.ui.graphics.Color

/**
 * Central colour system. The palette is deliberately restrained: one cool blue accent,
 * one teal secondary accent, and a small family of near-black neutrals.
 */
object LabColors {
    // Dark palette (default)
    val Background = Color(0xFF090B10)
    val BackgroundElevated = Color(0xFF0C0F16)
    val Surface = Color(0xFF10141C)
    val SurfaceCard = Color(0xFF161B25)
    val SurfaceCardHover = Color(0xFF1A202C)
    val Border = Color(0xFF262D39)
    val BorderStrong = Color(0xFF333B4A)
    val TextPrimary = Color(0xFFF2F4F8)
    val TextSecondary = Color(0xFF929BAA)
    val TextTertiary = Color(0xFF5F6878)
    val Accent = Color(0xFF8BA8FF)
    val AccentMuted = Color(0xFF5A6FA8)
    val AccentSoft = Color(0x1F8BA8FF)
    val Teal = Color(0xFF72D6C0)
    val TealMuted = Color(0xFF3E7D71)
    val TealSoft = Color(0x1F72D6C0)
    val Warning = Color(0xFFE6B566)
    val Danger = Color(0xFFE07A7A)
    val Success = Color(0xFF72D6C0)
    val Overlay = Color(0xB3000000)

    // Light palette
    val LightBackground = Color(0xFFF5F7FA)
    val LightSurface = Color(0xFFFFFFFF)
    val LightSurfaceCard = Color(0xFFFFFFFF)
    val LightBorder = Color(0xFFDDE2EA)
    val LightTextPrimary = Color(0xFF141922)
    val LightTextSecondary = Color(0xFF5B6574)
    val LightTextTertiary = Color(0xFF8B949F)
    val LightAccent = Color(0xFF3F5FBF)
    val LightAccentSoft = Color(0x143F5FBF)
    val LightTeal = Color(0xFF1E8F7D)
    val LightTealSoft = Color(0x141E8F7D)
}
