package com.probabilitylab.app.core.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.probabilitylab.app.core.design.LabPalette
import com.probabilitylab.app.core.design.LabType
import com.probabilitylab.app.core.design.LocalChartPreferences
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.LocalReducedMotion
import com.probabilitylab.app.core.util.Format
import kotlin.math.abs
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.max
import kotlin.math.min
import kotlin.math.pow
import kotlin.math.roundToInt

/** One line of data inside a chart. */
data class ChartSeries(
    val name: String,
    val values: List<Float>,
    val color: Color? = null
)

/** One arc of a donut chart. */
data class DonutSlice(
    val label: String,
    val value: Float,
    val color: Color? = null
)

/** Canonical chart palette, derived from the active semantic palette. */
@Composable
fun rememberChartColors(): List<Color> {
    val palette = LocalPalette.current
    return remember(palette) {
        listOf(
            palette.accent,
            palette.teal,
            palette.warning,
            palette.danger,
            palette.accentMuted,
            palette.tealMuted
        )
    }
}

@Composable
private fun chartProgress(key: Any?): Animatable<Float, AnimationVector1D> {
    val reduced = LocalReducedMotion.current || !LocalChartPreferences.current.animationsEnabled
    val animatable = remember { Animatable(if (reduced) 1f else 0f) }
    LaunchedEffect(key, reduced) {
        if (reduced) {
            animatable.snapTo(1f)
        } else {
            animatable.snapTo(0f)
            animatable.animateTo(1f, animationSpec = tween(620, easing = FastOutSlowInEasing))
        }
    }
    return animatable
}

/**
 * Grouped/ordinary bar chart drawn on Canvas. Supports up to six series, tap-to-inspect
 * and animated growth. The horizontal axis shows category labels, the vertical axis is
 * auto-scaled with a "nice" upper bound.
 */
@Composable
fun LabBarChart(
    labels: List<String>,
    series: List<ChartSeries>,
    modifier: Modifier = Modifier,
    height: Dp = 210.dp,
    valueFormatter: (Float) -> String = { Format.decimal(it.toDouble(), 0) },
    showValues: Boolean = false,
    yMaxOverride: Float? = null
) {
    val palette = LocalPalette.current
    val prefs = LocalChartPreferences.current
    val colors = rememberChartColors()
    val progress = chartProgress(labels to series)
    val measurer = rememberTextMeasurer()
    var selected by remember(labels, series) { mutableIntStateOf(-1) }

    val axisStyle = LabType.NumberSmall.copy(fontSize = 9.sp, color = palette.textTertiary)
    val categoryStyle = TextStyle(fontSize = 9.sp, color = palette.textSecondary)
    val valueStyle = TextStyle(
        fontSize = 8.sp,
        color = palette.textSecondary,
        fontWeight = FontWeight.Medium
    )
    val titleStyle = TextStyle(fontSize = 10.sp, color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
    val rowStyle = TextStyle(fontSize = 10.sp, color = palette.textSecondary)
    val resolvedColors = series.mapIndexed { i, s -> s.color ?: colors[i % colors.size] }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .pointerInput(labels, series) {
                detectTapGestures { offset ->
                    if (labels.isEmpty()) return@detectTapGestures
                    val plotLeft = 40.dp.toPx()
                    val plotRight = size.width - 6.dp.toPx()
                    if (offset.x < plotLeft || offset.x > plotRight) {
                        selected = -1
                        return@detectTapGestures
                    }
                    val slot = (plotRight - plotLeft) / labels.size
                    val index = ((offset.x - plotLeft) / slot).toInt().coerceIn(0, labels.lastIndex)
                    selected = if (selected == index) -1 else index
                }
            }
    ) {
        if (labels.isEmpty() || series.isEmpty()) return@Canvas
        val leftGutter = 40.dp.toPx()
        val topPad = 14.dp.toPx()
        val bottomGutter = 24.dp.toPx()
        val plotLeft = leftGutter
        val plotRight = size.width - 6.dp.toPx()
        val plotTop = topPad
        val plotBottom = size.height - bottomGutter
        if (plotRight <= plotLeft || plotBottom <= plotTop) return@Canvas

        val rawMax = series.maxOfOrNull { s -> s.values.maxOrNull() ?: 0f } ?: 0f
        val maxValue = (yMaxOverride ?: niceCeil(rawMax)).coerceAtLeast(0.0001f)
        val plotWidth = plotRight - plotLeft
        val plotHeight = plotBottom - plotTop

        drawYAxis(
            measurer = measurer,
            palette = palette,
            style = axisStyle,
            plotLeft = plotLeft,
            plotRight = plotRight,
            plotTop = plotTop,
            plotBottom = plotBottom,
            maxValue = maxValue,
            showGrid = prefs.showGrid,
            formatter = valueFormatter
        )

        val slot = plotWidth / labels.size
        val groupWidth = slot * 0.66f
        val barGap = 2.dp.toPx()
        val barWidth = max(2.dp.toPx(), (groupWidth - barGap * (series.size - 1)) / series.size)

        if (selected in labels.indices) {
            drawRoundRect(
                color = palette.accent.copy(alpha = 0.08f),
                topLeft = Offset(plotLeft + slot * selected + 1.dp.toPx(), plotTop),
                size = Size(slot - 2.dp.toPx(), plotHeight),
                cornerRadius = CornerRadius(6.dp.toPx())
            )
        }

        labels.forEachIndexed { index, _ ->
            val groupCenter = plotLeft + slot * (index + 0.5f)
            val groupLeft = groupCenter - groupWidth / 2f
            series.forEachIndexed { sIndex, s ->
                val value = s.values.getOrElse(index) { 0f }.coerceAtLeast(0f)
                val ratio = (value / maxValue).coerceIn(0f, 1f)
                val barHeight = plotHeight * ratio * progress.value
                if (barHeight <= 0.5f) return@forEachIndexed
                val left = groupLeft + sIndex * (barWidth + barGap)
                val top = plotBottom - barHeight
                drawRoundRect(
                    color = resolvedColors[sIndex],
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = CornerRadius(minOf(3.dp.toPx(), barWidth / 2f))
                )
                if (showValues && series.size == 1) {
                    val layout = measurer.measure(AnnotatedString(valueFormatter(value)), valueStyle)
                    val x = left + barWidth / 2f - layout.size.width / 2f
                    if (x >= 0f) {
                        drawText(layout, topLeft = Offset(x, top - layout.size.height - 3.dp.toPx()))
                    }
                }
            }
        }

        val step = if (labels.size <= 8) 1 else ceil(labels.size / 8.0).toInt()
        labels.forEachIndexed { index, label ->
            if (index % step != 0 && index != labels.lastIndex) return@forEachIndexed
            val centerX = plotLeft + slot * (index + 0.5f)
            val layout = measurer.measure(AnnotatedString(label), categoryStyle)
            val x = (centerX - layout.size.width / 2f)
                .coerceIn(2.dp.toPx(), size.width - layout.size.width - 2.dp.toPx())
            drawText(layout, topLeft = Offset(x, plotBottom + 7.dp.toPx()))
        }

        if (selected in labels.indices) {
            val rows = series.mapIndexed { i, s ->
                resolvedColors[i] to "${s.name}  ${valueFormatter(s.values.getOrElse(selected) { 0f })}"
            }
            drawChartTooltip(
                measurer = measurer,
                palette = palette,
                anchorX = plotLeft + slot * (selected + 0.5f),
                topLimit = plotTop,
                title = labels[selected],
                rows = rows,
                titleStyle = titleStyle,
                rowStyle = rowStyle
            )
        }
    }
}

/** Smooth line chart with optional fill and reference (theoretical) line. */
@Composable
fun LabLineChart(
    labels: List<String>,
    series: List<ChartSeries>,
    modifier: Modifier = Modifier,
    height: Dp = 210.dp,
    yMin: Float = 0f,
    yMax: Float? = null,
    valueFormatter: (Float) -> String = { Format.decimal(it.toDouble(), 2) },
    referenceLine: Float? = null,
    referenceLabel: String? = null,
    fill: Boolean = true
) {
    val palette = LocalPalette.current
    val prefs = LocalChartPreferences.current
    val colors = rememberChartColors()
    val progress = chartProgress(labels to series)
    val measurer = rememberTextMeasurer()
    var selected by remember(labels, series) { mutableIntStateOf(-1) }

    val axisStyle = LabType.NumberSmall.copy(fontSize = 9.sp, color = palette.textTertiary)
    val categoryStyle = TextStyle(fontSize = 9.sp, color = palette.textSecondary)
    val titleStyle = TextStyle(fontSize = 10.sp, color = palette.textPrimary, fontWeight = FontWeight.SemiBold)
    val rowStyle = TextStyle(fontSize = 10.sp, color = palette.textSecondary)
    val resolvedColors = series.mapIndexed { i, s -> s.color ?: colors[i % colors.size] }

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(height)
            .pointerInput(labels) {
                detectTapGestures { offset ->
                    if (labels.isEmpty()) return@detectTapGestures
                    val plotLeft = 40.dp.toPx()
                    val plotRight = size.width - 12.dp.toPx()
                    if (offset.x < plotLeft || offset.x > plotRight) {
                        selected = -1
                        return@detectTapGestures
                    }
                    val plotWidth = plotRight - plotLeft
                    val index = if (labels.size == 1) 0 else {
                        ((offset.x - plotLeft) / (plotWidth / (labels.size - 1))).roundToInt()
                    }
                    selected = if (selected == index) -1 else index.coerceIn(0, labels.lastIndex)
                }
            }
    ) {
        if (labels.isEmpty() || series.isEmpty()) return@Canvas
        val plotLeft = 40.dp.toPx()
        val plotRight = size.width - 12.dp.toPx()
        val plotTop = 14.dp.toPx()
        val plotBottom = size.height - 24.dp.toPx()
        if (plotRight <= plotLeft || plotBottom <= plotTop) return@Canvas

        val rawMax = series.maxOfOrNull { s -> s.values.maxOrNull() ?: 0f } ?: 0f
        val upper = (yMax ?: niceCeil(rawMax)).coerceAtLeast(yMin + 0.0001f)
        val plotWidth = plotRight - plotLeft
        val plotHeight = plotBottom - plotTop
        val count = labels.size

        fun xFor(index: Int): Float =
            if (count == 1) plotLeft + plotWidth / 2f
            else plotLeft + plotWidth * index / (count - 1f)

        fun yFor(value: Float): Float {
            val ratio = ((value - yMin) / (upper - yMin)).coerceIn(0f, 1f)
            return plotBottom - plotHeight * ratio
        }

        drawYAxis(
            measurer = measurer,
            palette = palette,
            style = axisStyle,
            plotLeft = plotLeft,
            plotRight = plotRight,
            plotTop = plotTop,
            plotBottom = plotBottom,
            maxValue = upper,
            minValue = yMin,
            showGrid = prefs.showGrid,
            formatter = valueFormatter
        )

        val revealRight = plotLeft + plotWidth * progress.value
        clipRect(left = plotLeft - 2.dp.toPx(), top = 0f, right = revealRight, bottom = size.height) {
            series.forEachIndexed { sIndex, s ->
                val color = resolvedColors[sIndex]
                val points = (0 until count).map { i ->
                    Offset(xFor(i), yFor(s.values.getOrElse(i) { 0f }))
                }
                if (fill && sIndex == 0) {
                    val fillPath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        points.drop(1).forEach { lineTo(it.x, it.y) }
                        lineTo(points.last().x, plotBottom)
                        lineTo(points.first().x, plotBottom)
                        close()
                    }
                    drawPath(
                        path = fillPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(color.copy(alpha = 0.18f), Color.Transparent),
                            startY = plotTop,
                            endY = plotBottom
                        )
                    )
                }
                val path = Path().apply {
                    moveTo(points.first().x, points.first().y)
                    points.drop(1).forEach { lineTo(it.x, it.y) }
                }
                drawPath(
                    path = path,
                    color = color,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                if (count <= 40) {
                    points.forEachIndexed { i, point ->
                        val radius = if (i == selected) 4.dp.toPx() else 2.4.dp.toPx()
                        drawCircle(color = color, radius = radius, center = point)
                    }
                }
            }
        }

        if (referenceLine != null && referenceLine in yMin..upper) {
            val y = yFor(referenceLine)
            drawLine(
                color = palette.textPrimary.copy(alpha = 0.45f),
                start = Offset(plotLeft, y),
                end = Offset(plotRight, y),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 5.dp.toPx()))
            )
            val layout = measurer.measure(
                AnnotatedString(referenceLabel ?: valueFormatter(referenceLine)),
                TextStyle(fontSize = 8.sp, color = palette.textSecondary)
            )
            drawText(
                layout,
                topLeft = Offset(
                    (plotRight - layout.size.width).coerceAtLeast(plotLeft),
                    (y - layout.size.height - 2.dp.toPx()).coerceAtLeast(0f)
                )
            )
        }

        val step = if (count <= 7) 1 else ceil(count / 7.0).toInt()
        labels.forEachIndexed { index, label ->
            if (index % step != 0 && index != labels.lastIndex) return@forEachIndexed
            val layout = measurer.measure(AnnotatedString(label), categoryStyle)
            val x = (xFor(index) - layout.size.width / 2f)
                .coerceIn(2.dp.toPx(), size.width - layout.size.width - 2.dp.toPx())
            drawText(layout, topLeft = Offset(x, plotBottom + 7.dp.toPx()))
        }

        if (selected in labels.indices) {
            val sx = xFor(selected)
            drawLine(
                color = palette.border,
                start = Offset(sx, plotTop),
                end = Offset(sx, plotBottom),
                strokeWidth = 1.dp.toPx()
            )
            val rows = series.mapIndexed { i, s ->
                resolvedColors[i] to "${s.name}  ${valueFormatter(s.values.getOrElse(selected) { 0f })}"
            }
            drawChartTooltip(
                measurer = measurer,
                palette = palette,
                anchorX = sx,
                topLimit = plotTop,
                title = labels[selected],
                rows = rows,
                titleStyle = titleStyle,
                rowStyle = rowStyle
            )
        }
    }
}

/**
 * Donut chart with a centred value. Animated clockwise reveal; thin gaps between slices
 * keep the chart readable even when values are close.
 */
@Composable
fun LabDonutChart(
    slices: List<DonutSlice>,
    modifier: Modifier = Modifier,
    diameter: Dp = 180.dp,
    strokeWidth: Dp = 22.dp,
    centerLabel: String? = null,
    centerValue: String? = null,
    showLegend: Boolean = true
) {
    val palette = LocalPalette.current
    val colors = rememberChartColors()
    val progress = chartProgress(slices)
    val total = slices.sumOf { it.value.toDouble() }.toFloat().coerceAtLeast(0.0001f)
    val resolved = slices.mapIndexed { i, slice -> slice to (slice.color ?: colors[i % colors.size]) }

    Column(modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(diameter), contentAlignment = Alignment.Center) {
            Canvas(Modifier.fillMaxSize()) {
                val stroke = strokeWidth.toPx()
                val inset = stroke / 2f
                val arcSize = Size(size.width - stroke, size.height - stroke)
                val gap = if (resolved.size > 1) 1.8f else 0f
                var cursor = -90f
                var remaining = 360f * progress.value
                resolved.forEach { (slice, color) ->
                    if (remaining <= 0f) return@forEach
                    val fullSweep = (slice.value / total) * 360f
                    val sweep = (fullSweep - gap).coerceAtLeast(0f)
                    val visible = minOf(sweep, remaining)
                    if (visible > 0.1f) {
                        drawArc(
                            color = color,
                            startAngle = cursor + gap / 2f,
                            sweepAngle = visible,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = arcSize,
                            style = Stroke(width = stroke, cap = StrokeCap.Butt)
                        )
                    }
                    cursor += fullSweep
                    remaining -= fullSweep
                }
            }
            if (centerValue != null) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (centerLabel != null) {
                        Text(
                            centerLabel,
                            style = LabType.Label,
                            color = palette.textTertiary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Spacer(Modifier.height(4.dp))
                    }
                    Text(centerValue, style = LabType.Number, color = palette.textPrimary, maxLines = 1)
                }
            }
        }
        if (showLegend && slices.isNotEmpty()) {
            Spacer(Modifier.height(14.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                resolved.forEach { (slice, color) ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            slice.label,
                            style = LabType.Caption,
                            color = palette.textSecondary,
                            modifier = Modifier.weight(1f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            Format.percent(slice.value / total.toDouble()),
                            style = LabType.NumberSmall,
                            color = palette.textPrimary
                        )
                    }
                }
            }
        }
    }
}

/** Histogram is a single-series bar chart with a compact value format. */
@Composable
fun LabHistogram(
    labels: List<String>,
    values: List<Float>,
    modifier: Modifier = Modifier,
    height: Dp = 200.dp,
    barColor: Color? = null,
    valueFormatter: (Float) -> String = { Format.decimal(it.toDouble(), 0) }
) {
    val palette = LocalPalette.current
    LabBarChart(
        labels = labels,
        series = listOf(ChartSeries("频数", values, barColor ?: palette.teal)),
        modifier = modifier,
        height = height,
        valueFormatter = valueFormatter
    )
}

/** Theory vs. simulation comparison: theory bars are translucent, observed bars solid. */
@Composable
fun LabTheoryObservedChart(
    labels: List<String>,
    theoretical: List<Float>,
    observed: List<Float>,
    modifier: Modifier = Modifier,
    height: Dp = 220.dp,
    valueFormatter: (Float) -> String = { Format.percent(it.toDouble(), 1) },
    yMaxOverride: Float? = null
) {
    val palette = LocalPalette.current
    LabBarChart(
        labels = labels,
        series = listOf(
            ChartSeries("理论", theoretical, palette.accent.copy(alpha = 0.32f)),
            ChartSeries("实际", observed, palette.teal)
        ),
        modifier = modifier,
        height = height,
        valueFormatter = valueFormatter,
        yMaxOverride = yMaxOverride
    )
}

private fun DrawScope.drawYAxis(
    measurer: TextMeasurer,
    palette: LabPalette,
    style: TextStyle,
    plotLeft: Float,
    plotRight: Float,
    plotTop: Float,
    plotBottom: Float,
    maxValue: Float,
    minValue: Float = 0f,
    showGrid: Boolean,
    formatter: (Float) -> String
) {
    val range = (maxValue - minValue).takeIf { it > 0f } ?: 1f
    val divisions = 4
    for (i in 0..divisions) {
        val fraction = i / divisions.toFloat()
        val y = plotBottom - (plotBottom - plotTop) * fraction
        if (showGrid) {
            drawLine(
                color = palette.border.copy(alpha = 0.55f),
                start = Offset(plotLeft, y),
                end = Offset(plotRight, y),
                strokeWidth = 1f
            )
        }
        val value = minValue + range * fraction
        val layout = measurer.measure(AnnotatedString(formatter(value)), style)
        drawText(
            layout,
            topLeft = Offset(
                plotLeft - layout.size.width - 6.dp.toPx(),
                (y - layout.size.height / 2f).coerceAtLeast(0f)
            )
        )
    }
}

private fun DrawScope.drawChartTooltip(
    measurer: TextMeasurer,
    palette: LabPalette,
    anchorX: Float,
    topLimit: Float,
    title: String,
    rows: List<Pair<Color, String>>,
    titleStyle: TextStyle,
    rowStyle: TextStyle
) {
    val titleLayout = measurer.measure(AnnotatedString(title), titleStyle)
    val rowLayouts = rows.map { (color, text) -> color to measurer.measure(AnnotatedString(text), rowStyle) }
    val padH = 10.dp.toPx()
    val padV = 8.dp.toPx()
    val dot = 6.dp.toPx()
    val dotGap = 6.dp.toPx()
    val rowSpacing = 3.dp.toPx()
    val rowHeight = rowLayouts.maxOfOrNull { it.second.size.height }?.toFloat() ?: 0f
    val contentWidth = maxOf(
        titleLayout.size.width.toFloat(),
        rowLayouts.maxOfOrNull { it.second.size.width + dot + dotGap }?.toFloat() ?: 0f
    )
    val width = contentWidth + padH * 2
    val height = padV * 2 + titleLayout.size.height + rowLayouts.size * (rowHeight + rowSpacing)
    val left = (anchorX - width / 2f)
        .coerceIn(2.dp.toPx(), (size.width - width - 2.dp.toPx()).coerceAtLeast(2.dp.toPx()))
    val top = (topLimit - height - 6.dp.toPx()).coerceAtLeast(2.dp.toPx())

    drawRoundRect(
        color = palette.surfaceCard,
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(9.dp.toPx())
    )
    drawRoundRect(
        color = palette.border,
        topLeft = Offset(left, top),
        size = Size(width, height),
        cornerRadius = CornerRadius(9.dp.toPx()),
        style = Stroke(width = 1.dp.toPx())
    )
    drawText(titleLayout, topLeft = Offset(left + padH, top + padV))
    var rowTop = top + padV + titleLayout.size.height + rowSpacing
    rowLayouts.forEach { (color, layout) ->
        drawCircle(
            color = color,
            radius = dot / 2f,
            center = Offset(left + padH + dot / 2f, rowTop + rowHeight / 2f)
        )
        drawText(layout, topLeft = Offset(left + padH + dot + dotGap, rowTop))
        rowTop += rowHeight + rowSpacing
    }
}

/** Rounds a maximum up to a visually pleasant axis bound. */
internal fun niceCeil(raw: Float): Float {
    if (raw <= 0f || !raw.isFinite()) return 1f
    val exponent = floor(log10(raw.toDouble())).toInt()
    val base = 10.0.pow(exponent)
    val fraction = raw / base
    val nice = when {
        fraction <= 1.0 -> 1.0
        fraction <= 2.0 -> 2.0
        fraction <= 2.5 -> 2.5
        fraction <= 5.0 -> 5.0
        else -> 10.0
    }
    val headroom = if (nice == 1.0 && exponent >= 1) 1.05 else 1.12
    return (nice * base * headroom).toFloat()
}

/** Small utility kept public for legend construction in screens. */
fun chartLegendEntries(labels: List<String>, colors: List<Color>): List<Pair<String, Color>> =
    labels.mapIndexed { index, label -> label to colors[index % colors.size] }

/** Absolute difference helper used by chart captions. */
internal fun floatDiff(a: Float, b: Float): Float = abs(a - b)
