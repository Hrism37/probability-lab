package com.probabilitylab.app.presentation.analytics

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.probabilitylab.app.ProbabilityLabApplication
import com.probabilitylab.app.core.components.ChartSeries
import com.probabilitylab.app.core.components.ChoiceChip
import com.probabilitylab.app.core.components.DisclaimerNote
import com.probabilitylab.app.core.components.DonutSlice
import com.probabilitylab.app.core.components.InfoNote
import com.probabilitylab.app.core.components.LabBarChart
import com.probabilitylab.app.core.components.LabCard
import com.probabilitylab.app.core.components.LabDonutChart
import com.probabilitylab.app.core.components.LabLineChart
import com.probabilitylab.app.core.components.LabTheoryObservedChart
import com.probabilitylab.app.core.components.rememberChartColors
import com.probabilitylab.app.core.components.LabelPill
import com.probabilitylab.app.core.components.PrimaryButton
import com.probabilitylab.app.core.components.SecondaryButton
import com.probabilitylab.app.core.components.SectionHeader
import com.probabilitylab.app.core.components.SegmentedControl
import com.probabilitylab.app.core.components.StatTile
import com.probabilitylab.app.core.design.LabType
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.Spacing
import com.probabilitylab.app.core.util.Format
import com.probabilitylab.app.core.window.LocalWindowInfo
import com.probabilitylab.app.core.window.WindowWidthClass
import com.probabilitylab.app.data.local.ExperimentRecordEntity
import com.probabilitylab.app.data.local.TypeAggregate
import com.probabilitylab.app.domain.knowledge.KnowledgeBase
import com.probabilitylab.app.domain.model.ExperimentType
import com.probabilitylab.app.presentation.common.rememberViewModel
import com.probabilitylab.app.presentation.navigation.BackHeader
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AnalyticsScreen(app: ProbabilityLabApplication) {
    val vm = rememberViewModel { AnalyticsViewModel(app.experimentRepository) }
    val overview by vm.overview.collectAsStateWithLifecycle()
    val law by vm.law.collectAsStateWithLifecycle()
    var tab by remember { mutableIntStateOf(0) }
    val palette = LocalPalette.current
    val wide = LocalWindowInfo.current.widthClass != WindowWidthClass.COMPACT

    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = Spacing.screenHorizontal, vertical = Spacing.md)) {
            Text("数据分析", style = LabType.Headline, color = palette.textPrimary)
            Text("基于本地实验记录的统计视图", style = LabType.Caption, color = palette.textSecondary)
            Spacer(Modifier.height(Spacing.md))
            SegmentedControl(
                options = listOf("总览", "分布", "大数定律", "知识"),
                selectedIndex = tab,
                onSelect = { tab = it },
                modifier = Modifier.fillMaxWidth()
            )
        }
        when (tab) {
            0 -> OverviewTab(overview, wide)
            1 -> DistributionTab(overview, wide)
            2 -> LawTab(law, vm)
            else -> KnowledgeTab(wide)
        }
    }
}

@Composable
private fun OverviewTab(overview: AnalyticsOverview, wide: Boolean) {
    val palette = LocalPalette.current
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Spacing.screenHorizontal, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        if (wide) {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    StatTile("累计记录", Format.int(overview.recordCount), Modifier.weight(1f), caption = "本地保存")
                    StatTile("累计轮次", Format.long(overview.totalRounds), Modifier.weight(1f), caption = "所有实验", accent = palette.teal)
                    StatTile("实验类型", "${overview.typeCount} / 5", Modifier.weight(1f), caption = "已产生记录")
                    StatTile(
                        "最近实验",
                        overview.latest?.let { formatDay(it.createdAt) } ?: "—",
                        Modifier.weight(1f),
                        caption = overview.latest?.title ?: "暂无记录"
                    )
                }
            }
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(Modifier.weight(1.1f)) { TypeOverviewCard(overview.aggregates, overview.recordCount) }
                    Column(
                        Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(Spacing.md)
                    ) {
                        if (overview.recent.isNotEmpty()) {
                            RecentRecordsCard(overview.recent.take(10))
                            DailyActivityCard(overview.recent)
                        } else {
                            InfoNote(
                                text = "还没有实验记录。完成任意实验后，这里会显示累计次数、类型分布与最近记录。",
                                tint = palette.textSecondary
                            )
                        }
                    }
                }
            }
        } else {
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    StatTile("累计记录", Format.int(overview.recordCount), Modifier.weight(1f), caption = "本地保存")
                    StatTile("累计轮次", Format.long(overview.totalRounds), Modifier.weight(1f), caption = "所有实验", accent = palette.teal)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    StatTile("实验类型", "${overview.typeCount} / 5", Modifier.weight(1f), caption = "已产生记录")
                    StatTile(
                        "最近实验",
                        overview.latest?.let { formatDay(it.createdAt) } ?: "—",
                        Modifier.weight(1f),
                        caption = overview.latest?.title ?: "暂无记录"
                    )
                }
            }
            item { TypeOverviewCard(overview.aggregates, overview.recordCount) }
            if (overview.recent.isNotEmpty()) {
                item { RecentRecordsCard(overview.recent.take(10)) }
                item { DailyActivityCard(overview.recent) }
            } else {
                item {
                    InfoNote(
                        text = "还没有实验记录。完成任意实验后，这里会显示累计次数、类型分布与最近记录。",
                        tint = palette.textSecondary
                    )
                }
            }
        }
        item {
            DisclaimerNote(
                text = "统计仅来自本机实验记录，不上传、不联网、不涉及任何真实资金。",
                compact = true
            )
        }
    }
}

private fun typeLabel(type: String): String =
    ExperimentType.fromKey(type)?.displayName ?: type

private fun typeColor(type: String, colors: List<androidx.compose.ui.graphics.Color>): androidx.compose.ui.graphics.Color =
    when (ExperimentType.fromKey(type)) {
        ExperimentType.WHEEL -> colors[0]
        ExperimentType.DICE -> colors[1]
        ExperimentType.CARDS -> colors[2]
        ExperimentType.RANDOM_NUMBER -> colors[3]
        ExperimentType.CASINO -> colors[4]
        null -> colors.first()
    }

@Composable
private fun TypeOverviewCard(aggregates: List<TypeAggregate>, recordCount: Int) {
    val palette = LocalPalette.current
    val colors = rememberChartColors()
    LabCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("实验类型分布", style = LabType.Subtitle, color = palette.textPrimary)
            Spacer(Modifier.weight(1f))
            LabelPill(text = "按记录数", color = palette.textSecondary)
        }
        Spacer(Modifier.height(Spacing.sm))
        if (aggregates.isEmpty()) {
            Text("暂无数据", style = LabType.Body, color = palette.textSecondary)
        } else {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                LabDonutChart(
                    slices = aggregates.mapIndexed { index, aggregate ->
                        DonutSlice(
                            label = typeLabel(aggregate.type),
                            value = aggregate.recordCount.toFloat(),
                            color = typeColor(aggregate.type, colors)
                        )
                    },
                    diameter = 170.dp,
                    strokeWidth = 22.dp,
                    centerLabel = "记录",
                    centerValue = Format.int(recordCount)
                )
            }
            Spacer(Modifier.height(Spacing.sm))
            LabBarChart(
                labels = aggregates.map { typeLabel(it.type) },
                series = listOf(
                    ChartSeries(
                        name = "累计轮次",
                        values = aggregates.map { it.totalRounds.toFloat() },
                        color = palette.accent
                    )
                ),
                modifier = Modifier.fillMaxWidth(),
                height = 180.dp,
                showValues = true
            )
        }
    }
}

@Composable
private fun RecentRecordsCard(records: List<ExperimentRecordEntity>) {
    val palette = LocalPalette.current
    LabCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("最近实验记录", style = LabType.Subtitle, color = palette.textPrimary)
            Spacer(Modifier.weight(1f))
            LabelPill(text = "${records.size} 条", color = palette.textSecondary)
        }
        Spacer(Modifier.height(Spacing.sm))
        records.forEach { record ->
            Column(Modifier.fillMaxWidth().padding(vertical = 5.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(record.title, style = LabType.Body, color = palette.textPrimary, modifier = Modifier.weight(1f))
                    Text(formatDay(record.createdAt), style = LabType.Caption, color = palette.textTertiary)
                }
                Text(
                    "${typeLabel(record.type)} · ${record.outcome} · ${Format.int(record.rounds)} 轮",
                    style = LabType.Caption,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
private fun DailyActivityCard(records: List<ExperimentRecordEntity>) {
    val palette = LocalPalette.current
    val formatter = remember { SimpleDateFormat("MM-dd", Locale.getDefault()) }
    val grouped = records.groupBy { formatter.format(Date(it.createdAt)) }
    val labels = grouped.keys.sorted().takeLast(7)
    if (labels.size < 2) return
    LabCard(Modifier.fillMaxWidth()) {
        Text("近期活跃度", style = LabType.Subtitle, color = palette.textPrimary)
        Spacer(Modifier.height(Spacing.sm))
        LabBarChart(
            labels = labels,
            series = listOf(
                ChartSeries(
                    name = "实验记录",
                    values = labels.map { (grouped[it]?.size ?: 0).toFloat() },
                    color = palette.teal
                )
            ),
            modifier = Modifier.fillMaxWidth(),
            height = 170.dp
        )
    }
}

@Composable
private fun DistributionTab(overview: AnalyticsOverview, wide: Boolean) {
    val palette = LocalPalette.current
    val comparable = overview.recent.filter {
        it.theoreticalProbability != null && it.observedFrequency != null
    }.takeLast(8)
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Spacing.screenHorizontal, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        if (wide) {
            item {
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                    verticalAlignment = Alignment.Top
                ) {
                    Box(Modifier.weight(1f)) { TypeRoundsCard(overview) }
                    Box(Modifier.weight(1f)) { TheoryObservedCard(comparable) }
                }
            }
        } else {
            item { TypeRoundsCard(overview) }
            item { TheoryObservedCard(comparable) }
        }
        item {
            DisclaimerNote(
                text = "差异可能来自样本量有限，这是随机误差的正常表现，不构成对随机性的否定。",
                compact = true
            )
        }
    }
}

@Composable
private fun TypeRoundsCard(overview: AnalyticsOverview) {
    val palette = LocalPalette.current
    LabCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("按实验类型的轮次", style = LabType.Subtitle, color = palette.textPrimary)
            Spacer(Modifier.weight(1f))
            LabelPill(text = Format.long(overview.totalRounds), color = palette.teal)
        }
        Spacer(Modifier.height(Spacing.sm))
        if (overview.aggregates.isEmpty()) {
            Text("暂无数据", style = LabType.Body, color = palette.textSecondary)
        } else {
            LabBarChart(
                labels = overview.aggregates.map { typeLabel(it.type) },
                series = listOf(
                    ChartSeries(
                        name = "轮次",
                        values = overview.aggregates.map { it.totalRounds.toFloat() },
                        color = palette.accent
                    )
                ),
                modifier = Modifier.fillMaxWidth(),
                height = 200.dp,
                showValues = true
            )
        }
    }
}

@Composable
private fun TheoryObservedCard(comparable: List<ExperimentRecordEntity>) {
    val palette = LocalPalette.current
    LabCard(Modifier.fillMaxWidth()) {
        Text("理论概率 vs 实际频率", style = LabType.Subtitle, color = palette.textPrimary)
        Text(
            "取最近带有概率记录的实验，比较每轮次的理论值与实际观测值。",
            style = LabType.Caption,
            color = palette.textSecondary
        )
        Spacer(Modifier.height(Spacing.sm))
        if (comparable.isEmpty()) {
            Text("完成带概率参数的实验（转盘、赌桌等）后会显示对比。", style = LabType.Caption, color = palette.textTertiary)
        } else {
            LabTheoryObservedChart(
                labels = comparable.map { formatDay(it.createdAt) },
                theoretical = comparable.map { (it.theoreticalProbability ?: 0.0).toFloat() },
                observed = comparable.map { (it.observedFrequency ?: 0.0).toFloat() },
                modifier = Modifier.fillMaxWidth(),
                height = 210.dp
            )
            Spacer(Modifier.height(Spacing.sm))
            comparable.takeLast(6).forEach { record ->
                val theoretical = record.theoreticalProbability ?: 0.0
                val observed = record.observedFrequency ?: 0.0
                Text(
                    "${record.title}：理论 ${Format.percent(theoretical, 2)} · 实际 ${Format.percent(observed, 2)} · 差 ${Format.signedPoints((observed - theoretical) * 100, 2)} pp",
                    style = LabType.Caption,
                    color = palette.textSecondary,
                    modifier = Modifier.padding(vertical = 2.dp)
                )
            }
        }
    }
}

@Composable
private fun LawTab(state: LawUiState, vm: AnalyticsViewModel) {
    val palette = LocalPalette.current
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Spacing.screenHorizontal, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        item {
            LabCard(Modifier.fillMaxWidth()) {
                Text("大数定律实验", style = LabType.Subtitle, color = palette.textPrimary)
                Text(
                    "选择场景与样本量，观察实际频率如何随试验次数增加而趋近理论概率。",
                    style = LabType.Caption,
                    color = palette.textSecondary
                )
                Spacer(Modifier.height(Spacing.sm))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    items(ConvergenceScenario.entries) { scenario ->
                        ChoiceChip(
                            label = scenario.label,
                            selected = state.scenario == scenario,
                            onClick = { vm.setScenario(scenario) }
                        )
                    }
                }
                Spacer(Modifier.height(Spacing.sm))
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                    AnalyticsViewModel.trialOptions.forEach { trials ->
                        SecondaryButton(
                            text = Format.compact(trials),
                            onClick = { vm.setTrials(trials); vm.runLaw() },
                            modifier = Modifier.weight(1f),
                            enabled = !state.running
                        )
                    }
                }
                Spacer(Modifier.height(Spacing.sm))
                PrimaryButton(
                    text = if (state.running) "模拟中…" else "运行 ${Format.int(state.trials)} 次",
                    onClick = vm::runLaw,
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !state.running
                )
            }
        }
        state.result?.let { result ->
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    StatTile("理论概率", Format.percent(result.theoretical, 3), Modifier.weight(1f))
                    StatTile("实际频率", Format.percent(result.finalFrequency, 3), Modifier.weight(1f), accent = palette.teal)
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                    StatTile("样本量", Format.int(result.trials), Modifier.weight(1f))
                    StatTile(
                        "差异",
                        Format.signedPoints((result.finalFrequency - result.theoretical) * 100, 3),
                        Modifier.weight(1f),
                        caption = "百分点",
                        accent = palette.warning
                    )
                }
            }
            item {
                LabCard(Modifier.fillMaxWidth()) {
                    Text("频率收敛曲线", style = LabType.Subtitle, color = palette.textPrimary)
                    Spacer(Modifier.height(Spacing.sm))
                    val labels = result.points.map { Format.compact(it.sampleSize) }
                    LabLineChart(
                        labels = labels,
                        series = listOf(
                            ChartSeries(
                                name = "实际频率",
                                values = result.points.map { it.frequency.toFloat() },
                                color = palette.teal
                            )
                        ),
                        modifier = Modifier.fillMaxWidth(),
                        height = 220.dp,
                        yMin = 0f,
                        yMax = 1f,
                        referenceLine = result.theoretical.toFloat(),
                        referenceLabel = "理论 ${Format.percent(result.theoretical, 2)}"
                    )
                }
            }
            item {
                InfoNote(
                    text = "样本量较小时曲线波动明显；随着样本量增大，它逐渐靠近理论线，但不会完全重合。这正是大数定律与随机误差的区别。",
                    tint = palette.teal
                )
            }
        }
        item {
            Text(
                "随着独立重复实验次数增加，事件的实际频率通常会逐渐趋近于理论概率，但这并不意味着每一次实验都会产生预期结果。",
                style = LabType.Body,
                color = palette.textSecondary
            )
        }
        item {
            DisclaimerNote(
                text = "大数定律模拟同样在本地运行，不依赖网络，也不会收集任何数据。",
                compact = true
            )
        }
    }
}

@Composable
private fun KnowledgeTab(wide: Boolean) {
    val palette = LocalPalette.current
    LazyColumn(
        Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = Spacing.screenHorizontal, vertical = Spacing.md),
        verticalArrangement = Arrangement.spacedBy(Spacing.md)
    ) {
        item {
            InfoNote(
                text = "概率知识库：每个概念都配有一句解释、一个公式与一个可理解的例子。",
                tint = palette.accent
            )
        }
        if (wide) {
            items(KnowledgeBase.topics.chunked(2)) { rowTopics ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Spacing.md),
                    verticalAlignment = Alignment.Top
                ) {
                    rowTopics.forEach { topic ->
                        Box(Modifier.weight(1f)) { KnowledgeCard(topic) }
                    }
                    if (rowTopics.size == 1) Spacer(Modifier.weight(1f))
                }
            }
        } else {
            items(KnowledgeBase.topics) { topic -> KnowledgeCard(topic) }
        }
    }
}

@Composable
private fun KnowledgeCard(topic: com.probabilitylab.app.domain.knowledge.KnowledgeTopic) {
    val palette = LocalPalette.current
    LabCard(Modifier.fillMaxWidth()) {
        Text(topic.title, style = LabType.Subtitle, color = palette.textPrimary)
        Spacer(Modifier.height(Spacing.xs))
        Text(topic.summary, style = LabType.Body, color = palette.textSecondary)
        topic.formula?.let { formula ->
            Spacer(Modifier.height(Spacing.sm))
            Text(
                formula,
                style = LabType.NumberSmall,
                color = palette.accent,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(palette.surfaceCardHover.copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                    .padding(Spacing.sm)
            )
        }
        Spacer(Modifier.height(Spacing.sm))
        Text(topic.explanation, style = LabType.Caption, color = palette.textSecondary)
        Spacer(Modifier.height(Spacing.xs))
        Text("例子：${topic.example}", style = LabType.Caption, color = palette.textTertiary)
    }
}

private fun formatDay(timestamp: Long): String =
    SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))
