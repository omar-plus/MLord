package com.mlord.domain.util

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

enum class DayBucket {
    TODAY,
    YESTERDAY,
    EARLIER,
}

object DayBuckets {
    fun of(timestamp: Long, now: Long, zone: ZoneId = ZoneId.systemDefault()): DayBucket {
        val date = Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
        val today = Instant.ofEpochMilli(now).atZone(zone).toLocalDate()
        return when {
            date == today -> DayBucket.TODAY
            date == today.minusDays(1) -> DayBucket.YESTERDAY
            else -> DayBucket.EARLIER
        }
    }

    fun dateOf(timestamp: Long, zone: ZoneId = ZoneId.systemDefault()): LocalDate =
        Instant.ofEpochMilli(timestamp).atZone(zone).toLocalDate()
}
