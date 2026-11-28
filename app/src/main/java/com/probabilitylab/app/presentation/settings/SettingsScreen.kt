package com.probabilitylab.app.presentation.settings

import android.content.Context
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.probabilitylab.app.BuildConfig
import com.probabilitylab.app.ProbabilityLabApplication
import com.probabilitylab.app.core.components.ChoiceChip
import com.probabilitylab.app.core.components.DisclaimerNote
import com.probabilitylab.app.core.components.InfoNote
import com.probabilitylab.app.core.components.LabCard
import com.probabilitylab.app.core.components.LabSlider
import com.probabilitylab.app.core.components.PrimaryButton
import com.probabilitylab.app.core.components.SecondaryButton
import com.probabilitylab.app.core.components.SectionHeader
import com.probabilitylab.app.core.components.SegmentedControl
import com.probabilitylab.app.core.components.SettingRow
import com.probabilitylab.app.core.components.ToggleRow
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.LabType
import com.probabilitylab.app.core.design.Radii
import com.probabilitylab.app.core.design.Spacing
import com.probabilitylab.app.core.util.Format
import com.probabilitylab.app.data.preferences.LabPreferences
import com.probabilitylab.app.domain.model.ExperimentType
import com.probabilitylab.app.presentation.navigation.BackHeader
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

/**
 * Settings screen: appearance, experiment defaults, luck default, local data transfer and
 * the about section. All files are handled through the Storage Access Framework so the app
 * never requests a storage permission and never touches the network.
 */
@Composable
fun SettingsScreen(app: ProbabilityLabApplication, onBack: () -> Unit) {
    val palette = LocalPalette.current
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val settings = app.settingsRepository
    val repository = app.experimentRepository

    val prefs by settings.preferences.collectAsStateWithLifecycle(LabPreferences.DEFAULT)
    val recordCount by repository.recordCount.collectAsStateWithLifecycle(0)
    var message by remember { mutableStateOf<String?>(null) }
    var confirmClear by remember { mutableStateOf(false) }
    var importing by remember { mutableStateOf(false) }

    LaunchedEffect(message) {
        if (message != null) {
            kotlinx.coroutines.delay(4000)
            message = null
        }
    }

    val exportJson = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val text = repository.exportJson()
                    writeText(context, uri, text)
                    "已导出 JSON 文件"
                }.onSuccess { message = it }
                    .onFailure { message = "导出失败：${it.message}" }
            }
        }
    }

    val exportCsv = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri ->
        if (uri != null) {
            scope.launch {
                runCatching {
                    val text = repository.exportCsv()
                    writeText(context, uri, text)
                    "已导出 CSV 文件"
                }.onSuccess { message = it }
                    .onFailure { message = "导出失败：${it.message}" }
            }
        }
    }

    val importFile = rememberLauncherForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            importing = true
            scope.launch {
                runCatching {
                    val text = withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() }
                            ?: error("无法读取文件")
                    }
                    if (text.length > 8_000_000) error("文件过大，最大支持 8 MB")
                    val summary = if (text.trimStart().startsWith("{")) {
                        repository.importJson(text)
                    } else {
                        repository.importCsv(text)
                    }
                    "已导入 ${summary.imported} 条记录，跳过 ${summary.skipped} 条"
                }.onSuccess { message = it }
                    .onFailure { message = "导入失败：${it.message ?: "文件格式不正确"}" }
                importing = false
            }
        }
    }

    Column(Modifier.fillMaxWidth()) {
        BackHeader(title = "设置", subtitle = "外观、实验默认值与本地数据管理", onBack = onBack)
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(
                start = Spacing.screenHorizontal,
                end = Spacing.screenHorizontal,
                bottom = Spacing.xxl
            ),
            verticalArrangement = Arrangement.spacedBy(Spacing.lg)
        ) {
            if (message != null) {
                item { InfoNote(text = message!!) }
            }

            item {
                LabCard(Modifier.fillMaxWidth()) {
                    SectionHeader(title = "外观", eyebrow = "APPEARANCE")
                    Spacer(Modifier.height(Spacing.md))
                    Text(
                        "主题模式",
                        style = LabType.Label,
                        color = palette.textSecondary
                    )
                    Spacer(Modifier.height(Spacing.sm))
                    val themeIndex = when (prefs.themeMode) {
                        LabPreferences.THEME_DARK -> 0
                        LabPreferences.THEME_LIGHT -> 1
                        else -> 2
                    }
                    SegmentedControl(
                        options = listOf("深色", "浅色", "跟随系统"),
                        selectedIndex = themeIndex,
                        onSelect = { index ->
                            scope.launch {
                                settings.setThemeMode(
                                    when (index) {
                                        0 -> LabPreferences.THEME_DARK
                                        1 -> LabPreferences.THEME_LIGHT
                                        else -> LabPreferences.THEME_SYSTEM
                                    }
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(Modifier.height(Spacing.md))
                    ToggleRow(
                        title = "界面动画",
                        subtitle = "关闭后转盘、骰子与图表直接显示结果",
                        checked = prefs.animationsEnabled,
                        onCheckedChange = { scope.launch { settings.setAnimationsEnabled(it) } }
                    )
                    ToggleRow(
                        title = "图表网格线",
                        subtitle = "在柱状图与折线图中显示参考网格",
                        checked = prefs.showGrid,
                        onCheckedChange = { scope.launch { settings.setShowGrid(it) } }
                    )
                    ToggleRow(
                        title = "理论概率参考线",
                        subtitle = "在对比图中叠加理论值",
                        checked = prefs.showTheoryOverlay,
                        onCheckedChange = { scope.launch { settings.setShowTheoryOverlay(it) } }
                    )
                }
            }

            item {
                LabCard(Modifier.fillMaxWidth()) {
                    SectionHeader(title = "实验设置", eyebrow = "EXPERIMENTS")
                    Spacer(Modifier.height(Spacing.md))
                    Text("默认实验", style = LabType.Label, color = palette.textSecondary)
                    Spacer(Modifier.height(Spacing.sm))
                    Column(verticalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        ExperimentType.entries.chunked(3).forEach { rowTypes ->
                            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                                rowTypes.forEach { type ->
                                    ChoiceChip(
                                        label = type.displayName,
                                        selected = prefs.defaultExperiment == type.storageKey,
                                        onClick = {
                                            scope.launch { settings.setDefaultExperiment(type.storageKey) }
                                        }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(Spacing.md))
                    ToggleRow(
                        title = "保存实验记录",
                        subtitle = "关闭后实验照常运行，但不会写入本地历史记录",
                        checked = prefs.saveRecords,
                        onCheckedChange = { scope.launch { settings.setSaveRecords(it) } }
                    )
                    Spacer(Modifier.height(Spacing.md))
                    Text("默认批量实验规模", style = LabType.Label, color = palette.textSecondary)
                    Spacer(Modifier.height(Spacing.sm))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        listOf(10, 100, 500, 1000, 2000).forEach { size ->
                            ChoiceChip(
                                label = size.toString(),
                                selected = prefs.defaultBatchSize == size,
                                onClick = { scope.launch { settings.setDefaultBatchSize(size) } }
                            )
                        }
                    }
                }
            }

            item {
                LabCard(Modifier.fillMaxWidth()) {
                    SectionHeader(
                        title = "运气值默认设置",
                        eyebrow = "LUCK OFFSET",
                        subtitle = "仅用于概率实验。0 表示完全不改变真实概率；范围 -100 到 +100。"
                    )
                    Spacer(Modifier.height(Spacing.md))
                    LabSlider(
                        value = prefs.luckValue.toFloat(),
                        onValueChange = { value ->
                            scope.launch { settings.setLuckValue(value.roundToInt()) }
                        },
                        valueRange = -100f..100f,
                        steps = 199,
                        label = "默认运气值",
                        valueText = luckLabel(prefs.luckValue)
                    )
                    Spacer(Modifier.height(Spacing.sm))
                    Text(
                        "实验页仍可单独调整运气值。负值会降低有利结果的概率，正值会提高，最大幅度为 10%。这只是演示概率敏感度的人为旋钮：把运气保持为 0 时，所有赌桌的长期期望值都是负的。",
                        style = LabType.Caption,
                        color = palette.textTertiary
                    )
                }
            }

            item {
                LabCard(Modifier.fillMaxWidth()) {
                    SectionHeader(
                        title = "数据管理",
                        eyebrow = "LOCAL DATA",
                        subtitle = "所有数据只保存在本机，不会上传。导入前会严格校验文件内容。"
                    )
                    Spacer(Modifier.height(Spacing.md))
                    SettingRow(
                        title = "本地实验记录",
                        subtitle = "仅用于统计，不参与排名或奖励",
                        trailing = {
                            Text(
                                "${Format.int(recordCount)} 条",
                                style = LabType.NumberSmall,
                                color = palette.accent
                            )
                        }
                    )
                    Spacer(Modifier.height(Spacing.md))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        SecondaryButton(
                            text = "导出 JSON",
                            onClick = { exportJson.launch("probability-lab-${System.currentTimeMillis()}.json") },
                            modifier = Modifier.weight(1f)
                        )
                        SecondaryButton(
                            text = "导出 CSV",
                            onClick = { exportCsv.launch("probability-lab-${System.currentTimeMillis()}.csv") },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(Spacing.sm))
                    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                        SecondaryButton(
                            text = if (importing) "正在导入…" else "导入数据",
                            onClick = {
                                importFile.launch(
                                    arrayOf("application/json", "text/csv", "text/plain", "application/octet-stream")
                                )
                            },
                            modifier = Modifier.weight(1f),
                            enabled = !importing
                        )
                        PrimaryButton(
                            text = "清除全部历史",
                            onClick = { confirmClear = true },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(Modifier.height(Spacing.sm))
                    Text(
                        "导入会先清空当前记录，再写入文件中的有效记录；格式错误或字段越界的数据会被跳过。",
                        style = LabType.Caption,
                        color = palette.textTertiary
                    )
                }
            }

            item {
                LabCard(Modifier.fillMaxWidth()) {
                    SectionHeader(title = "关于", eyebrow = "ABOUT")
                    Spacer(Modifier.height(Spacing.md))
                    SettingRow(title = "应用名称", trailing = { Text("Probability Lab · 概率实验室", color = palette.textPrimary, style = LabType.Body) })
                    SettingRow(title = "版本", trailing = { Text(BuildConfig.VERSION_NAME, style = LabType.NumberSmall, color = palette.textPrimary) })
                    SettingRow(title = "开源许可证", trailing = { Text("MIT License", color = palette.textPrimary, style = LabType.Body) })
                    Spacer(Modifier.height(Spacing.md))
                    Text(
                        "Probability Lab 是一个离线概率实验与数学学习工具：通过转盘、骰子、扑克、随机数、赌桌模型和大数定律演示，帮助理解随机性。所有随机结果都没有现实价值。",
                        style = LabType.Body,
                        color = palette.textSecondary
                    )
                    Spacer(Modifier.height(Spacing.md))
                    Text("第三方依赖", style = LabType.Label, color = palette.textSecondary)
                    Spacer(Modifier.height(Spacing.xs))
                    listOf(
                        "Kotlin · Apache-2.0",
                        "Jetpack Compose / Material 3 · Apache-2.0",
                        "AndroidX Lifecycle / Navigation / Room / DataStore · Apache-2.0",
                        "Kotlin Coroutines · Apache-2.0",
                        "Gson · Apache-2.0"
                    ).forEach { line ->
                        Text("· $line", style = LabType.Caption, color = palette.textTertiary)
                    }
                    Spacer(Modifier.height(Spacing.md))
                    Text(
                        "开源代码仓库：待发布（项目尚未上传 GitHub，因此这里不填写虚构地址）。源码与构建说明随工程一同提供。",
                        style = LabType.Caption,
                        color = palette.textTertiary
                    )
                    Spacer(Modifier.height(Spacing.sm))
                    Text(
                        "隐私说明：本应用不申请 INTERNET 权限，不接入广告或分析 SDK，不收集个人信息与设备标识，不通过 WebView 加载远程页面。",
                        style = LabType.Caption,
                        color = palette.textTertiary
                    )
                }
            }

            item {
                DisclaimerNote(
                    text = "本应用仅用于概率实验与数学学习，不涉及真实资金，不提供任何形式的充值、提现或交易。赌桌中的「模拟代币」没有现实价值，也不能兑换。"
                )
            }
        }
    }

    if (confirmClear) {
        AlertDialog(
            onDismissRequest = { confirmClear = false },
            title = { Text("清除全部历史记录？", color = palette.textPrimary) },
            text = {
                Text(
                    "这会删除本机上所有实验记录，且无法恢复。设置偏好不会受影响。",
                    color = palette.textSecondary
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    scope.launch {
                        repository.clearAll()
                        confirmClear = false
                        message = "已清除全部实验记录"
                    }
                }) {
                    Text("清除", color = palette.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmClear = false }) {
                    Text("取消", color = palette.textSecondary)
                }
            },
            containerColor = palette.surfaceCard,
            shape = Radii.cardLarge
        )
    }
}

private fun luckLabel(value: Int): String = when {
    value == 0 -> "0 · 真实概率"
    value > 0 -> "+$value · 提高有利结果"
    else -> "$value · 降低有利结果"
}

private fun writeText(context: Context, uri: Uri, text: String) {
    context.contentResolver.openOutputStream(uri)?.use { stream ->
        stream.write(text.toByteArray(Charsets.UTF_8))
    } ?: error("无法写入目标文件")
}
