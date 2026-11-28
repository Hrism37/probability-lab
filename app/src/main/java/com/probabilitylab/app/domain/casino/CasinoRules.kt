package com.probabilitylab.app.domain.casino

import com.probabilitylab.app.domain.engine.LuckEngine
import com.probabilitylab.app.domain.engine.LuckProfile
import com.probabilitylab.app.domain.engine.RandomSource
import com.probabilitylab.app.domain.experiments.CardExperiment
import com.probabilitylab.app.domain.experiments.PlayingCard

/**
 * Exact rules, probabilities and payouts for the five simulator tables.
 *
 * Every game exposes its *true* win probability and expected value, plus the value after
 * the fictional luck adjustment. The displayed outcome is always chosen from the same
 * win/lose partition that determined the result, so what the user sees can never disagree
 * with what gets recorded.
 */
object CasinoRules {

    val rouletteRedNumbers: Set<Int> = setOf(
        1, 3, 5, 7, 9, 12, 14, 16, 18, 19, 21, 23, 25, 27, 30, 32, 34, 36
    )

    val slotSymbols: List<SlotSymbol> = listOf(
        SlotSymbol("◆", "钻石", 80.0),
        SlotSymbol("▲", "三角", 50.0),
        SlotSymbol("●", "圆点", 30.0),
        SlotSymbol("■", "方块", 20.0),
        SlotSymbol("✚", "十字", 12.0),
        SlotSymbol("★", "星星", 8.0)
    )

    /** All 216 ordered outcomes of three dice, precomputed for exact partitions. */
    private val sicBoRolls: List<SicBoRoll> = buildList {
        for (a in 1..6) for (b in 1..6) for (c in 1..6) add(SicBoRoll(listOf(a, b, c)))
    }

    /** All 52 × 51 ordered dragon/tiger card pairs. */
    private val dragonTigerPairs: List<Pair<PlayingCard, PlayingCard>> = run {
        val deck = CardExperiment.freshDeck()
        deck.flatMap { dragon -> deck.filter { it != dragon }.map { tiger -> dragon to tiger } }
    }

    fun options(game: CasinoGameId): List<CasinoBetOption> = when (game) {
        CasinoGameId.ROULETTE -> listOf(
            CasinoBetOption("RED", "押红色", "1 : 1"),
            CasinoBetOption("BLACK", "押黑色", "1 : 1"),
            CasinoBetOption("ODD", "押单数", "1 : 1"),
            CasinoBetOption("EVEN", "押双数", "1 : 1"),
            CasinoBetOption("LOW", "押小（1–18）", "1 : 1"),
            CasinoBetOption("HIGH", "押大（19–36）", "1 : 1"),
            CasinoBetOption(
                "NUMBER", "押单个号码", "35 : 1",
                selectionLabel = "号码", selectionRange = 0..36, defaultSelection = 7
            )
        )
        CasinoGameId.SIC_BO -> listOf(
            CasinoBetOption("BIG", "买大（11–17）", "1 : 1"),
            CasinoBetOption("SMALL", "买小（4–10）", "1 : 1"),
            CasinoBetOption(
                "TRIPLE", "押围骰（三点相同）", "150 : 1",
                selectionLabel = "点数", selectionRange = 1..6, defaultSelection = 6
            )
        )
        CasinoGameId.DRAGON_TIGER -> listOf(
            CasinoBetOption("DRAGON", "押龙", "1 : 1（和局算输）"),
            CasinoBetOption("TIGER", "押虎", "1 : 1（和局算输）")
        )
        CasinoGameId.SLOT -> listOf(
            CasinoBetOption("SPIN", "启动摇奖", "最高 80×")
        )
        CasinoGameId.LUCKY_NUMBER -> listOf(
            CasinoBetOption(
                "LUCKY", "选一个幸运号码", "8 : 1",
                selectionLabel = "号码", selectionRange = 1..10, defaultSelection = 7
            )
        )
    }

    fun defaultBet(game: CasinoGameId): CasinoBet {
        val option = options(game).first()
        return CasinoBet(game, option.type, option.defaultSelection)
    }

    fun option(bet: CasinoBet): CasinoBetOption =
        options(bet.game).firstOrNull { it.type == bet.type } ?: options(bet.game).first()

    fun normalize(bet: CasinoBet): CasinoBet {
        val option = option(bet)
        val range = option.selectionRange ?: return bet.copy(selection = 0)
        return bet.copy(selection = bet.selection.coerceIn(range.first, range.last))
    }

    fun label(bet: CasinoBet): String {
        val normalized = normalize(bet)
        val option = option(normalized)
        return if (option.selectionRange != null) {
            "${option.label} ${normalized.selection}"
        } else {
            option.label
        }
    }

    fun trueWinProbability(bet: CasinoBet): Double {
        val normalized = normalize(bet)
        return when (normalized.game) {
            CasinoGameId.ROULETTE -> winningRouletteNumbers(normalized).size / 37.0
            CasinoGameId.SIC_BO -> sicBoRolls.count { matchesSicBo(it, normalized) } / 216.0
            CasinoGameId.DRAGON_TIGER -> dragonTigerPairs.count { matchesDragonTiger(it, normalized) } /
                dragonTigerPairs.size.toDouble()
            CasinoGameId.SLOT -> 1.0 / 36.0
            CasinoGameId.LUCKY_NUMBER -> 1.0 / 10.0
        }
    }

    fun averageWinPayout(bet: CasinoBet): Double {
        val normalized = normalize(bet)
        return when (normalized.game) {
            CasinoGameId.ROULETTE -> if (normalized.type == "NUMBER") 35.0 else 1.0
            CasinoGameId.SIC_BO -> if (normalized.type == "TRIPLE") 150.0 else 1.0
            CasinoGameId.DRAGON_TIGER -> 1.0
            CasinoGameId.SLOT -> slotSymbols.sumOf { it.payout } / slotSymbols.size
            CasinoGameId.LUCKY_NUMBER -> 8.0
        }
    }

    fun trueExpectedValue(bet: CasinoBet): Double =
        LuckEngine.expectedValue(trueWinProbability(bet), averageWinPayout(bet))

    fun adjustedWinProbability(bet: CasinoBet, luck: LuckProfile): Double =
        LuckEngine.adjustedProbability(trueWinProbability(bet), luck)

    fun adjustedExpectedValue(bet: CasinoBet, luck: LuckProfile): Double =
        LuckEngine.expectedValue(adjustedWinProbability(bet, luck), averageWinPayout(bet))

    /** Luck value needed to break even, or null when even +100 cannot get there. */
    fun requiredLuck(bet: CasinoBet): Int? =
        LuckEngine.requiredLuck(trueWinProbability(bet), averageWinPayout(bet))

    fun play(bet: CasinoBet, luck: LuckProfile, random: RandomSource): CasinoRoundResult {
        val normalized = normalize(bet)
        val win = random.nextDouble() < adjustedWinProbability(normalized, luck)
        return when (normalized.game) {
            CasinoGameId.ROULETTE -> playRoulette(normalized, win, random)
            CasinoGameId.SIC_BO -> playSicBo(normalized, win, random)
            CasinoGameId.DRAGON_TIGER -> playDragonTiger(normalized, win, random)
            CasinoGameId.SLOT -> playSlot(win, random)
            CasinoGameId.LUCKY_NUMBER -> playLuckyNumber(normalized, win, random)
        }
    }

    // ------------------------------------------------------------------ roulette

    fun colorLabel(number: Int): String = when {
        number == 0 -> "绿色"
        number in rouletteRedNumbers -> "红色"
        else -> "黑色"
    }

    private fun winningRouletteNumbers(bet: CasinoBet): Set<Int> = when (bet.type) {
        "RED" -> rouletteRedNumbers
        "BLACK" -> (1..36).filter { it !in rouletteRedNumbers }.toSet()
        "ODD" -> (1..36).filter { it % 2 == 1 }.toSet()
        "EVEN" -> (1..36).filter { it % 2 == 0 }.toSet()
        "LOW" -> (1..18).toSet()
        "HIGH" -> (19..36).toSet()
        "NUMBER" -> setOf(bet.selection.coerceIn(0, 36))
        else -> emptySet()
    }

    private fun playRoulette(bet: CasinoBet, win: Boolean, random: RandomSource): CasinoRoundResult {
        val winning = winningRouletteNumbers(bet).toList()
        val losing = (0..36).filter { it !in winning }
        val pool = if (win) winning else losing
        val number = pool[random.nextInt(pool.size)]
        val payout = if (bet.type == "NUMBER") 35.0 else 1.0
        val betLabel = label(bet)
        return CasinoRoundResult(
            win = win,
            net = if (win) payout else -1.0,
            headline = "$number · ${colorLabel(number)}",
            detail = "$betLabel，${if (win) "命中 +${formatUnits(payout)}" else "未中 −1"}",
            tokens = listOf(number.toString(), colorLabel(number))
        )
    }

    // ------------------------------------------------------------------- sic bo

    data class SicBoRoll(val values: List<Int>) {
        val sum: Int get() = values.sum()
        val isTriple: Boolean get() = values[0] == values[1] && values[1] == values[2]
        val tripleValue: Int get() = values[0]
        val isBig: Boolean get() = sum in 11..17 && !isTriple
        val isSmall: Boolean get() = sum in 4..10 && !isTriple
        val label: String get() = values.joinToString(" ")
    }

    private fun matchesSicBo(roll: SicBoRoll, bet: CasinoBet): Boolean = when (bet.type) {
        "BIG" -> roll.isBig
        "SMALL" -> roll.isSmall
        "TRIPLE" -> roll.isTriple && roll.tripleValue == bet.selection
        else -> false
    }

    private fun playSicBo(bet: CasinoBet, win: Boolean, random: RandomSource): CasinoRoundResult {
        val winning = sicBoRolls.filter { matchesSicBo(it, bet) }
        val losing = sicBoRolls.filterNot { matchesSicBo(it, bet) }
        val pool = if (win) winning else losing
        val roll = pool[random.nextInt(pool.size)]
        val payout = if (bet.type == "TRIPLE") 150.0 else 1.0
        val category = when {
            roll.isTriple -> "围骰 ${roll.tripleValue}"
            roll.isBig -> "大"
            roll.isSmall -> "小"
            else -> "和"
        }
        return CasinoRoundResult(
            win = win,
            net = if (win) payout else -1.0,
            headline = "${roll.label} · ${roll.sum}",
            detail = "${label(bet)}，$category，${if (win) "命中 +${formatUnits(payout)}" else "未中 −1"}",
            tokens = roll.values.map { it.toString() }
        )
    }

    // -------------------------------------------------------------- dragon tiger

    private fun matchesDragonTiger(pair: Pair<PlayingCard, PlayingCard>, bet: CasinoBet): Boolean {
        val (dragon, tiger) = pair
        return when (bet.type) {
            "DRAGON" -> dragon.rank.value > tiger.rank.value
            "TIGER" -> tiger.rank.value > dragon.rank.value
            else -> false
        }
    }

    private fun playDragonTiger(bet: CasinoBet, win: Boolean, random: RandomSource): CasinoRoundResult {
        val winning = dragonTigerPairs.filter { matchesDragonTiger(it, bet) }
        val losing = dragonTigerPairs.filterNot { matchesDragonTiger(it, bet) }
        val pool = if (win) winning else losing
        val (dragon, tiger) = pool[random.nextInt(pool.size)]
        return CasinoRoundResult(
            win = win,
            net = if (win) 1.0 else -1.0,
            headline = "${dragon.label}  vs  ${tiger.label}",
            detail = "${label(bet)}，${if (win) "命中 +1" else "未中 −1"}",
            tokens = listOf(dragon.label, tiger.label)
        )
    }

    // ------------------------------------------------------------------- slot

    private fun playSlot(win: Boolean, random: RandomSource): CasinoRoundResult {
        if (win) {
            val symbol = slotSymbols[random.nextInt(slotSymbols.size)]
            return CasinoRoundResult(
                win = true,
                net = symbol.payout,
                headline = List(3) { symbol.glyph }.joinToString(" "),
                detail = "三连 ${symbol.name}，+${formatUnits(symbol.payout)}",
                tokens = List(3) { symbol.glyph }
            )
        }
        var symbols: List<SlotSymbol>
        var attempts = 0
        do {
            symbols = List(3) { slotSymbols[random.nextInt(slotSymbols.size)] }
            attempts++
        } while (symbols[0] == symbols[1] && symbols[1] == symbols[2] && attempts < 30)
        if (symbols[0] == symbols[1] && symbols[1] == symbols[2]) {
            val replacement = (symbols[0].name.hashCode().let { kotlin.math.abs(it) } % slotSymbols.size)
                .let { slotSymbols[it] }
            symbols = symbols.take(2) + replacement
        }
        return CasinoRoundResult(
            win = false,
            net = -1.0,
            headline = symbols.joinToString(" ") { it.glyph },
            detail = "未对齐，−1",
            tokens = symbols.map { it.glyph }
        )
    }

    // ------------------------------------------------------------ lucky number

    private fun playLuckyNumber(bet: CasinoBet, win: Boolean, random: RandomSource): CasinoRoundResult {
        val selection = bet.selection.coerceIn(1, 10)
        val drawn = if (win) {
            selection
        } else {
            val others = (1..10).filter { it != selection }
            others[random.nextInt(others.size)]
        }
        return CasinoRoundResult(
            win = win,
            net = if (win) 8.0 else -1.0,
            headline = "开出 $drawn",
            detail = "选择了 $selection，${if (win) "命中 +8" else "未中 −1"}",
            tokens = listOf(drawn.toString())
        )
    }

    private fun formatUnits(value: Double): String =
        if (value == value.toLong().toDouble()) value.toLong().toString() else "%.2f".format(value)
}
