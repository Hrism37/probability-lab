package com.probabilitylab.app.presentation.random

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.background
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.probabilitylab.app.ProbabilityLabApplication
import com.probabilitylab.app.core.components.DisclaimerNote
import com.probabilitylab.app.core.components.GhostButton
import com.probabilitylab.app.core.components.LabBarChart
import com.probabilitylab.app.core.components.LabCard
import com.probabilitylab.app.core.components.LabTextField
import com.probabilitylab.app.core.components.LabelPill
import com.probabilitylab.app.core.components.PrimaryButton
import com.probabilitylab.app.core.components.SectionHeader
import com.probabilitylab.app.core.components.StatTile
import com.probabilitylab.app.core.components.ToggleRow
import com.probabilitylab.app.core.design.LabType
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.Spacing
import com.probabilitylab.app.core.util.Format
import com.probabilitylab.app.core.window.LocalWindowInfo
import com.probabilitylab.app.core.window.WindowWidthClass
import com.probabilitylab.app.domain.experiments.RandomNumberConfig
import com.probabilitylab.app.domain.experiments.RandomNumberExperiment
import com.probabilitylab.app.domain.stats.Statistics
import com.probabilitylab.app.presentation.common.rememberViewModel
import com.probabilitylab.app.presentation.navigation.BackHeader

@Composable
fun RandomNumberScreen(app: ProbabilityLabApplication, onBack: () -> Unit) {
    val vm = rememberViewModel { RandomNumberViewModel(app.experimentRepository, app.settingsRepository) }
    val state by vm.state.collectAsStateWithLifecycle()
    val wide = LocalWindowInfo.current.widthClass != WindowWidthClass.COMPACT

    if (wide) {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(Spacing.xl)) {
            LazyColumn(
                Modifier.weight(0.9f),
                contentPadding = PaddingValues(vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                item { BackHeader("随机数实验", "区间 · 数量 · 统计", onBack) }
                item { ConfigCard(state, vm) }
            }
            LazyColumn(
                Modifier.weight(1.15f),
                contentPadding = PaddingValues(vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                item { SummaryCard(state) }
                item { ValuesCard(state, vm) }
                item { HistogramCard(state) }
                item {
                    DisclaimerNote(
                        text = "随机数由本地引擎生成，仅用于统计学习；不接受种子输入以外的外部数据。",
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
            item { BackHeader("随机数实验", "区间 · 数量 · 统计", onBack) }
            item { ConfigCard(state, vm) }
            item { SummaryCard(state) }
            item { ValuesCard(state, vm) }
            item { HistogramCard(state) }
            item {
                DisclaimerNote(
                    text = "随机数由本地引擎生成，仅用于统计学习；不接受种子输入以外的外部数据。",
                    compact = true
                )
            }
        }
    }
}

@Composable
private fun ConfigCard(state: RandomUiState, vm: RandomNumberViewModel) {
    val palette = LocalPalette.current
    LabCard(Modifier.fillMaxWidth()) {
        Text("实验参数", style = LabType.Subtitle, color = palette.textPrimary)
        Spacer(Modifier.height(Spacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            LabTextField(
                value = state.minText,
                onValueChange = vm::setMin,
                label = "最小值",
                modifier = Modifier.weight(1f),
                isError = state.validationError != null && state.minText.trim().toLongOrNull() == null
            )
            LabTextField(
                value = state.maxText,
                onValueChange = vm::setMax,
                label = "最大值",
                modifier = Modifier.weight(1f),
                isError = state.validationError != null && state.maxText.trim().toLongOrNull() == null
            )
        }
        Spacer(Modifier.height(Spacing.sm))
        LabTextField(
            value = state.countText,
            onValueChange = vm::setCount,
            label = "生成数量（1–${RandomNumberConfig.MAX_COUNT}）",
            modifier = Modifier.fillMaxWidth(),
            isError = state.validationError != null && state.countText.trim().toIntOrNull() == null,
            supportingText = state.validationError
        )
        Spacer(Modifier.height(Spacing.xs))
        ToggleRow(
            title = "允许重复",
            checked = state.allowRepeat,
            onCheckedChange = vm::setAllowRepeat,
            subtitle = "关闭后使用部分洗牌或拒绝采样，保证结果不重复"
        )
        Spacer(Modifier.height(Spacing.sm))
        PrimaryButton(
            text = if (state.generating) "生成中…" else "生成随机数",
            onClick = vm::generate,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.validationError == null && !state.generating
        )
        Spacer(Modifier.height(Spacing.xxs))
        Text(
            "范围限制 ±10 亿，单次最多 ${Format.int(RandomNumberConfig.MAX_COUNT)} 个；所有计算在后台线程完成。",
            style = LabType.Caption,
            color = palette.textTertiary
        )
    }
}

@Composable
private fun SummaryCard(state: RandomUiState) {
    val palette = LocalPalette.current
    if (state.values.isEmpty()) {
        LabCard(Modifier.fillMaxWidth()) {
            Text("统计摘要", style = LabType.Subtitle, color = palette.textPrimary)
            Spacer(Modifier.height(Spacing.xs))
            Text("生成后显示平均值、中位数、极值与标准差。", style = LabType.Body, color = palette.textSecondary)
        }
        return
    }
    val summary = Statistics.summarize(state.values.map { it.toDouble() })
    LabCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("统计摘要", style = LabType.Subtitle, color = palette.textPrimary)
            Spacer(Modifier.weight(1f))
            LabelPill(text = "${Format.int(summary.count)} 个样本", color = palette.teal)
        }
        Spacer(Modifier.height(Spacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            StatTile("平均值", Format.decimal(summary.mean, 2), Modifier.weight(1f))
            StatTile("中位数", Format.decimal(summary.median, 2), Modifier.weight(1f), accent = palette.teal)
        }
        Spacer(Modifier.height(Spacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            StatTile("最小值", Format.long(summary.min.toLong()), Modifier.weight(1f))
            StatTile("最大值", Format.long(summary.max.toLong()), Modifier.weight(1f), accent = palette.teal)
        }
        Spacer(Modifier.height(Spacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            StatTile("标准差", Format.decimal(summary.stdDev, 3), Modifier.weight(1f))
            StatTile("极差", Format.long(summary.range.toLong()), Modifier.weight(1f), accent = palette.teal)
        }
    }
}

@Composable
private fun ValuesCard(state: RandomUiState, vm: RandomNumberViewModel) {
    val palette = LocalPalette.current
    if (state.values.isEmpty()) return
    val shown = state.values.take(100)
    LabCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("随机数列表", style = LabType.Subtitle, color = palette.textPrimary)
            Spacer(Modifier.weight(1f))
            if (state.values.size > shown.size) {
                LabelPill(text = "显示前 ${shown.size} 个", color = palette.textSecondary)
            }
        }
        Spacer(Modifier.height(Spacing.sm))
        shown.chunked(5).forEach { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                row.forEach { value ->
                    Text(
                        text = value.toString(),
                        style = LabType.NumberSmall,
                        color = palette.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .weight(1f)
                            .background(palette.surfaceCardHover.copy(alpha = 0.6f), RoundedCornerShape(6.dp))
                            .padding(vertical = 6.dp)
                    )
                }
                repeat(5 - row.size) { Spacer(Modifier.weight(1f)) }
            }
            Spacer(Modifier.height(Spacing.xs))
        }
        Spacer(Modifier.height(Spacing.xxs))
        GhostButton("清空结果", vm::clear, Modifier.fillMaxWidth())
    }
}

@Composable
private fun HistogramCard(state: RandomUiState) {
    val palette = LocalPalette.current
    if (state.values.size < 2) return
    val buckets = if (state.values.size < 20) 5 else 12
    val bins = RandomNumberExperiment.histogram(state.values, buckets)
    SectionHeader(title = "分布直方图", subtitle = "按取值区间分桶统计出现次数")
    Spacer(Modifier.height(Spacing.xs))
    LabCard(Modifier.fillMaxWidth()) {
        val labels = bins.map { bin ->
            if (bin.start == bin.end) bin.start.toLong().toString()
            else "${bin.start.toLong()}–${bin.end.toLong()}"
        }
        LabBarChart(
            labels = labels,
            series = listOf(
                com.probabilitylab.app.core.components.ChartSeries(
                    name = "出现次数",
                    values = bins.map { it.count.toFloat() },
                    color = palette.accent
                )
            ),
            modifier = Modifier.fillMaxWidth(),
            height = 220.dp,
            showValues = bins.size <= 8
        )
        Spacer(Modifier.height(Spacing.sm))
        Text(
            "样本量 ${Format.int(state.values.size)}，区间 ${state.values.minOrNull()}–${state.values.maxOrNull()}。" +
                if (state.allowRepeat) "允许重复时各数值独立同分布。" else "不重复模式下样本是区间的一个随机子集，直方图更平坦。",
            style = LabType.Caption,
            color = palette.textSecondary
        )
    }
}
