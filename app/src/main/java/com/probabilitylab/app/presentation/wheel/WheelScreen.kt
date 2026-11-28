package com.probabilitylab.app.presentation.wheel

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.probabilitylab.app.ProbabilityLabApplication
import com.probabilitylab.app.core.components.ChartLegend
import com.probabilitylab.app.core.components.DisclaimerNote
import com.probabilitylab.app.core.components.GhostButton
import com.probabilitylab.app.core.components.LabCard
import com.probabilitylab.app.core.components.LabSlider
import com.probabilitylab.app.core.components.LabTextField
import com.probabilitylab.app.core.components.LabTheoryObservedChart
import com.probabilitylab.app.core.components.LabelPill
import com.probabilitylab.app.core.components.PrimaryButton
import com.probabilitylab.app.core.components.StepperField
import com.probabilitylab.app.core.components.ToggleRow
import com.probabilitylab.app.core.design.LabType
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.LocalReducedMotion
import com.probabilitylab.app.core.design.Spacing
import com.probabilitylab.app.core.util.Format
import com.probabilitylab.app.core.window.LocalWindowInfo
import com.probabilitylab.app.core.window.WindowWidthClass
import com.probabilitylab.app.data.preferences.LabPreferences
import com.probabilitylab.app.domain.experiments.WheelSegment
import com.probabilitylab.app.presentation.common.rememberViewModel
import com.probabilitylab.app.presentation.navigation.BackHeader
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.sin

/** Muted, desk-tool colours; deliberately not casino felt. */
private val WheelColors = listOf(
    Color(0xFF8BA8FF),
    Color(0xFF72D6C0),
    Color(0xFFA9C48F),
    Color(0xFFE5C07B),
    Color(0xFFD79A76),
    Color(0xFFC79BD8),
    Color(0xFF8FC7E8),
    Color(0xFF9FD3B8),
    Color(0xFFB9B4E8),
    Color(0xFFE0A9A0),
    Color(0xFF9DB2C7),
    Color(0xFFCDBB9A)
)

private fun segmentColor(index: Int): Color = WheelColors[index % WheelColors.size]

@Composable
fun WheelScreen(app: ProbabilityLabApplication, onBack: () -> Unit) {
    val vm = rememberViewModel { WheelViewModel(app.experimentRepository, app.settingsRepository) }
    val state by vm.state.collectAsStateWithLifecycle()
    val prefs by app.settingsRepository.preferences.collectAsStateWithLifecycle(initialValue = LabPreferences.DEFAULT)
    val palette = LocalPalette.current
    val reducedMotion = LocalReducedMotion.current
    val info = LocalWindowInfo.current
    val wide = info.widthClass != WindowWidthClass.COMPACT
    val duration = if (prefs.fastMode) 1_200 else 2_800
    val rotation = remember { Animatable(0f) }

    // The engine result is already fixed when spinNonce changes; the animation only reveals it.
    LaunchedEffect(state.spinNonce) {
        val index = state.pendingIndex ?: return@LaunchedEffect
        val probabilities = state.probabilities
        if (index !in probabilities.indices) return@LaunchedEffect
        val mid = probabilities.take(index).sum() * 360.0 + probabilities[index] * 180.0
        val normalised = ((-mid % 360.0) + 360.0) % 360.0
        val base = floor(rotation.value / 360f) * 360f
        val target = base + 5 * 360f + normalised.toFloat()
        if (!prefs.animationsEnabled || reducedMotion) {
            rotation.snapTo(target)
        } else {
            rotation.animateTo(
                targetValue = target,
                animationSpec = tween(durationMillis = duration, easing = CubicBezierEasing(0.3f, 0.05f, 0.18f, 1f))
            )
        }
    }

    val content: @Composable () -> Unit = {
        if (wide) {
            Row(
                modifier = Modifier.fillMaxSize(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.xl)
            ) {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(vertical = Spacing.lg),
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    item { BackHeader("随机转盘", "可配置权重 · 单次实验", onBack) }
                    item { ParametersCard(state, vm) }
                    item { StatsSection(state) }
                }
                LazyColumn(
                    modifier = Modifier.weight(1.1f),
                    contentPadding = PaddingValues(vertical = Spacing.lg),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Spacing.md)
                ) {
                    item { WheelStageCard(state, rotation.value) }
                    item { SpinControls(state, vm, duration) }
                    item { ResultCard(state) }
                    item {
                        DisclaimerNote(
                            text = "本应用仅用于概率实验与数学学习，不涉及真实资金，不提供任何形式的充值、提现或交易。",
                            compact = true
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = Spacing.screenHorizontal, vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                item { BackHeader("随机转盘", "可配置权重 · 单次实验", onBack) }
                item { WheelStageCard(state, rotation.value) }
                item { SpinControls(state, vm, duration) }
                item { ResultCard(state) }
                item { ParametersCard(state, vm) }
                item { StatsSection(state) }
                item {
                        DisclaimerNote(
                            text = "本应用仅用于概率实验与数学学习，不涉及真实资金，不提供任何形式的充值、提现或交易。",
                            compact = true
                        )
                    }
            }
        }
    }

    content()
}

@Composable
private fun WheelStageCard(state: WheelUiState, rotation: Float) {
    val palette = LocalPalette.current
    val measurer = rememberTextMeasurer()
    LabCard(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(Spacing.md)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = Spacing.sm),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .widthIn(max = 380.dp)
                    .fillMaxWidth()
                    .aspectRatio(1f),
                contentAlignment = Alignment.Center
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val radius = size.minDimension / 2f - 22.dp.toPx()
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val probabilities = state.probabilities
                    if (probabilities.isEmpty()) return@Canvas

                    drawCircle(
                        color = palette.surfaceCardHover,
                        radius = radius + 14.dp.toPx(),
                        center = center
                    )
                    drawCircle(
                        color = palette.border,
                        radius = radius + 8.dp.toPx(),
                        center = center,
                        style = Stroke(width = 1.dp.toPx())
                    )

                    var start = rotation - 90f
                    probabilities.forEachIndexed { index, probability ->
                        val sweep = (probability * 360.0).toFloat()
                        val color = segmentColor(index)
                        drawArc(
                            color = color,
                            startAngle = start,
                            sweepAngle = (sweep - 0.7f).coerceAtLeast(0.3f),
                            useCenter = true,
                            topLeft = Offset(center.x - radius, center.y - radius),
                            size = Size(radius * 2f, radius * 2f)
                        )
                        val midRad = Math.toRadians((start + sweep / 2f).toDouble())
                        val label = state.segments.getOrNull(index)?.label.orEmpty()
                        if (label.isNotEmpty()) {
                            val layout = measurer.measure(
                                AnnotatedString(label),
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF0B0F17)
                                )
                            )
                            drawText(
                                layout,
                                topLeft = Offset(
                                    center.x + cos(midRad).toFloat() * radius * 0.62f - layout.size.width / 2f,
                                    center.y + sin(midRad).toFloat() * radius * 0.62f - layout.size.height / 2f
                                )
                            )
                        }
                        start += sweep
                    }

                    drawCircle(palette.surface, radius = radius * 0.30f, center = center)
                    drawCircle(
                        palette.border,
                        radius = radius * 0.30f,
                        center = center,
                        style = Stroke(width = 1.dp.toPx())
                    )
                    drawCircle(
                        palette.accent.copy(alpha = 0.16f),
                        radius = radius * 0.22f,
                        center = center
                    )
                    drawCircle(palette.accent, radius = radius * 0.045f, center = center)

                    val pointer = Path().apply {
                        moveTo(center.x, center.y - radius + 8.dp.toPx())
                        lineTo(center.x - 8.dp.toPx(), center.y - radius - 12.dp.toPx())
                        lineTo(center.x + 8.dp.toPx(), center.y - radius - 12.dp.toPx())
                        close()
                    }
                    drawPath(pointer, palette.accent)
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center
        ) {
            LabelPill(
                text = if (state.totalSpins == 0) "尚未开始" else "已实验 ${state.totalSpins} 次",
                color = palette.textSecondary,
                background = palette.surface
            )
        }
    }
}

@Composable
private fun SpinControls(state: WheelUiState, vm: WheelViewModel, durationMs: Int) {
    val palette = LocalPalette.current
    Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
        PrimaryButton(
            text = if (state.spinning) "转动中…" else "开始实验",
            onClick = { vm.spin(durationMs) },
            enabled = !state.spinning && state.validationError == null,
            modifier = Modifier.fillMaxWidth()
        )
        val error = state.validationError
        if (error != null) {
            Spacer(Modifier.height(Spacing.xs))
            Text(
                text = error,
                style = LabType.Caption,
                color = palette.danger
            )
        }
        Spacer(Modifier.height(Spacing.xs))
        Text(
            text = "结果由本地随机引擎预先确定，动画仅负责呈现。",
            style = LabType.Caption,
            color = palette.textTertiary
        )
    }
}

@Composable
private fun ResultCard(state: WheelUiState) {
    val palette = LocalPalette.current
    val result = state.lastResult
    if (result == null) return
    LabCard(Modifier.fillMaxWidth(), highlighted = true) {
        Text("本次结果", style = LabType.Caption, color = palette.textSecondary)
        Spacer(Modifier.height(Spacing.xs))
        Text(
            text = "指针停在「${result.label}」",
            style = LabType.Title,
            color = palette.textPrimary
        )
        Spacer(Modifier.height(Spacing.xs))
        Text(
            text = "该分区理论概率 ${Format.percent(result.probability)} · 当前实际频率 ${Format.percent(state.observed(result.index))}",
            style = LabType.Caption,
            color = palette.textSecondary
        )
    }
}

@Composable
private fun ParametersCard(state: WheelUiState, vm: WheelViewModel) {
    val palette = LocalPalette.current
    LabCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("实验参数", style = LabType.Subtitle, color = palette.textPrimary)
            Spacer(Modifier.weight(1f))
            LabelPill(
                text = if (state.equalMode) "等概率" else "加权",
                color = if (state.equalMode) palette.teal else palette.accent
            )
        }
        Spacer(Modifier.height(Spacing.sm))
        ToggleRow(
            title = "等概率模式",
            checked = state.equalMode,
            onCheckedChange = vm::setEqualMode,
            subtitle = "开启后忽略权重，每个分区概率相同"
        )
        Spacer(Modifier.height(Spacing.sm))
        Row(verticalAlignment = Alignment.CenterVertically) {
            StepperField(
                value = state.segments.size,
                onValueChange = vm::setSegmentCount,
                range = 2..12,
                label = "分区数量",
                modifier = Modifier.width(150.dp)
            )
            Spacer(Modifier.width(Spacing.md))
            Text(
                text = "修改分区会重置当前统计",
                style = LabType.Caption,
                color = palette.textTertiary,
                modifier = Modifier.weight(1f)
            )
        }
        Spacer(Modifier.height(Spacing.sm))
        state.segments.forEachIndexed { index, segment ->
            SegmentEditor(
                index = index,
                segment = segment,
                equalMode = state.equalMode,
                probability = state.probabilities.getOrElse(index) { 0.0 },
                onLabelChange = { vm.updateSegmentLabel(index, it) },
                onWeightChange = { vm.updateSegmentWeight(index, it) }
            )
        }
        Spacer(Modifier.height(Spacing.xs))
        Text(
            text = "权重仅表示实验参数，总和不要求为 100%；引擎会自动归一化。",
            style = LabType.Caption,
            color = palette.textTertiary
        )
        if (state.totalSpins > 0 || state.lastResult != null) {
            Spacer(Modifier.height(Spacing.sm))
            GhostButton(
                text = "重置统计",
                onClick = vm::resetStatistics,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SegmentEditor(
    index: Int,
    segment: WheelSegment,
    equalMode: Boolean,
    probability: Double,
    onLabelChange: (String) -> Unit,
    onWeightChange: (Float) -> Unit
) {
    val palette = LocalPalette.current
    Column(Modifier.fillMaxWidth().padding(vertical = Spacing.xs)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.size(8.dp).backgroundCircle(segmentColor(index)))
            Spacer(Modifier.width(Spacing.sm))
            LabTextField(
                value = segment.label,
                onValueChange = onLabelChange,
                label = "分区 ${index + 1}",
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(Spacing.sm))
            Text(
                text = Format.percent(probability),
                style = LabType.NumberSmall,
                color = palette.textSecondary
            )
        }
        if (!equalMode) {
            LabSlider(
                value = segment.weight.toFloat(),
                onValueChange = onWeightChange,
                valueRange = 0.1f..10f,
                label = "权重",
                valueText = Format.decimal(segment.weight, 1),
                modifier = Modifier.padding(top = Spacing.xs)
            )
        }
    }
}

private fun Modifier.backgroundCircle(color: Color): Modifier =
    this.background(color, CircleShape)

@Composable
private fun StatsSection(state: WheelUiState) {
    val palette = LocalPalette.current
    if (state.totalSpins == 0) {
        LabCard(Modifier.fillMaxWidth()) {
            Text("理论 vs 实际", style = LabType.Subtitle, color = palette.textPrimary)
            Spacer(Modifier.height(Spacing.sm))
            Text(
                "完成第一次实验后，这里会比较每个分区的理论概率与实际出现频率。重复次数越多，频率通常越接近概率。",
                style = LabType.Body,
                color = palette.textSecondary
            )
        }
        return
    }
    LabCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("理论 vs 实际", style = LabType.Subtitle, color = palette.textPrimary)
            Spacer(Modifier.weight(1f))
            LabelPill(text = "共 ${state.totalSpins} 次", color = palette.accent)
        }
        Spacer(Modifier.height(Spacing.sm))
        val labels = state.segments.map { it.label }
        val theoretical = state.probabilities.map { it.toFloat() }
        val observed = state.segments.indices.map { state.observed(it).toFloat() }
        LabTheoryObservedChart(
            labels = labels,
            theoretical = theoretical,
            observed = observed,
            modifier = Modifier.fillMaxWidth(),
            height = 230.dp
        )
        Spacer(Modifier.height(Spacing.sm))
        ChartLegend(
            listOf(
                "理论概率" to palette.accent.copy(alpha = 0.32f),
                "实际频率" to palette.teal
            )
        )
        Spacer(Modifier.height(Spacing.sm))
        state.segments.forEachIndexed { index, segment ->
            val theoreticalValue = state.probabilities.getOrElse(index) { 0.0 }
            val observedValue = state.observed(index)
            val diff = (observedValue - theoreticalValue) * 100.0
            Row(
                Modifier.fillMaxWidth().padding(vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(Modifier.size(7.dp).backgroundCircle(segmentColor(index)))
                Spacer(Modifier.width(Spacing.sm))
                Text(
                    text = segment.label,
                    style = LabType.Caption,
                    color = palette.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${state.counts.getOrElse(index) { 0 }} 次",
                    style = LabType.NumberSmall,
                    color = palette.textSecondary,
                    modifier = Modifier.width(56.dp)
                )
                Text(
                    text = Format.percent(observedValue, 1),
                    style = LabType.NumberSmall,
                    color = palette.teal,
                    modifier = Modifier.width(56.dp)
                )
                Text(
                    text = Format.signedPoints(diff, 1),
                    style = LabType.NumberSmall,
                    color = if (kotlin.math.abs(diff) < 1.0) palette.textTertiary else palette.warning
                )
            }
        }
        Spacer(Modifier.height(Spacing.sm))
        Text(
            text = "差异使用百分点表示。小样本波动较大属于正常随机误差。",
            style = LabType.Caption,
            color = palette.textTertiary
        )
    }
}
