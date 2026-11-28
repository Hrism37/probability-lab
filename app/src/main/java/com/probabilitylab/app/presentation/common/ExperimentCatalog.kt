package com.probabilitylab.app.presentation.common

import androidx.compose.ui.graphics.vector.ImageVector
import com.probabilitylab.app.core.design.LabIcons
import com.probabilitylab.app.domain.model.ExperimentType
import com.probabilitylab.app.presentation.navigation.Routes

/** 首页 / 实验室共用的实验入口元数据。 */
data class ExperimentEntry(
    val type: ExperimentType,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val route: String,
    val tag: String
)

val experimentEntries: List<ExperimentEntry> = listOf(
    ExperimentEntry(
        type = ExperimentType.WHEEL,
        title = "随机转盘",
        subtitle = "配置分区、标签与权重，观察指针停下的位置。",
        icon = LabIcons.Wheel,
        route = Routes.WHEEL,
        tag = "可调权重"
    ),
    ExperimentEntry(
        type = ExperimentType.DICE,
        title = "骰子实验",
        subtitle = "单骰、双骰与批量投掷，对比理论分布。",
        icon = LabIcons.Dice,
        route = Routes.DICE,
        tag = "批量模拟"
    ),
    ExperimentEntry(
        type = ExperimentType.CARDS,
        title = "扑克牌抽取",
        subtitle = "52 张标准牌组，不放回抽样与事件概率。",
        icon = LabIcons.Cards,
        route = Routes.CARDS,
        tag = "不放回"
    ),
    ExperimentEntry(
        type = ExperimentType.RANDOM_NUMBER,
        title = "随机数实验",
        subtitle = "自定义区间与样本量，计算均值、中位数与标准差。",
        icon = LabIcons.Hash,
        route = Routes.RANDOM_NUMBER,
        tag = "统计摘要"
    ),
    ExperimentEntry(
        type = ExperimentType.CASINO,
        title = "概率赌桌",
        subtitle = "五种常见玩法，用长期模拟理解庄家优势与「十赌九输」。",
        icon = LabIcons.Chip,
        route = Routes.CASINO,
        tag = "庄家优势"
    )
)

fun ExperimentType.route(): String = experimentEntries.firstOrNull { it.type == this }?.route
    ?: when (this) {
        ExperimentType.WHEEL -> Routes.WHEEL
        ExperimentType.DICE -> Routes.DICE
        ExperimentType.CARDS -> Routes.CARDS
        ExperimentType.RANDOM_NUMBER -> Routes.RANDOM_NUMBER
        ExperimentType.CASINO -> Routes.CASINO
    }

fun routeExperimentType(route: String?): ExperimentType? =
    experimentEntries.firstOrNull { it.route == route }?.type
