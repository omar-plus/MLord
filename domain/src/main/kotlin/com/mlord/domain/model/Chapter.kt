package com.mlord.domain.model

/**
 * A chapter number. It supports whole numbers, fractions (for example 12.5)
 * and special chapters (for example "Extra" or "Side story").
 */
sealed interface ChapterNumber {
    val label: String
    val order: Double

    data class Decimal(val value: Double) : ChapterNumber {
        override val label: String
            get() = if (value % 1.0 == 0.0) value.toInt().toString() else value.toString()

        override val order: Double
            get() = value
    }

    data class Special(val name: String, val position: Double) : ChapterNumber {
        override val label: String
            get() = name

        override val order: Double
            get() = position
    }
}

data class Chapter(
    val id: String,
    val mangaId: String,
    val number: ChapterNumber,
    val releasedAt: Long,
    val pageCount: Int = 18,
    val isRead: Boolean = false,
)
