package com.mlord.core.common

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Small formatting helpers. All output follows the given locale, so the
 * same screen can render Arabic and English dates without extra branches.
 */
object DateFormats {

    fun shortDate(epochMillis: Long, locale: Locale): String =
        format(epochMillis, locale, "d MMM")

    fun fullDate(epochMillis: Long, locale: Locale): String =
        format(epochMillis, locale, "d MMMM yyyy")

    fun time(epochMillis: Long, locale: Locale): String =
        format(epochMillis, locale, "HH:mm")

    private fun format(epochMillis: Long, locale: Locale, pattern: String): String {
        val zoned = Instant.ofEpochMilli(epochMillis).atZone(ZoneId.systemDefault())
        return DateTimeFormatter.ofPattern(pattern, locale).format(zoned)
    }
}
