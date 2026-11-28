package com.probabilitylab.app.presentation.lab

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.probabilitylab.app.ProbabilityLabApplication
import com.probabilitylab.app.presentation.common.ExperimentEntryCard
import com.probabilitylab.app.core.components.InfoNote
import com.probabilitylab.app.core.components.LabCard
import com.probabilitylab.app.core.components.SectionHeader
import com.probabilitylab.app.core.design.LabIcons
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.Radii
import com.probabilitylab.app.core.design.Spacing
import com.probabilitylab.app.core.window.LocalWindowInfo
import com.probabilitylab.app.core.window.dashboardColumns
import com.probabilitylab.app.domain.model.ExperimentType
import com.probabilitylab.app.presentation.common.ExperimentEntry
import com.probabilitylab.app.presentation.common.experimentEntries

/**
 * Laboratory index. On tablets the cards reflow into a two-column grid; the experiment screens
 * themselves switch to a parameter / stage split layout on wide windows.
 */
@Composable
fun LabScreen(
    app: ProbabilityLabApplication,
    onOpenExperiment: (ExperimentType) -> Unit
) {
    val info = LocalWindowInfo.current
    val columns = dashboardColumns(info.width)
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = Spacing.screenHorizontal,
            end = Spacing.screenHorizontal,
            top = Spacing.xl,
            bottom = Spacing.xxxl
        ),
        verticalArrangement = Arrangement.spacedBy(Spacing.lg)
    ) {
        item {
            Column {
                Text(
                    text = "实验室",
                    style = androidx.compose.material3.MaterialTheme.typography.headlineLarge,
                    color = LocalPalette.current.textPrimary
                )
                Spacer(Modifier.height(Spacing.xs))
                Text(
                    text = "五种随机实验，全部离线运行。调整参数，观察概率如何在重复中显现。",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    color = LocalPalette.current.textSecondary
                )
            }
        }
        item {
            InfoNote(
                text = "实验只产生模拟数据，不涉及真实资金。赌桌使用无价值代币，用于观察庄家优势与长期结果。",
                icon = LabIcons.Shield
            )
        }
        item {
            SectionHeader(title = "实验项目", eyebrow = "EXPERIMENTS")
        }
        val rows = experimentEntries.chunked(columns)
        items(rows.size) { index ->
            val rowEntries = rows[index]
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                rowEntries.forEach { entry ->
                    ExperimentEntryCard(
                        entry = entry,
                        onClick = { onOpenExperiment(entry.type) },
                        modifier = Modifier.weight(1f)
                    )
                }
                repeat(columns - rowEntries.size) {
                    Spacer(Modifier.weight(1f))
                }
            }
        }
        item {
            LabCard(Modifier.fillMaxWidth()) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = LabIcons.Clock,
                        contentDescription = null,
                        tint = LocalPalette.current.accent,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(Modifier.width(Spacing.sm))
                    Text(
                        text = "记录与统计",
                        style = androidx.compose.material3.MaterialTheme.typography.titleMedium,
                        color = LocalPalette.current.textPrimary
                    )
                }
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    text = "每次实验可以写入本地记录，并在「数据分析」中查看分布、偏差与频率曲线。记录数量没有上限，只保存在本机数据库。",
                    style = androidx.compose.material3.MaterialTheme.typography.bodyMedium,
                    color = LocalPalette.current.textSecondary
                )
            }
        }
        item {
            ExperimentLegend()
        }
    }
}

@Composable
private fun ExperimentLegend() {
    val palette = LocalPalette.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = Spacing.sm),
        horizontalArrangement = Arrangement.spacedBy(Spacing.sm)
    ) {
        listOf(
            Triple(LabIcons.Wheel, "转盘", palette.accent),
            Triple(LabIcons.Dice, "骰子", palette.teal),
            Triple(LabIcons.Cards, "扑克", palette.warning),
            Triple(LabIcons.Hash, "随机数", palette.success),
            Triple(LabIcons.Chip, "赌桌", palette.danger)
        ).forEach { (icon, label, color) ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(Spacing.xxs))
                Text(
                    text = label,
                    style = androidx.compose.material3.MaterialTheme.typography.labelSmall,
                    color = palette.textTertiary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
