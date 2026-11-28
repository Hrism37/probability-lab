package com.probabilitylab.app.core.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.probabilitylab.app.core.design.LabType
import com.probabilitylab.app.core.design.LocalReducedMotion
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.Radii
import com.probabilitylab.app.core.design.Spacing

@Composable
fun PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val palette = LocalPalette.current
    val reduced = LocalReducedMotion.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduced) 0.98f else 1f,
        animationSpec = tween(110),
        label = "primaryButtonScale"
    )
    val alpha = if (enabled) 1f else 0.42f
    Row(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale; this.alpha = alpha }
            .clip(Radii.pillShape)
            .background(
                Brush.horizontalGradient(
                    listOf(
                        palette.accent.copy(alpha = 0.98f),
                        palette.accent.copy(alpha = 0.82f)
                    )
                )
            )
            .border(1.dp, Color.White.copy(alpha = 0.14f), Radii.pillShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .defaultMinSize(minHeight = 46.dp)
            .padding(horizontal = 22.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = Color(0xFF0A0E16), modifier = Modifier.size(17.dp))
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = LabType.Subtitle,
            color = Color(0xFF0A0E16),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null
) {
    val palette = LocalPalette.current
    val reduced = LocalReducedMotion.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed && !reduced) 0.98f else 1f,
        animationSpec = tween(110),
        label = "secondaryButtonScale"
    )
    Row(
        modifier = modifier
            .graphicsLayer { scaleX = scale; scaleY = scale }
            .clip(Radii.pillShape)
            .background(palette.surfaceCard)
            .border(1.dp, palette.borderStrong.copy(alpha = if (enabled) 0.9f else 0.4f), Radii.pillShape)
            .clickable(
                interactionSource = interaction,
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            )
            .defaultMinSize(minHeight = 46.dp)
            .padding(horizontal = 20.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Icon(
                icon,
                contentDescription = null,
                tint = if (enabled) palette.accent else palette.textTertiary,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(8.dp))
        }
        Text(
            text = text,
            style = LabType.Subtitle,
            color = if (enabled) palette.textPrimary else palette.textTertiary,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun GhostButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    color: Color? = null
) {
    val palette = LocalPalette.current
    Text(
        text = text,
        style = LabType.Body,
        color = color ?: palette.accent,
        modifier = modifier
            .clip(Radii.small)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                role = Role.Button,
                onClick = onClick
            )
            .padding(horizontal = 10.dp, vertical = 8.dp)
    )
}

@Composable
fun SquareIconButton(
    icon: ImageVector,
    contentDescription: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tint: Color? = null,
    enabled: Boolean = true
) {
    val palette = LocalPalette.current
    Box(
        modifier = modifier
            .size(42.dp)
            .clip(RoundedCornerShape(13.dp))
            .background(palette.surfaceCard)
            .border(1.dp, palette.border, RoundedCornerShape(13.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.Button,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint ?: if (enabled) palette.textPrimary else palette.textTertiary,
            modifier = Modifier.size(18.dp)
        )
    }
}

/** Compact segmented selector used for modes and experiment sizes. */
@Composable
fun SegmentedControl(
    options: List<String>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPalette.current
    Row(
        modifier = modifier
            .clip(Radii.pillShape)
            .background(palette.surface)
            .border(1.dp, palette.border, Radii.pillShape)
            .padding(3.dp),
        horizontalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        options.forEachIndexed { index, label ->
            val selected = index == selectedIndex
            val bg by animateColorAsState(
                if (selected) palette.accentSoft.copy(alpha = 0.9f) else Color.Transparent,
                tween(180),
                label = "segmentBg"
            )
            val fg by animateColorAsState(
                if (selected) palette.accent else palette.textSecondary,
                tween(180),
                label = "segmentFg"
            )
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(Radii.pillShape)
                    .background(bg)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        role = Role.RadioButton,
                        onClick = { onSelect(index) }
                    )
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = label,
                    style = LabType.Caption,
                    color = fg,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ChoiceChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    val palette = LocalPalette.current
    val bg by animateColorAsState(
        if (selected) palette.accentSoft else palette.surface,
        tween(160),
        label = "chipBg"
    )
    val border by animateColorAsState(
        if (selected) palette.accent.copy(alpha = 0.6f) else palette.border,
        tween(160),
        label = "chipBorder"
    )
    Box(
        modifier = modifier
            .clip(Radii.pillShape)
            .background(bg)
            .border(1.dp, border, Radii.pillShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick
            )
            .padding(horizontal = 14.dp, vertical = 9.dp)
    ) {
        Text(
            text = label,
            style = LabType.Caption,
            color = when {
                !enabled -> palette.textTertiary
                selected -> palette.accent
                else -> palette.textSecondary
            }
        )
    }
}

/** Emphasised numeric badge used next to sliders and steppers. */
@Composable
fun ValueBadge(
    value: String,
    modifier: Modifier = Modifier,
    color: Color? = null
) {
    val palette = LocalPalette.current
    Box(
        modifier = modifier
            .clip(Radii.small)
            .background(palette.surface)
            .border(1.dp, palette.border, Radii.small)
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(value, style = LabType.NumberSmall, color = color ?: palette.textPrimary)
    }
}
