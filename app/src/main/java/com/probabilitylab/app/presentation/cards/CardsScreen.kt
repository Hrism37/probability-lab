package com.probabilitylab.app.presentation.cards

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.probabilitylab.app.ProbabilityLabApplication
import com.probabilitylab.app.core.components.ChoiceChip
import com.probabilitylab.app.core.components.DisclaimerNote
import com.probabilitylab.app.core.components.DonutSlice
import com.probabilitylab.app.core.components.LabCard
import com.probabilitylab.app.core.components.LabDonutChart
import com.probabilitylab.app.core.components.LabelPill
import com.probabilitylab.app.core.components.PrimaryButton
import com.probabilitylab.app.core.components.SecondaryButton
import com.probabilitylab.app.core.components.StatTile
import com.probabilitylab.app.core.design.LabType
import com.probabilitylab.app.core.design.LocalPalette
import com.probabilitylab.app.core.design.LocalReducedMotion
import com.probabilitylab.app.core.design.Radii
import com.probabilitylab.app.core.design.Spacing
import com.probabilitylab.app.core.util.Format
import com.probabilitylab.app.core.window.LocalWindowInfo
import com.probabilitylab.app.core.window.WindowWidthClass
import com.probabilitylab.app.data.preferences.LabPreferences
import com.probabilitylab.app.domain.experiments.CardExperiment
import com.probabilitylab.app.domain.experiments.CardSuit
import com.probabilitylab.app.domain.experiments.PlayingCard
import com.probabilitylab.app.presentation.common.rememberViewModel
import com.probabilitylab.app.presentation.navigation.BackHeader

@Composable
fun CardsScreen(app: ProbabilityLabApplication, onBack: () -> Unit) {
    val vm = rememberViewModel { CardsViewModel(app.experimentRepository, app.settingsRepository) }
    val state by vm.state.collectAsStateWithLifecycle()
    val prefs by app.settingsRepository.preferences.collectAsStateWithLifecycle(initialValue = LabPreferences.DEFAULT)
    val reducedMotion = LocalReducedMotion.current
    val wide = LocalWindowInfo.current.widthClass != WindowWidthClass.COMPACT
    val flip = remember { Animatable(1f) }

    LaunchedEffect(state.drawNonce) {
        if (!prefs.animationsEnabled || reducedMotion) {
            flip.snapTo(1f)
        } else {
            flip.snapTo(0f)
            flip.animateTo(1f, tween(520))
        }
    }

    if (wide) {
        Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(Spacing.xl)) {
            LazyColumn(
                Modifier.weight(0.9f),
                contentPadding = PaddingValues(vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                item { BackHeader("扑克牌抽取", "52 张牌 · 不放回抽样", onBack) }
                item { CardStage(state, flip.value) }
                item { DrawActions(state, vm) }
            }
            LazyColumn(
                Modifier.weight(1.15f),
                contentPadding = PaddingValues(vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.md)
            ) {
                item { DeckStats(state) }
                item { EventPicker(state, vm) }
                item { EventAnalysis(state) }
                item { SuitComposition(state) }
                item {
                    DisclaimerNote(
                        text = "扑克牌仅作为概率样本空间使用，不包含对战、下注、筹码或任何资金功能。",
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
            item { BackHeader("扑克牌抽取", "52 张牌 · 不放回抽样", onBack) }
            item { CardStage(state, flip.value) }
            item { DeckStats(state) }
            item { DrawActions(state, vm) }
            item { EventPicker(state, vm) }
            item { EventAnalysis(state) }
            item { SuitComposition(state) }
            item {
                DisclaimerNote(
                    text = "扑克牌仅作为概率样本空间使用，不包含对战、下注、筹码或任何资金功能。",
                    compact = true
                )
            }
        }
    }
}

@Composable
private fun CardStage(state: CardsUiState, flipProgress: Float) {
    val palette = LocalPalette.current
    LabCard(Modifier.fillMaxWidth(), contentPadding = PaddingValues(Spacing.lg)) {
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            val rotation = 180f * flipProgress
            Box(
                Modifier
                    .width(140.dp)
                    .height(196.dp)
                    .graphicsLayer {
                        rotationY = rotation
                        cameraDistance = 18f * density
                    }
            ) {
                if (flipProgress < 0.5f) {
                    CardBack(Modifier.fillMaxSize())
                } else {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .graphicsLayer { rotationY = 180f }
                    ) {
                        if (state.lastCard != null) {
                            CardFront(state.lastCard!!)
                        } else {
                            CardFront(PlayingCard(com.probabilitylab.app.domain.experiments.CardRank.ACE, CardSuit.SPADES))
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(Spacing.md))
        Text(
            text = state.lastCard?.let { "抽到 ${it.label} · ${it.colorLabel}" } ?: "点击下方按钮抽取一张牌",
            style = LabType.Title,
            color = palette.textPrimary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(Spacing.xxs))
        Text(
            text = "剩余 ${state.remaining.size} 张 · 已抽 ${state.drawn.size} 张 · 不放回",
            style = LabType.Caption,
            color = palette.textSecondary,
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun CardFront(card: PlayingCard) {
    val palette = LocalPalette.current
    val red = Color(0xFFC96B63)
    val ink = if (card.isRed) red else Color(0xFF1B2230)
    Box(
        Modifier
            .fillMaxSize()
            .background(Color(0xFFF2EFE6), RoundedCornerShape(14.dp))
            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
            .padding(10.dp)
    ) {
        Column(Modifier.align(Alignment.TopStart)) {
            Text(card.rank.label, style = LabType.Title.copy(fontSize = 20.sp), color = ink)
            Text(card.suit.symbol, style = LabType.Title.copy(fontSize = 18.sp), color = ink)
        }
        Text(
            text = card.suit.symbol,
            style = LabType.Display.copy(fontSize = 54.sp),
            color = ink,
            modifier = Modifier.align(Alignment.Center)
        )
        Column(Modifier.align(Alignment.BottomEnd), horizontalAlignment = Alignment.End) {
            Text(card.rank.label, style = LabType.Title.copy(fontSize = 20.sp), color = ink)
            Text(card.suit.symbol, style = LabType.Title.copy(fontSize = 18.sp), color = ink)
        }
    }
}

@Composable
private fun CardBack(modifier: Modifier = Modifier) {
    val palette = LocalPalette.current
    Box(
        modifier
            .background(palette.surfaceCardHover, RoundedCornerShape(14.dp))
            .border(1.dp, palette.border, RoundedCornerShape(14.dp))
            .padding(12.dp)
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val step = size.minDimension / 9f
            var x = step / 2f
            while (x < size.width) {
                drawLine(
                    color = palette.accent.copy(alpha = 0.18f),
                    start = Offset(x, 0f),
                    end = Offset(x, size.height),
                    strokeWidth = 1f
                )
                x += step
            }
            var y = step / 2f
            while (y < size.height) {
                drawLine(
                    color = palette.accent.copy(alpha = 0.18f),
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = 1f
                )
                y += step
            }
            drawCircle(
                color = palette.surface.copy(alpha = 0.9f),
                radius = size.minDimension * 0.16f,
                center = center
            )
            drawCircle(
                color = palette.accent,
                radius = size.minDimension * 0.16f,
                center = center,
                style = Stroke(width = 2.dp.toPx())
            )
        }
        Text(
            text = "PL",
            style = LabType.Subtitle,
            color = palette.accent,
            modifier = Modifier.align(Alignment.Center)
        )
    }
}

@Composable
private fun DeckStats(state: CardsUiState) {
    val palette = LocalPalette.current
    Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
        StatTile(
            label = "剩余牌数",
            value = "${state.remaining.size} / 52",
            modifier = Modifier.weight(1f),
            caption = "不放回抽样",
            animateValue = state.remaining.size.toDouble()
        )
        StatTile(
            label = "已抽次数",
            value = Format.int(state.drawn.size),
            modifier = Modifier.weight(1f),
            caption = "共 52 张",
            accent = palette.teal,
            animateValue = state.drawn.size.toDouble()
        )
    }
}

@Composable
private fun DrawActions(state: CardsUiState, vm: CardsViewModel) {
    val palette = LocalPalette.current
    Column(Modifier.fillMaxWidth()) {
        PrimaryButton(
            text = when {
                state.drawing -> "抽取中…"
                state.remaining.isEmpty() -> "牌堆已空"
                else -> "抽取一张"
            },
            onClick = vm::draw,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.drawing && state.remaining.isNotEmpty()
        )
        Spacer(Modifier.height(Spacing.sm))
        SecondaryButton(
            text = "重新洗牌（52 张）",
            onClick = vm::resetDeck,
            modifier = Modifier.fillMaxWidth(),
            enabled = !state.drawing
        )
        if (state.remaining.isEmpty()) {
            Spacer(Modifier.height(Spacing.xs))
            Text("52 张牌已全部抽出，重置牌组即可重新开始。", style = LabType.Caption, color = palette.textTertiary)
        }
    }
}

private fun eventOptions(): List<String> {
    val base = listOf("红色牌", "黑色牌")
    val suits = CardSuit.entries.map { "${it.label} ${it.symbol}" }
    val ranks = CardExperiment.freshDeck().map { "点数 ${it.rank.label}" }.distinct()
    return base + suits + ranks
}

@Composable
private fun EventPicker(state: CardsUiState, vm: CardsViewModel) {
    val palette = LocalPalette.current
    LabCard(Modifier.fillMaxWidth()) {
        Text("选择关注事件", style = LabType.Subtitle, color = palette.textPrimary)
        Spacer(Modifier.height(Spacing.xxs))
        Text(
            "事件概率随剩余牌组实时变化；观察不放回抽样如何改变后续概率。",
            style = LabType.Caption,
            color = palette.textSecondary
        )
        Spacer(Modifier.height(Spacing.sm))
        LazyRow(horizontalArrangement = Arrangement.spacedBy(Spacing.xs)) {
            items(eventOptions()) { event ->
                ChoiceChip(
                    label = event,
                    selected = state.selectedEvent == event,
                    onClick = { vm.selectEvent(event) }
                )
            }
        }
    }
}

@Composable
private fun EventAnalysis(state: CardsUiState) {
    val palette = LocalPalette.current
    val event = state.selectedEvent
    val theoretical = state.currentProbability
    val dragged = state.drawn.size
    val hits = state.hitsFor(event)
    val observed = state.observedFor(event)
    val diff = (observed - theoretical) * 100.0
    LabCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(event, style = LabType.Subtitle, color = palette.textPrimary)
                Text("当前剩余牌组中该事件的概率", style = LabType.Caption, color = palette.textSecondary)
            }
            LabelPill(text = Format.percent(theoretical, 2), color = palette.accent)
        }
        Spacer(Modifier.height(Spacing.md))
        Row(horizontalArrangement = Arrangement.spacedBy(Spacing.sm)) {
            StatTile(
                label = "理论概率",
                value = Format.percent(theoretical, 2),
                modifier = Modifier.weight(1f),
                caption = "按剩余牌组计算"
            )
            StatTile(
                label = "历史命中",
                value = "$hits / $dragged",
                modifier = Modifier.weight(1f),
                caption = "实际抽中的次数",
                accent = palette.teal
            )
        }
        Spacer(Modifier.height(Spacing.sm))
        Text(
            text = if (dragged == 0) {
                "抽牌后显示实际频率与理论概率的差异。"
            } else {
                "实际频率 ${Format.percent(observed, 2)}，与当前理论概率相差 ${Format.signedPoints(diff, 2)} 个百分点。注意：不放回抽样会持续改变理论值，历史频率并不收敛到固定概率。"
            },
            style = LabType.Caption,
            color = palette.textSecondary
        )
    }
}

@Composable
private fun SuitComposition(state: CardsUiState) {
    val palette = LocalPalette.current
    val counts = CardSuit.entries.associateWith { suit -> state.remaining.count { it.suit == suit } }
    val slices = CardSuit.entries.map { suit ->
        DonutSlice(
            label = "${suit.label} ${suit.symbol}",
            value = (counts[suit] ?: 0).toFloat(),
            color = suitColor(suit, palette)
        )
    }
    LabCard(Modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("剩余牌组构成", style = LabType.Subtitle, color = palette.textPrimary)
            Spacer(Modifier.weight(1f))
            LabelPill(text = "${state.remaining.size} 张", color = palette.textSecondary)
        }
        Spacer(Modifier.height(Spacing.sm))
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            LabDonutChart(
                slices = slices,
                diameter = 160.dp,
                strokeWidth = 18.dp,
                centerLabel = "剩余",
                centerValue = state.remaining.size.toString()
            )
        }
    }
}

@Composable
private fun suitColor(suit: CardSuit, palette: com.probabilitylab.app.core.design.LabPalette): Color = when (suit) {
    CardSuit.HEARTS -> Color(0xFFD9736B)
    CardSuit.DIAMONDS -> Color(0xFFE0A96B)
    CardSuit.SPADES -> palette.textSecondary
    CardSuit.CLUBS -> palette.teal
}
