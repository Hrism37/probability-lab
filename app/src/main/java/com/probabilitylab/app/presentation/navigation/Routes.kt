package com.probabilitylab.app.presentation.navigation

object Routes {
    const val HOME = "home"
    const val LAB = "lab"
    const val ANALYTICS = "analytics"
    const val SETTINGS = "settings"

    const val WHEEL = "wheel"
    const val DICE = "dice"
    const val CARDS = "cards"
    const val RANDOM_NUMBER = "random-number"
    const val CASINO = "casino"

    val topLevel: Set<String> = setOf(HOME, LAB, ANALYTICS, SETTINGS)
}
