package com.probabilitylab.app.core.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.probabilitylab.app.core.design.LabType
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.LocalReducedMotion
import com.probabilitylab.app.core.design.Radii
import com.probabilitylab.app.core.util.Format
import kotlin.math.abs
import kotlin.math.roundToInt

/** Smoothly counts a numeric value to its new target. */
@Composable
fun AnimatedNumber(
    value: Double,
    modifier: Modifier = Modifier,
    style: TextStyle = LabType.Number,
    color: Color? = null,
    formatter: (Double) -> String = { Format.decimal(it, 2) }
) {
    val palette = LocalPalette.current
    val reduced = LocalReducedMotion.current
    val animatable = remember { Animatable(value.toFloat()) }
    LaunchedEffect(value) {
        if (reduced) {
            animatable.snapTo(value.toFloat())
        } else {
            animatable.animateTo(
                targetValue = value.toFloat(),
                animationSpec = tween(520, easing = FastOutSlowInEasing)
            )
        }
    }
    Text(
        text = formatter(animatable.value.toDouble()),
        style = style,
        color = color ?: palette.textPrimary,
        modifier = modifier,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis
    )
}

@Composable
fun StatTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    caption: String? = null,
    accent: Color? = null,
    animateValue: Double? = null,
    formatter: (Double) -> String = { Format.decimal(it, 2) }
) {
    val palette = LocalPalette.current
    LabCard(modifier = modifier, contentPadding = androidx.compose.foundation.layout.PaddingValues(14.dp)) {
        Text(label.uppercase(), style = LabType.Label, color = palette.textSecondary, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.height(8.dp))
        if (animateValue != null) {
            AnimatedNumber(
                value = animateValue,
                style = LabType.Number,
                color = accent ?: palette.textPrimary,
                formatter = formatter
            )
        } else {
            Text(
                value,
                style = LabType.Number,
                color = accent ?: palette.textPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (caption != null) {
            Spacer(Modifier.height(4.dp))
            Text(caption, style = LabType.Caption, color = palette.textTertiary, maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
    }
}

/**
 * A two-marker comparison bar: the accent fill is the observed frequency, the thin light
 * line is the theoretical probability. Used wherever theory meets simulation.
 */
@Composable
fun DeviationBar(
    theoretical: Double,
    observed: Double,
    modifier: Modifier = Modifier,
    scaleMax: Double = 1.0
) {
    val palette = LocalPalette.current
    val diff = observed - theoretical
    Column(modifier.fillMaxWidth()) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(Radii.pillShape)
                .background(palette.surface)
        ) {
            Box(
                Modifier
                    .fillMaxWidth((observed / scaleMax).coerceIn(0.0, 1.0).toFloat())
                    .height(10.dp)
                    .clip(Radii.pillShape)
                    .background(if (abs(diff) <= 0.03) palette.teal else palette.accent)
            )
            Box(
                Modifier
                    .fillMaxWidth((theoretical / scaleMax).coerceIn(0.0, 1.0).toFloat())
                    .height(10.dp)
                    .padding(end = 1.5.dp)
                    .width(1.5.dp)
                    .background(palette.textPrimary)
            )
        }
        Spacer(Modifier.height(5.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(
                "理论 ${Format.percent(theoretical)}",
                style = LabType.Caption,
                color = palette.textSecondary
            )
            Text(
                "实际 ${Format.percent(observed)}（${Format.signedPoints(diff)}）",
                style = LabType.Caption,
                color = if (abs(diff) <= 0.03) palette.teal else palette.textSecondary
            )
        }
    }
}

@Composable
fun ChartLegend(
    items: List<Pair<String, Color>>,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.take(6).forEach { (label, color) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(color)
                )
                Spacer(Modifier.width(6.dp))
                Text(label, style = LabType.Caption, color = LocalPalette.current.textSecondary, maxLines = 1)
            }
        }
    }
}

/** Compact delta indicator used in comparison tables. */
@Composable
fun DeltaText(
    diff: Double,
    modifier: Modifier = Modifier,
    digits: Int = 2
) {
    val palette = LocalPalette.current
    val color = when {
        abs(diff) < 0.0005 -> palette.textTertiary
        diff > 0 -> palette.teal
        else -> palette.warning
    }
    Text(
        text = Format.signedPoints(diff, digits),
        style = LabType.NumberSmall,
        color = color,
        modifier = modifier
    )
}

@Composable
fun MetricPair(
    leftLabel: String,
    leftValue: String,
    rightLabel: String,
    rightValue: String,
    modifier: Modifier = Modifier
) {
    val palette = LocalPalette.current
    Row(modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Column(Modifier.weight(1f)) {
            Text(leftLabel.uppercase(), style = LabType.Label, color = palette.textTertiary, maxLines = 1)
            Spacer(Modifier.height(5.dp))
            Text(leftValue, style = LabType.Number, color = palette.textPrimary, maxLines = 1)
        }
        Box(Modifier.width(1.dp).height(34.dp).background(palette.border))
        Column(Modifier.weight(1f)) {
            Text(rightLabel.uppercase(), style = LabType.Label, color = palette.textTertiary, maxLines = 1)
            Spacer(Modifier.height(5.dp))
            Text(rightValue, style = LabType.Number, color = palette.textPrimary, maxLines = 1)
        }
    }
}

/** Percentage rounded for compact labels. */
fun pctLabel(fraction: Double, digits: Int = 1): String =
    "${(fraction * 100.0 * Math.pow(10.0, digits.toDouble())).roundToInt() / Math.pow(10.0, digits.toDouble())}%"
