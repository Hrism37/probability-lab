package com.probabilitylab.app.presentation.home

import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.probabilitylab.app.ProbabilityLabApplication
import com.probabilitylab.app.core.components.DisclaimerNote
import com.probabilitylab.app.core.components.GhostButton
import com.probabilitylab.app.core.components.LabCard
import com.probabilitylab.app.core.components.LabelPill
import com.probabilitylab.app.core.components.SectionHeader
import com.probabilitylab.app.core.components.SquareIconButton
import com.probabilitylab.app.core.components.StatTile
import com.probabilitylab.app.core.design.LabIcons
import com.probabilitylab.app.core.design.LabType
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.Radii
import com.probabilitylab.app.core.design.Spacing
import com.probabilitylab.app.core.util.Format
import com.probabilitylab.app.core.window.LocalWindowInfo
import com.probabilitylab.app.core.window.dashboardColumns
import com.probabilitylab.app.domain.model.ExperimentType
import com.probabilitylab.app.presentation.common.ExperimentEntry
import com.probabilitylab.app.presentation.common.experimentEntries
import com.probabilitylab.app.presentation.common.rememberViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun HomeScreen(
    app: ProbabilityLabApplication,
    onOpenExperiment: (ExperimentType) -> Unit,
    onOpenSettings: () -> Unit,
    onOpenAnalytics: () -> Unit
) {
    val viewModel = rememberViewModel { HomeViewModel(app.experimentRepository) }
    val state by viewModel.state.collectAsStateWithLifecycle()
    val info = LocalWindowInfo.current
    val columns = dashboardColumns(info.width)

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Spacing.screenHorizontal,
            end = Spacing.screenHorizontal,
            top = Spacing.lg,
            bottom = Spacing.xxxl
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        item { HomeHeader(onOpenSettings) }
        item { HeroCard() }
        item {
            SectionHeader(
                title = "实验入口",
                eyebrow = "Experiments",
                subtitle = "五个模块，从不同角度观察随机性。"
            )
        }
        item {
            ExperimentGrid(columns = columns) { entry -> onOpenExperiment(entry.type) }
        }
        item {
            SectionHeader(
                title = "本地概览",
                eyebrow = "Overview",
                subtitle = "数据仅保存在这台设备上。",
                action = { GhostButton("数据分析", onOpenAnalytics) }
            )
        }
        item { StatsGrid(state) }
        if (state.recent.isNotEmpty()) {
            item {
                SectionHeader(title = "最近实验", subtitle = "最近 ${state.recent.size} 条本地记录")
            }
            items(state.recent.size) { index -> RecentRecordRow(state.recent[index]) }
        }
        item {
            DisclaimerNote(
                "本应用仅用于概率实验与数学学习，不涉及真实资金，不提供任何形式的充值、提现或交易。所有随机结果均无现实价值。"
            )
        }
    }
}

@Composable
private fun HomeHeader(onOpenSettings: () -> Unit) {
    val palette = LocalPalette.current
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(
                    Brush.linearGradient(
                        listOf(palette.accent.copy(alpha = 0.22f), palette.teal.copy(alpha = 0.12f))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(LabIcons.Flask, contentDescription = null, tint = palette.accent, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("Probability Lab", style = LabType.Title, color = palette.textPrimary)
            Text("Explore randomness.", style = LabType.Caption, color = palette.textTertiary)
        }
        LabelPill(
            text = if (palette.isDark) "深色" else "浅色",
            icon = if (palette.isDark) LabIcons.Moon else LabIcons.Sun,
            color = palette.textSecondary
        )
        Spacer(Modifier.width(8.dp))
        SquareIconButton(
            icon = LabIcons.Sliders,
            contentDescription = "设置",
            onClick = onOpenSettings
        )
    }
}

@Composable
private fun HeroCard() {
    val palette = LocalPalette.current
    LabCard(highlighted = true) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    "理解随机性，\n从一次实验开始。",
                    style = LabType.Headline,
                    color = palette.textPrimary
                )
                Spacer(Modifier.height(10.dp))
                Text(
                    "通过交互实验，观察概率、频率和统计规律。",
                    style = LabType.Body,
                    color = palette.textSecondary
                )
                Spacer(Modifier.height(14.dp))
                LabelPill("离线 · 单机 · 开源", color = palette.teal, icon = LabIcons.Shield)
            }
            Spacer(Modifier.width(12.dp))
            ProbabilityOrbit(Modifier.size(96.dp))
        }
    }
}

@Composable
private fun ProbabilityOrbit(modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Canvas(modifier) {
        val radius = size.minDimension * 0.42f
        val center = center
        drawCircle(
            color = palette.border,
            radius = radius,
            center = center,
            style = Stroke(width = 1.2f)
        )
        drawCircle(
            color = palette.accent.copy(alpha = 0.22f),
            radius = radius * 0.72f,
            center = center,
            style = Stroke(width = 1f)
        )
        drawCircle(color = palette.accent, radius = 3.2f, center = center)
        listOf(
            palette.accent to -1.1f,
            palette.teal to 0.7f,
            palette.textTertiary to 2.4f
        ).forEach { (color, angle) ->
            val x = center.x + kotlin.math.cos(angle) * radius
            val y = center.y + kotlin.math.sin(angle) * radius
            drawCircle(color = color, radius = 4.4f, center = androidx.compose.ui.geometry.Offset(x, y))
            drawLine(
                color = color.copy(alpha = 0.35f),
                start = center,
                end = androidx.compose.ui.geometry.Offset(x, y),
                strokeWidth = 1f
            )
        }
    }
}

@Composable
private fun ExperimentGrid(columns: Int, onOpen: (ExperimentEntry) -> Unit) {
    val rows = experimentEntries.chunked(columns)
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        rows.forEach { rowEntries ->
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                rowEntries.forEach { entry ->
                    ExperimentCard(
                        entry = entry,
                        modifier = Modifier.weight(1f),
                        onClick = { onOpen(entry) }
                    )
                }
                repeat(columns - rowEntries.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun ExperimentCard(entry: ExperimentEntry, modifier: Modifier = Modifier, onClick: () -> Unit) {
    val palette = LocalPalette.current
    LabCard(modifier = modifier, onClick = onClick, highlighted = entry.type == ExperimentType.CASINO) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(palette.accentSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    entry.icon,
                    contentDescription = null,
                    tint = if (entry.type == ExperimentType.CASINO) palette.teal else palette.accent,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(Modifier.weight(1f))
            LabelPill(entry.tag, color = if (entry.type == ExperimentType.CASINO) palette.teal else palette.textTertiary)
        }
        Spacer(Modifier.height(14.dp))
        Text(entry.title, style = LabType.Subtitle, color = palette.textPrimary)
        Spacer(Modifier.height(5.dp))
        Text(
            entry.subtitle,
            style = LabType.Caption,
            color = palette.textSecondary,
            lineHeight = androidx.compose.ui.unit.TextUnit.Unspecified
        )
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("进入实验", style = LabType.Label, color = palette.accent)
            Spacer(Modifier.width(4.dp))
            Icon(LabIcons.ArrowUpRight, contentDescription = null, tint = palette.accent, modifier = Modifier.size(13.dp))
        }
    }
}

@Composable
private fun StatsGrid(state: HomeUiState) {
    val palette = LocalPalette.current
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.md)) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            StatTile(
                label = "累计实验次数",
                value = Format.int(state.totalRounds.coerceAtMost(Int.MAX_VALUE.toLong()).toInt()),
                modifier = Modifier.weight(1f),
                caption = "所有实验的样本总数",
                accent = palette.accent
            )
            StatTile(
                label = "已完成实验类型",
                value = "${state.typeCount} / 5",
                modifier = Modifier.weight(1f),
                caption = "至少有 1 次记录",
                accent = palette.teal
            )
        }
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.md)) {
            StatTile(
                label = "本地记录数量",
                value = Format.int(state.recordCount),
                modifier = Modifier.weight(1f),
                caption = "可随时在设置中清除"
            )
            StatTile(
                label = "最近一次实验",
                value = state.latest?.let { formatTime(it.createdAt) } ?: "—",
                modifier = Modifier.weight(1f),
                caption = state.latest?.title ?: "还没有实验记录"
            )
        }
    }
}

@Composable
private fun RecentRecordRow(record: com.probabilitylab.app.data.local.ExperimentRecordEntity) {
    val palette = LocalPalette.current
    val type = ExperimentType.fromKey(record.type)
    val icon = experimentEntries.firstOrNull { it.type == type }?.icon ?: LabIcons.Flask
    Row(
        Modifier
            .fillMaxWidth()
            .clip(Radii.small)
            .background(palette.surface.copy(alpha = 0.6f))
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = palette.textTertiary, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(record.title, style = LabType.Body, color = palette.textPrimary, maxLines = 1)
            Text(
                "${record.rounds} 次 · ${formatTime(record.createdAt)}",
                style = LabType.Caption,
                color = palette.textTertiary
            )
        }
        Text(
            record.outcome,
            style = LabType.Caption,
            color = palette.teal,
            textAlign = TextAlign.End,
            maxLines = 1
        )
    }
}

internal fun formatTime(timestamp: Long): String =
    SimpleDateFormat("MM-dd HH:mm", Locale.getDefault()).format(Date(timestamp))

internal fun experimentTitle(type: ExperimentType): String =
    experimentEntries.firstOrNull { it.type == type }?.title ?: "实验"

internal fun typeColor(type: ExperimentType, accent: Color, teal: Color): Color =
    if (type == ExperimentType.CASINO) teal else accent
