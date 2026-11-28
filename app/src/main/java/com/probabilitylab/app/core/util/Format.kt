package com.probabilitylab.app.core.util

import java.util.Locale
import kotlin.math.abs

object Format {
    fun int(value: Int): String = String.format(Locale.US, "%,d", value)
    fun long(value: Long): String = String.format(Locale.US, "%,d", value)

    fun percent(fraction: Double, digits: Int = 2): String =
        String.format(Locale.US, "%.${digits}f%%", fraction * 100.0)

    fun fraction(fraction: Double, digits: Int = 4): String =
        String.format(Locale.US, "%.${digits}f", fraction)

    fun decimal(value: Double, digits: Int = 2): String =
        String.format(Locale.US, "%.${digits}f", value)

    fun signedDecimal(value: Double, digits: Int = 2): String =
        String.format(Locale.US, "%+.${digits}f", value)

    /** Difference in percentage points, e.g. +1.24pp. */
    fun signedPoints(diff: Double, digits: Int = 2): String =
        String.format(Locale.US, "%+.${digits}f pp", diff * 100.0)

    fun compact(value: Int): String = when {
        abs(value) < 1_000 -> value.toString()
        abs(value) < 1_000_000 -> String.format(Locale.US, "%.1fK", value / 1_000.0)
        else -> String.format(Locale.US, "%.2fM", value / 1_000_000.0)
    }

    fun relativeError(theoretical: Double, observed: Double): Double =
        if (theoretical <= 0.0) 0.0 else (observed - theoretical) / theoretical
}
