package com.probabilitylab.app.presentation.casino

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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.probabilitylab.app.ProbabilityLabApplication
import com.probabilitylab.app.core.components.ChartSeries
import com.probabilitylab.app.core.components.ChoiceChip
import com.probabilitylab.app.core.components.DisclaimerNote
import com.probabilitylab.app.core.components.GhostButton
import com.probabilitylab.app.core.components.InfoNote
import com.probabilitylab.app.core.components.LabCard
import com.probabilitylab.app.core.components.LabLineChart
import com.probabilitylab.app.core.components.LabSlider
import com.probabilitylab.app.core.components.LabTextField
import com.probabilitylab.app.core.components.LabelPill
import com.probabilitylab.app.core.components.PrimaryButton
import com.probabilitylab.app.core.components.SecondaryButton
import com.probabilitylab.app.core.components.SectionHeader
import com.probabilitylab.app.core.components.StatTile
import com.probabilitylab.app.core.components.ToggleRow
import com.probabilitylab.app.core.design.LabType
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.Spacing
import com.probabilitylab.app.core.util.Format
import com.probabilitylab.app.core.window.LocalWindowInfo
import com.probabilitylab.app.core.window.WindowWidthClass
import com.probabilitylab.app.domain.casino.CasinoGameId
import com.probabilitylab.app.domain.casino.CasinoRules
import com.probabilitylab.app.domain.casino.CasinoSimulator
import com.probabilitylab.app.domain.engine.LuckProfile
import com.probabilitylab.app.presentation.common.rememberViewModel
import com.probabilitylab.app.presentation.navigation.BackHeader
import kotlin.math.roundToInt

@Composable
fun CasinoScreen(app: ProbabilityLabApplication, onBack: () -> Unit) {
    val vm = rememberViewModel { CasinoViewModel(app.experimentRepository, app.settingsRepository) }
    val state by vm.state.collectAsStateWithLifecycle()
    val wide = LocalWindowInfo.current.widthClass != WindowWidthClass.COMPACT

    if (wide) {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(Spacing.xl)) {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                item { BackHeader("概率赌桌", "5 种玩法 · 运气值实验", onBack) }
                item { GamePicker(state, vm) }
                item { TableCard(state, vm) }
            }
            LazyColumn(
                Modifier.weight(1.1f),
                contentPadding = PaddingValues(vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                item { LuckCard(state, vm) }
                item { MathCard(state) }
                item { SimulationCard(state, vm) }
                item { WhyHouseWinsCard() }
                item {
                    DisclaimerNote(
                        text = "赌桌仅用无价值模拟代币演示概率与期望值，不涉及真实资金、充值、提现或任何形式的奖励。",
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
            item { BackHeader("概率赌桌", "5 种玩法 · 运气值实验", onBack) }
            item { GamePicker(state, vm) }
            item { TableCard(state, vm) }
            item { LuckCard(state, vm) }
            item { MathCard(state) }
            item { SimulationCard(state, vm) }
            item { WhyHouseWinsCard() }
            item {
                DisclaimerNote(
                    text = "赌桌仅用无价值模拟代币演示概率与期望值，不涉及真实资金、充值、提现或任何形式的奖励。",
                    compact = true
                )
            }
        }
    }
}

@Composable
private fun GamePicker(state: CasinoUiState, vm: CasinoViewModel) {
    val palette = LocalPalette.current
    Column {
        Text("玩法", style = LabType.Subtitle, color = palette.textPrimary)
        Spacer(Modifier.height(Spacing.xs))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            items(CasinoGameId.entries) { game ->
                ChoiceChip(
                    label = game.title,
                    selected = state.game == game,
                    onClick = { vm.selectGame(game) }
                )
            }
        }
        Spacer(Modifier.height(Spacing.xs))
        Text(state.game.tagline, style = LabType.Caption, color = palette.textSecondary)
    }
}

@Composable
private fun TableCard(state: CasinoUiState, vm: CasinoViewModel) {
    val palette = LocalPalette.current
    val option = state.option
    LabCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(state.game.title, style = LabType.Title, color = palette.textPrimary)
                Text("每局消耗 1 个模拟代币", style = LabType.Caption, color = palette.textSecondary)
            }
            LabelPill(
                text = "${Format.decimal(state.bankroll, 1)} 代币",
                color = if (state.bankroll >= CasinoSimulator.DEFAULT_STARTING_UNITS) palette.teal else palette.warning
            )
        }
        Spacer(Modifier.height(Spacing.sm))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            items(CasinoRules.options(state.game)) { betOption ->
                ChoiceChip(
                    label = "${betOption.label} · ${betOption.payoutText}",
                    selected = state.betType == betOption.type,
                    onClick = { vm.selectBetType(betOption.type) }
                )
            }
        }
        option.selectionRange?.let { range ->
            Spacer(Modifier.height(Spacing.md))
            Text(
                "${option.selectionLabel ?: "选择"}：${state.selection}",
                style = LabType.Caption,
                color = palette.textSecondary
            )
            Spacer(Modifier.height(Spacing.xs))
            SelectionGrid(range = range, selected = state.selection, onSelect = vm::setSelection)
        }
        Spacer(Modifier.height(Spacing.md))
        if (state.lastRound != null) {
            val result = state.lastRound!!
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(
                        if (result.win) palette.teal.copy(alpha = 0.08f) else palette.danger.copy(alpha = 0.07f),
                        RoundedCornerShape(12.dp)
                    )
                    .padding(Spacing.md)
            ) {
                Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                    if (result.tokens.isNotEmpty()) {
                        Text(
                            result.tokens.joinToString("   "),
                            style = LabType.NumberLarge,
                            color = if (result.win) palette.teal else palette.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(Spacing.xs))
                    }
                    Text(result.headline, style = LabType.Subtitle, color = palette.textPrimary)
                    Text(result.detail, style = LabType.Caption, color = palette.textSecondary)
                }
            }
            Spacer(Modifier.height(Spacing.sm))
        }
        PrimaryButton(
            text = when {
                state.simulating -> "模拟运行中…"
                state.bankroll < 1.0 -> "模拟代币已耗尽"
                else -> "进行 1 次实验"
            },
            onClick = vm::playOne,
            modifier = Modifier.fillMaxWidth(),
            enabled = state.canPlay
        )
        Spacer(Modifier.height(Spacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            StatTile("本局胜率", Format.percent(state.adjustedWinProbability, 2), Modifier.weight(1f), caption = "含运气调整")
            StatTile("已进行", Format.int(state.totalRounds), Modifier.weight(1f), caption = "赢 ${state.wins} / 输 ${state.losses}", accent = palette.teal)
        }
        Spacer(Modifier.height(Spacing.sm))
        GhostButton("重置模拟代币与统计", vm::resetBankroll, Modifier.fillMaxWidth())
    }
}

@Composable
private fun SelectionGrid(range: IntRange, selected: Int, onSelect: (Int) -> Unit) {
    val palette = LocalPalette.current
    val values = range.toList()
    val columns = if (values.size > 12) 7 else 6
    Column(verticalArrangement = Arrangement.spacedBy(Spacing.xs)) {
        values.chunked(columns).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
                row.forEach { value ->
                    Box(
                        Modifier
                            .weight(1f)
                            .background(
                                if (value == selected) palette.accent.copy(alpha = 0.25f) else palette.surfaceCardHover.copy(alpha = 0.5f),
                                RoundedCornerShape(6.dp)
                            )
                            .padding(vertical = 7.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = value.toString(),
                            style = LabType.NumberSmall,
                            color = if (value == selected) palette.accent else palette.textSecondary
                        )
                    }
                }
                repeat(columns - row.size) { Spacer(Modifier.weight(1f)) }
            }
        }
    }
}

@Composable
private fun LuckCard(state: CasinoUiState, vm: CasinoViewModel) {
    val palette = LocalPalette.current
    LabCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("运气值", style = LabType.Subtitle, color = palette.textPrimary)
            Spacer(Modifier.weight(1f))
            LabelPill(
                text = when {
                    state.luckValue == 0 -> "0 · 真实概率"
                    state.luckValue > 0 -> "+${state.luckValue} · 有利"
                    else -> "${state.luckValue} · 不利"
                },
                color = when {
                    state.luckValue == 0 -> palette.textSecondary
                    state.luckValue > 0 -> palette.teal
                    else -> palette.warning
                }
            )
        }
        Spacer(Modifier.height(Spacing.xxs))
        Text(
            "仅用于实验：把胜率最多上调或下调 10%。0 表示完全不干预随机过程。它可能让接近公平的单局期望短暂变正，但这只是人为扭曲概率的演示，不能预测下一局，也不存在于真实赌博。",
            style = LabType.Caption,
            color = palette.textSecondary
        )
        Spacer(Modifier.height(Spacing.sm))
        LabSlider(
            value = state.luckValue.toFloat(),
            onValueChange = { vm.setLuck(it.roundToInt()) },
            valueRange = LuckProfile.MIN.toFloat()..LuckProfile.MAX.toFloat(),
            steps = 199,
            label = "运气值（-100 到 100）",
            valueText = state.luckValue.toString()
        )
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            SecondaryButton("最差 -100", { vm.setLuck(-100) }, Modifier.weight(1f))
            SecondaryButton("真实 0", { vm.resetLuck() }, Modifier.weight(1f))
            SecondaryButton("最好 +100", { vm.setLuck(100) }, Modifier.weight(1f))
        }
    }
}

@Composable
private fun MathCard(state: CasinoUiState) {
    val palette = LocalPalette.current
    LabCard(Modifier.fillMaxWidth()) {
        Text("这一注的数学", style = LabType.Subtitle, color = palette.textPrimary)
        Spacer(Modifier.height(Spacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            StatTile("真实胜率", Format.percent(state.trueWinProbability, 2), Modifier.weight(1f), caption = "不调运气")
            StatTile("调整后胜率", Format.percent(state.adjustedWinProbability, 2), Modifier.weight(1f), caption = "运气 ${state.luckValue}", accent = palette.teal)
        }
        Spacer(Modifier.height(Spacing.sm))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            StatTile("中奖赔付", "${Format.decimal(state.averagePayout, 1)}×", Modifier.weight(1f), caption = "净收益倍数")
            StatTile("真实期望", Format.signedDecimal(state.trueExpectedValue, 3), Modifier.weight(1f), caption = "每 1 代币", accent = palette.warning)
        }
        Spacer(Modifier.height(Spacing.sm))
        Text(
            text = "庄家优势 ${Format.percent(-state.trueExpectedValue, 2)}　·　调整后期望 ${Format.signedDecimal(state.adjustedExpectedValue, 3)}",
            style = LabType.Caption,
            color = palette.textSecondary
        )
        val required = state.requiredLuck
        Spacer(Modifier.height(Spacing.xs))
        Text(
            text = when {
                required == null -> "即使运气 +100，这一注的期望仍然为负。"
                required <= 0 -> "这一注的真实期望不为负——但现实中不存在这种可稳定获利的规则。"
                else -> "需要运气值至少 +$required 才能达到零期望；当前为 ${state.luckValue}。"
            },
            style = LabType.Caption,
            color = if (required != null && required in 1..LuckProfile.MAX) palette.warning else palette.textTertiary
        )
    }
}

@Composable
private fun SimulationCard(state: CasinoUiState, vm: CasinoViewModel) {
    val palette = LocalPalette.current
    SectionHeader(title = "长期模拟", subtitle = "模拟越多局，越接近理论期望")
    Spacer(Modifier.height(Spacing.xs))
    LabCard(Modifier.fillMaxWidth()) {
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            listOf(100, 500, 2000).forEach { rounds ->
                SecondaryButton(
                    text = Format.int(rounds),
                    onClick = { vm.setRounds(rounds.toString()); vm.runSimulation() },
                    modifier = Modifier.weight(1f),
                    enabled = !state.simulating
                )
            }
        }
        Spacer(Modifier.height(Spacing.sm))
        Row(verticalAlignment = Alignment.Bottom) {
            LabTextField(
                value = state.roundsText,
                onValueChange = vm::setRounds,
                label = "自定义局数（1–${CasinoSimulator.MAX_ROUNDS}）",
                modifier = Modifier.weight(1f),
                supportingText = state.message
            )
            Spacer(Modifier.width(Spacing.sm))
            PrimaryButton(
                text = if (state.simulating) "运行中" else "运行",
                onClick = vm::runSimulation,
                enabled = !state.simulating
            )
        }
        state.session?.let { session ->
            Spacer(Modifier.height(Spacing.md))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                StatTile("最终代币", Format.decimal(session.finalBankroll, 1), Modifier.weight(1f), accent = if (session.net >= 0) palette.teal else palette.danger)
                StatTile("净变化", Format.signedDecimal(session.net, 1), Modifier.weight(1f), accent = palette.teal)
            }
            Spacer(Modifier.height(Spacing.sm))
            Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
                StatTile("实际胜率", Format.percent(session.observedWinRate, 2), Modifier.weight(1f), caption = "${session.wins}/${session.roundsPlayed}")
                StatTile("是否破产", if (session.ruined) "是" else "否", Modifier.weight(1f), caption = "代币耗尽", accent = palette.warning)
            }
            Spacer(Modifier.height(Spacing.sm))
            if (session.bankrollSeries.size >= 2) {
                val max = session.bankrollSeries.size
                val step = (max / 8).coerceAtLeast(1)
                val labels = session.bankrollSeries.indices.map { index ->
                    if (index % step == 0 || index == max - 1) index.toString() else ""
                }
                LabLineChart(
                    labels = labels,
                    series = listOf(
                        ChartSeries(
                            name = "代币",
                            values = session.bankrollSeries.map { it.toFloat() },
                            color = palette.teal
                        )
                    ),
                    modifier = Modifier.fillMaxWidth(),
                    height = 190.dp,
                    referenceLine = CasinoSimulator.DEFAULT_STARTING_UNITS.toFloat(),
                    referenceLabel = "初始 100"
                )
            }
            state.statistics?.let { stats ->
                Spacer(Modifier.height(Spacing.sm))
                Text(
                    "100 位模拟玩家的结果：${Format.percent(stats.aheadRate, 1)} 最终高于初始，${Format.percent(stats.ruinRate, 1)} 中途破产，平均剩余 ${Format.decimal(stats.averageFinal, 1)} 代币。",
                    style = LabType.Caption,
                    color = palette.textSecondary
                )
            }
        }
    }
}

@Composable
private fun WhyHouseWinsCard() {
    val palette = LocalPalette.current
    LabCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("为什么十赌九输？", style = LabType.Subtitle, color = palette.textPrimary)
            Spacer(Modifier.weight(1f))
            LabelPill(text = "数学，而非运气", color = palette.warning)
        }
        Spacer(Modifier.height(Spacing.sm))
        Text(
            "每一种玩法都把「中奖概率 × 赔付」设计得略低于 1。单局输赢看似随机，但长期重复时，每玩一局的平均损失会累积；资金有限还会带来「先破产、无法等到回归」的风险。",
            style = LabType.Body,
            color = palette.textSecondary
        )
        Spacer(Modifier.height(Spacing.sm))
        Text(
            "运气值只是实验旋钮：+100 最多把胜率提高 10%，而且不会改变规则。把运气保持为 0 时，所有赌桌的长期期望都为负——这正是「十赌九输」的统计学来源：不是某一天运气差，而是规则本身让期望值长期为负。",
            style = LabType.Body,
            color = palette.textSecondary
        )
        Spacer(Modifier.height(Spacing.sm))
        InfoNote(
            text = "本页面不提供充值、提现、兑换或现金奖励；模拟代币没有现实价值，也不能购买。",
            tint = palette.teal
        )
    }
}
