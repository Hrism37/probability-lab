package com.probabilitylab.app.core.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.probabilitylab.app.core.design.LabIcons
import com.probabilitylab.app.core.design.LabType
import com.probabilitylab.app.core.design.LocalReducedMotion
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.Radii
import com.probabilitylab.app.core.design.Spacing

/**
 * The single card primitive used across the product. Subtle vertical gradient, 1dp hairline
 * border and an optional press response; no heavy shadows or neon.
 */
@Composable
fun LabCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contentPadding: PaddingValues = PaddingValues(Spacing.cardPadding),
    highlighted: Boolean = false,
    borderColor: Color? = null,
    content: @Composable ColumnScope.() -> Unit
) {
    val palette = LocalPalette.current
    val reduced = LocalReducedMotion.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduced) 0.992f else 1f,
        animationSpec = tween(120),
        label = "cardScale"
    )
    val shape = Radii.card
    Box(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(shape)
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        if (highlighted) palette.accentSoft else palette.surfaceCard,
                        palette.surface
                    )
                )
            )
            .border(
                BorderStroke(
                    1.dp,
                    borderColor ?: if (highlighted) palette.accent.copy(alpha = 0.45f) else palette.border
                ),
                shape
            )
            .then(
                if (onClick != null) {
                    Modifier.clickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = onClick
                    )
                } else Modifier
            )
            .padding(contentPadding)
    ) {
        Column(content = content)
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    subtitle: String? = null,
    action: (@Composable () -> Unit)? = null
) {
    val palette = LocalPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(Modifier.weight(1f)) {
            if (eyebrow != null) {
                Text(
                    text = eyebrow.uppercase(),
                    style = LabType.Label,
                    color = palette.accent
                )
                Spacer(Modifier.height(6.dp))
            }
            Text(title, style = LabType.Title, color = palette.textPrimary)
            if (subtitle != null) {
                Spacer(Modifier.height(4.dp))
                Text(subtitle, style = LabType.Body, color = palette.textSecondary)
            }
        }
        if (action != null) {
            Spacer(Modifier.width(12.dp))
            action()
        }
    }
}

@Composable
fun LabelPill(
    text: String,
    modifier: Modifier = Modifier,
    color: Color? = null,
    background: Color? = null,
    icon: ImageVector? = null
) {
    val palette = LocalPalette.current
    val fg = color ?: palette.teal
    Row(
        modifier = modifier
            .clip(Radii.pillShape)
            .background(background ?: fg.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = fg, modifier = Modifier.size(12.dp))
            Spacer(Modifier.width(5.dp))
        }
        Text(text.uppercase(), style = LabType.Label, color = fg)
    }
}

@Composable
fun DisclaimerNote(
    text: String,
    modifier: Modifier = Modifier,
    compact: Boolean = false
) {
    val palette = LocalPalette.current
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(Radii.card)
            .background(palette.tealSoft.copy(alpha = if (palette.isDark) 0.35f else 1f))
            .border(1.dp, palette.teal.copy(alpha = 0.18f), Radii.card)
            .padding(horizontal = if (compact) 12.dp else 14.dp, vertical = if (compact) 10.dp else 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(
            imageVector = LabIcons.Shield,
            contentDescription = null,
            tint = palette.teal,
            modifier = Modifier.size(15.dp).padding(top = 1.dp)
        )
        Spacer(Modifier.width(9.dp))
        Text(
            text = text,
            style = LabType.Caption,
            color = if (palette.isDark) palette.textSecondary else palette.textSecondary,
            lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified
        )
    }
}

@Composable
fun InfoNote(
    text: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = LabIcons.Sparkle,
    tint: Color? = null
) {
    val palette = LocalPalette.current
    val c = tint ?: palette.accent
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(Radii.small)
            .background(c.copy(alpha = 0.07f))
            .padding(12.dp),
        verticalAlignment = Alignment.Top
    ) {
        Icon(icon, contentDescription = null, tint = c, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(8.dp))
        Text(text, style = LabType.Caption, color = palette.textSecondary)
    }
}

@Composable
fun LabDivider(modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(palette.border.copy(alpha = 0.7f))
    )
}

@Composable
fun ScreenHeader(
    title: String,
    subtitle: String?,
    modifier: Modifier = Modifier,
    eyebrow: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val palette = LocalPalette.current
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.Top
    ) {
        Column(Modifier.weight(1f)) {
            if (eyebrow != null) {
                Text(eyebrow.uppercase(), style = LabType.Label, color = palette.accent)
                Spacer(Modifier.height(8.dp))
            }
            Text(title, style = LabType.Headline, color = palette.textPrimary)
            if (subtitle != null) {
                Spacer(Modifier.height(6.dp))
                Text(subtitle, style = LabType.Body, color = palette.textSecondary)
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun EmptyState(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector = LabIcons.Chart
) {
    val palette = LocalPalette.current
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = Spacing.xxl),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(23.dp))
                .background(palette.accentSoft),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, contentDescription = null, tint = palette.accent, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.height(14.dp))
        Text(title, style = LabType.Subtitle, color = palette.textPrimary, textAlign = TextAlign.Center)
        Spacer(Modifier.height(5.dp))
        Text(
            message,
            style = LabType.Caption,
            color = palette.textSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 28.dp)
        )
    }
}
