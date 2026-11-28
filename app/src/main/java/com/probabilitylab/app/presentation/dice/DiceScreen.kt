package com.probabilitylab.app.presentation.dice

import androidx.compose.animation.core.Animatable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.probabilitylab.app.ProbabilityLabApplication
import com.probabilitylab.app.core.components.DisclaimerNote
import com.probabilitylab.app.core.components.GhostButton
import com.probabilitylab.app.core.components.InfoNote
import com.probabilitylab.app.core.components.LabCard
import com.probabilitylab.app.core.components.LabTextField
import com.probabilitylab.app.core.components.LabTheoryObservedChart
import com.probabilitylab.app.core.components.LabelPill
import com.probabilitylab.app.core.components.PrimaryButton
import com.probabilitylab.app.core.components.SecondaryButton
import com.probabilitylab.app.core.components.SegmentedControl
import com.probabilitylab.app.core.components.ToggleRow
import com.probabilitylab.app.core.design.LabType
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.LocalReducedMotion
import com.probabilitylab.app.core.design.Spacing
import com.probabilitylab.app.core.util.Format
import com.probabilitylab.app.core.window.LocalWindowInfo
import com.probabilitylab.app.core.window.WindowWidthClass
import com.probabilitylab.app.data.preferences.LabPreferences
import com.probabilitylab.app.domain.experiments.DiceExperiment
import com.probabilitylab.app.presentation.common.rememberViewModel
import com.probabilitylab.app.presentation.navigation.BackHeader
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun DiceScreen(app: ProbabilityLabApplication, onBack: () -> Unit) {
    val vm = rememberViewModel { DiceViewModel(app.experimentRepository, app.settingsRepository) }
    val state by vm.state.collectAsStateWithLifecycle()
    val prefs by app.settingsRepository.preferences.collectAsStateWithLifecycle(initialValue = LabPreferences.DEFAULT)
    val palette = LocalPalette.current
    val reducedMotion = LocalReducedMotion.current
    val wide = LocalWindowInfo.current.widthClass != WindowWidthClass.COMPACT
    val bounce = remember { Animatable(0f) }

    LaunchedEffect(state.rollNonce) {
        if (!prefs.animationsEnabled || reducedMotion) return@LaunchedEffect
        bounce.snapTo(0f)
        bounce.animateTo(1f, tween(430))
    }

    if (wide) {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(Spacing.xl)) {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                item { BackHeader("骰子实验", "单骰 · 双骰 · 批量模拟", onBack) }
                item { ModeCard(state, vm) }
                item { BatchCard(state, vm) }
            }
            LazyColumn(
                Modifier.weight(1.15f),
                contentPadding = PaddingValues(vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                item { DiceStage(state, bounce.value) }
                item { SingleRollButton(state, vm) }
                item { DistributionSection(state) }
                item {
                    DisclaimerNote(
                        text = "骰子结果来自本地随机引擎，仅用于概率学习，不具有现实价值。",
                        compact = true
                    )
                }
            }
        }
    } else {
        LazyColumn(
            Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = Spacing.screenHorizontal, vertical = Spacing.lg),
            verticalArrangement = Arrangement.spacedBy(Spacing.md)
        ) {
            item { BackHeader("骰子实验", "单骰 · 双骰 · 批量模拟", onBack) }
            item { DiceStage(state, bounce.value) }
            item { SingleRollButton(state, vm) }
            item { ModeCard(state, vm) }
            item { BatchCard(state, vm) }
            item { DistributionSection(state) }
            item {
                DisclaimerNote(
                    text = "骰子结果来自本地随机引擎，仅用于概率学习，不具有现实价值。",
                    compact = true
                )
            }
        }
    }
}

@Composable
private fun DiceStage(state: DiceUiState, progress: Float) {
    val palette = LocalPalette.current
    LabCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(Spacing.lg)) {
        val lift = -sin(progress * PI).toFloat() * 18.dp.value
        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            DieFace(
                value = state.lastRoll?.values?.getOrNull(0) ?: 1,
                modifier = Modifier
                    .width(96.dp)
                    .aspectRatio(1f)
                    .graphicsLayer {
                        translationY = lift.dp.toPx()
                        rotationZ = sin(progress * PI * 2).toFloat() * 7f
                    }
            )
            if (state.diceCount == 2) {
                Spacer(Modifier.width(Spacing.lg))
                DieFace(
                    value = state.lastRoll?.values?.getOrNull(1) ?: 1,
                    modifier = Modifier
                        .width(96.dp)
                        .aspectRatio(1f)
                        .graphicsLayer {
                            translationY = lift.dp.toPx()
                            rotationZ = -sin(progress * PI * 2).toFloat() * 7f
                        }
                )
            }
        }
        Spacer(Modifier.height(Spacing.md))
        Text(
            text = state.lastRoll?.let { roll ->
                if (roll.isDouble) "${roll.values.joinToString(" + ")} = ${roll.sum}" else "点数 ${roll.values.first()}"
            } ?: "点击下方按钮掷骰",
            style = LabType.Title,
            color = palette.textPrimary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(Spacing.xxs))
        Text(
            text = if (state.totalRolls == 0) "尚无实验数据" else "已掷 ${Format.int(state.totalRolls)} 次 · ${Format.int(state.totalDice)} 个骰子",
            style = LabType.Caption,
            color = palette.textSecondary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun DieFace(value: Int, modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Canvas(modifier) {
        val corner = CornerRadius(18.dp.toPx())
        drawRoundRect(
            color = palette.surfaceCardHover,
            cornerRadius = corner,
            size = size
        )
        drawRoundRect(
            color = palette.border,
            cornerRadius = corner,
            size = size,
            style = Stroke(width = 1.dp.toPx())
        )
        val positions = pipPositions(value)
        positions.forEach { (x, y) ->
            drawCircle(
                color = if (value == 1) palette.accent else palette.textPrimary,
                radius = size.minDimension * 0.072f,
                center = Offset(size.width * x, size.height * y)
            )
        }
    }
}

private fun pipPositions(value: Int): List<Pair<Float, Float>> {
    val low = 0.27f
    val mid = 0.5f
    val high = 0.73f
    return when (value) {
        1 -> listOf(mid to mid)
        2 -> listOf(low to low, high to high)
        3 -> listOf(low to low, mid to mid, high to high)
        4 -> listOf(low to low, high to low, low to high, high to high)
        5 -> listOf(low to low, high to low, mid to mid, low to high, high to high)
        else -> listOf(
            low to low, low to mid, low to high,
            high to low, high to mid, high to high
        )
    }
}

@Composable
private fun SingleRollButton(state: DiceUiState, vm: DiceViewModel) {
    PrimaryButton(
        text = when {
            state.batchRunning -> "批量计算中…"
            state.rolling -> "掷骰中…"
            else -> "掷一次"
        },
        onClick = vm::roll,
        modifier = Modifier.fillMaxWidth(),
        enabled = !state.rolling && !state.batchRunning
    )
}

@Composable
private fun ModeCard(state: DiceUiState, vm: DiceViewModel) {
    val palette = LocalPalette.current
    LabCard(Modifier.fillMaxWidth()) {
        Text("实验模式", style = LabType.Subtitle, color = palette.textPrimary)
        Spacer(Modifier.height(Spacing.sm))
        SegmentedControl(
            options = listOf("单骰", "双骰"),
            selectedIndex = if (state.mode == DiceMode.SINGLE) 0 else 1,
            onSelect = { vm.setMode(if (it == 0) DiceMode.SINGLE else DiceMode.DOUBLE) },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(Spacing.sm))
        Text(
            text = if (state.mode == DiceMode.SINGLE) {
                "单个六面骰，每个点数理论概率 1/6 ≈ 16.67%。"
            } else {
                "两个独立骰子，点数和 2–12 的理论分布呈三角形；7 的概率最高。"
            },
            style = LabType.Caption,
            color = palette.textSecondary
        )
        if (state.totalRolls > 0 || state.lastRoll != null) {
            Spacer(Modifier.height(Spacing.sm))
            GhostButton("重置本次统计", vm::reset, Modifier.fillMaxWidth())
        }
    }
}

@Composable
private fun BatchCard(state: DiceUiState, vm: DiceViewModel) {
    val palette = LocalPalette.current
    val error = DiceViewModel.validateBatch(state.batchInput.trim().toIntOrNull())
    LabCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("批量实验", style = LabType.Subtitle, color = palette.textPrimary)
            Spacer(Modifier.weight(1f))
            if (state.lastBatchSize != null) {
                LabelPill(text = "上次 ${Format.int(state.lastBatchSize)} 次", color = palette.teal)
            }
        }
        Spacer(Modifier.height(Spacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            listOf(10, 100, 500, 1000).forEach { size ->
                SecondaryButton(
                    text = Format.int(size),
                    onClick = { vm.setBatchInput(size.toString()); vm.runBatch() },
                    modifier = Modifier.weight(1f),
                    enabled = !state.batchRunning && !state.rolling
                )
            }
        }
        Spacer(Modifier.height(Spacing.sm))
        Row(verticalAlignment = Alignment.Bottom) {
            LabTextField(
                value = state.batchInput,
                onValueChange = vm::setBatchInput,
                label = "自定义次数（1–${DiceViewModel.MAX_BATCH}）",
                modifier = Modifier.weight(1f),
                isError = state.batchInput.isNotEmpty() && error != null,
                supportingText = if (state.batchInput.isNotEmpty()) error else null
            )
            Spacer(Modifier.width(Spacing.sm))
            PrimaryButton(
                text = if (state.batchRunning) "计算中" else "运行",
                onClick = vm::runBatch,
                enabled = error == null && !state.batchRunning && !state.rolling
            )
        }
        Spacer(Modifier.height(Spacing.xs))
        Text(
            text = "批量实验在后台线程完成计算，不会逐次播放动画；结果直接进入统计。",
            style = LabType.Caption,
            color = palette.textTertiary
        )
    }
}

@Composable
private fun DistributionSection(state: DiceUiState) {
    val palette = LocalPalette.current
    if (state.totalDice == 0) {
        LabCard(Modifier.fillMaxWidth()) {
            Text("分布统计", style = LabType.Subtitle, color = palette.textPrimary)
            Spacer(Modifier.height(Spacing.sm))
            Text(
                "掷骰或运行批量实验后，这里会显示每个点数、点数和与组合的实际频率。",
                style = LabType.Body,
                color = palette.textSecondary
            )
        }
        return
    }
    LabCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("单点分布", style = LabType.Subtitle, color = palette.textPrimary)
            Spacer(Modifier.weight(1f))
            LabelPill(text = "${Format.int(state.totalDice)} 个骰子", color = palette.accent)
        }
        Spacer(Modifier.height(Spacing.sm))
        LabTheoryObservedChart(
            labels = (1..6).map { it.toString() },
            theoretical = DiceExperiment.singleDieProbabilities().map { it.toFloat() },
            observed = state.faceObserved.map { it.toFloat() },
            modifier = Modifier.fillMaxWidth(),
            height = 200.dp
        )
        Spacer(Modifier.height(Spacing.sm))
        (1..6).forEach { face ->
            val count = state.faceCounts[face] ?: 0
            val observed = state.faceObserved[face - 1]
            val diff = (observed - 1.0 / 6.0) * 100.0
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("$face 点", style = LabType.Caption, color = palette.textPrimary, modifier = Modifier.weight(1f))
                Text("${Format.int(count)} 次", style = LabType.NumberSmall, color = palette.textSecondary, modifier = Modifier.width(72.dp))
                Text(Format.percent(observed, 1), style = LabType.NumberSmall, color = palette.teal, modifier = Modifier.width(58.dp))
                Text(
                    Format.signedPoints(diff, 1),
                    style = LabType.NumberSmall,
                    color = if (kotlin.math.abs(diff) < 1.0) palette.textTertiary else palette.warning
                )
            }
        }
    }

    if (state.mode == DiceMode.DOUBLE && state.totalRolls > 0) {
        LabCard(Modifier.fillMaxWidth()) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("点数和分布", style = LabType.Subtitle, color = palette.textPrimary)
                Spacer(Modifier.weight(1f))
                LabelPill(text = "${Format.int(state.totalRolls)} 次", color = palette.teal)
            }
            Spacer(Modifier.height(Spacing.sm))
            val theory = DiceExperiment.sumProbabilities(2)
            LabTheoryObservedChart(
                labels = (2..12).map { it.toString() },
                theoretical = (2..12).map { (theory[it] ?: 0.0).toFloat() },
                observed = state.sumObserved.map { it.toFloat() },
                modifier = Modifier.fillMaxWidth(),
                height = 210.dp
            )
            Spacer(Modifier.height(Spacing.sm))
            (2..12).forEach { sum ->
                val count = state.sumCounts[sum] ?: 0
                val probability = theory[sum] ?: 0.0
                val observed = if (state.totalRolls == 0) 0.0 else count.toDouble() / state.totalRolls
                Text(
                    "和 $sum：${Format.percent(probability, 1)} 理论 · ${Format.percent(observed, 1)} 实际 · ${Format.int(count)} 次",
                    style = LabType.Caption,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(vertical = 1.dp)
                )
            }
        }
        ComboTable(state)
    }
}

@Composable
private fun ComboTable(state: DiceUiState) {
    val palette = LocalPalette.current
    val maxCount = (state.comboCounts.values.maxOrNull() ?: 0).coerceAtLeast(1)
    LabCard(Modifier.fillMaxWidth()) {
        Text("组合频率（先左后右）", style = LabType.Subtitle, color = palette.textPrimary)
        Spacer(Modifier.height(Spacing.sm))
        Row(Modifier.fillMaxWidth()) {
            Spacer(Modifier.width(26.dp))
            (1..6).forEach { right ->
                Text(
                    text = right.toString(),
                    style = LabType.Caption,
                    color = palette.textTertiary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
        (1..6).forEach { left ->
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = left.toString(),
                    style = LabType.Caption,
                    color = palette.textTertiary,
                    modifier = Modifier.width(26.dp)
                )
                (1..6).forEach { right ->
                    val count = state.comboCounts[left * 10 + right] ?: 0
                    val alpha = (count.toFloat() / maxCount).coerceIn(0f, 1f)
                    Box(
                        Modifier
                            .weight(1f)
                            .padding(1.dp)
                            .aspectRatio(1.4f)
                            .background(palette.accent.copy(alpha = 0.06f + alpha * 0.5f), androidx.compose.foundation.shape.RoundedCornerShape(4.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (count == 0) "·" else count.toString(),
                            style = LabType.NumberSmall.copy(color = if (alpha > 0.55f) Color(0xFF0B0F17) else palette.textSecondary)
                        )
                    }
                }
            }
        }
        Spacer(Modifier.height(Spacing.xs))
        Text(
            "格子颜色越深表示该组合出现得越多；36 种组合理论概率均等。",
            style = LabType.Caption,
            color = palette.textTertiary
        )
    }
}
