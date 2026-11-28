package com.probabilitylab.app.domain.model

/** The five kinds of activity recorded by the app. */
enum class ExperimentType(val storageKey: String, val displayName: String) {
    WHEEL("wheel", "随机转盘"),
    DICE("dice", "骰子实验"),
    CARDS("cards", "扑克牌抽取"),
    RANDOM_NUMBER("random_numbers", "随机数实验"),
    CASINO("casino", "概率赌桌");

    companion object {
        fun fromKey(key: String): ExperimentType? = entries.firstOrNull { it.storageKey == key }
    }
}
