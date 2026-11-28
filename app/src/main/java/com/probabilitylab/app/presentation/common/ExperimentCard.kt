package com.probabilitylab.app.presentation.common

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.probabilitylab.app.core.components.LabCard
import com.probabilitylab.app.core.design.LabIcons
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.Radii
import com.probabilitylab.app.core.design.Spacing

/**
 * Shared experiment entry card: original line icon in a tinted well, concise copy and a quiet
 * arrow affordance. Uses LabCard's built-in press scale so feedback stays subtle.
 */
@Composable
fun ExperimentEntryCard(
    entry: ExperimentEntry,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = LocalPalette.current
    val tint = entry.tint(palette.accent, palette.teal)
    LabCard(modifier = modifier.fillMaxWidth(), onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .background(tint.copy(alpha = 0.12f), RoundedCornerShape(Radii.md)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = entry.icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(Modifier.width(Spacing.md))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = entry.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = palette.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(Modifier.width(Spacing.xs))
                    Text(
                        text = entry.tag,
                        style = MaterialTheme.typography.labelSmall,
                        color = palette.textTertiary
                    )
                }
                Spacer(Modifier.height(Spacing.xxs))
                Text(
                    text = entry.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = palette.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Spacer(Modifier.width(Spacing.sm))
            Icon(
                imageVector = LabIcons.ArrowUpRight,
                contentDescription = "进入实验",
                tint = palette.textTertiary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

private fun ExperimentEntry.tint(accent: Color, teal: Color): Color = when (type) {
    com.probabilitylab.app.domain.model.ExperimentType.WHEEL -> accent
    com.probabilitylab.app.domain.model.ExperimentType.DICE -> teal
    com.probabilitylab.app.domain.model.ExperimentType.CARDS -> Color(0xFFE5B567)
    com.probabilitylab.app.domain.model.ExperimentType.RANDOM_NUMBER -> Color(0xFF7BD88F)
    com.probabilitylab.app.domain.model.ExperimentType.CASINO -> Color(0xFFE07A7A)
}
