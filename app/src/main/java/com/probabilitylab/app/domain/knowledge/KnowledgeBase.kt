package com.probabilitylab.app.domain.knowledge

data class KnowledgeTopic(
    val title: String,
    val summary: String,
    val formula: String?,
    val explanation: String,
    val example: String
)

/** Plain-language probability topics, each with a formula and a concrete example. */
object KnowledgeBase {

    val topics: List<KnowledgeTopic> = listOf(
        KnowledgeTopic(
            title = "什么是概率",
            summary = "概率是对随机事件发生可能性的度量，取值在 0 到 1 之间。",
            formula = "P(A) ∈ [0, 1]",
            explanation = "概率不是「一定会发生」，而是长期重复实验中的相对频率的稳定值。概率为 0 表示几乎不可能，为 1 表示几乎必然。",
            example = "掷一枚公平硬币，正面出现的概率是 0.5；这并不意味着掷两次一定一正一反。"
        ),
        KnowledgeTopic(
            title = "随机事件",
            summary = "在一次随机试验中可能出现也可能不出现的结果集合。",
            formula = "事件 A ⊆ 样本空间 Ω",
            explanation = "「掷出偶数点」是一个事件，它包含 2、4、6 三个基本结果。事件可以组合：并、交、补分别对应「或」「且」「不发生」。",
            example = "掷骰子时，A = 掷出偶数 = {2, 4, 6}，P(A) = 3/6 = 0.5。"
        ),
        KnowledgeTopic(
            title = "样本空间",
            summary = "一次试验所有可能结果的集合，通常记作 Ω。",
            formula = "Ω = {所有可能结果}",
            explanation = "样本空间必须完整且互斥。扑克牌实验中，52 张牌就是样本空间；抽到红牌是其中一个事件。",
            example = "抽一张牌：Ω 有 52 个元素；事件「红牌」有 26 个元素，所以概率是 26/52。"
        ),
        KnowledgeTopic(
            title = "独立事件",
            summary = "一个事件的发生不影响另一个事件发生的概率。",
            formula = "P(A ∩ B) = P(A) × P(B)",
            explanation = "独立不等于互斥。互斥事件不能同时发生；独立事件可以同时发生，只是彼此不提供信息。",
            example = "连续掷两次骰子，第一次是 6 不影响第二次；两次都是 6 的概率是 1/6 × 1/6 = 1/36。"
        ),
        KnowledgeTopic(
            title = "条件概率",
            summary = "在已知事件 B 发生的条件下，事件 A 发生的概率。",
            formula = "P(A|B) = P(A ∩ B) / P(B)",
            explanation = "新信息会改变样本空间。不放回抽牌时，抽走一张红牌后，剩余牌中红牌的比例就改变了。",
            example = "已抽走一张红牌，剩下 51 张中有 25 张红牌，下一张红的概率变为 25/51 ≈ 49.0%。"
        ),
        KnowledgeTopic(
            title = "数学期望",
            summary = "随机变量长期取值的加权平均，即「平均能得到的净收益」。",
            formula = "E[X] = Σ xᵢ · P(xᵢ)",
            explanation = "期望不是某一局的结果，而是重复很多次后的平均水平。赌场游戏通常设计为负期望，这是庄家优势的数学来源。",
            example = "轮盘押红色：赢 +1 的概率 18/37，输 −1 的概率 19/37，E = 18/37 − 19/37 = −1/37 ≈ −0.027。"
        ),
        KnowledgeTopic(
            title = "大数定律",
            summary = "随着独立重复试验次数增加，实际频率通常逐渐接近理论概率。",
            formula = "lim (n→∞) (成功次数 / n) = P(A)",
            explanation = "大数定律描述的是长期趋势，而不是补偿机制。连续出现多次正面后，下一次正面的概率仍然是 0.5。",
            example = "抛硬币 100 次可能得到 58 次正面；抛 100000 次时，正面比例通常会非常接近 0.5。"
        ),
        KnowledgeTopic(
            title = "随机误差",
            summary = "实际观测值偏离理论值的部分，来自随机波动而非计算错误。",
            formula = "误差 = 观测频率 − 理论概率",
            explanation = "样本量越小，随机误差通常越大；但误差不会「自动平衡」。理解误差大小有助于判断数据是否异常。",
            example = "掷 10 次骰子，某个点数出现 0 次并不奇怪；掷 10000 次时，每个点数都应在 1/6 附近。"
        )
    )
}
