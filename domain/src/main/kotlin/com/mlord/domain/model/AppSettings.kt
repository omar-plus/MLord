package com.mlord.domain.model

enum class ThemeMode {
    SYSTEM,
    LIGHT,
    DARK,
    BLACK,
}

enum class AppLanguage(val tag: String) {
    ARABIC("ar"),
    ENGLISH("en"),
}

enum class FontScale(val multiplier: Float) {
    SMALL(0.88f),
    NORMAL(1f),
    LARGE(1.14f),
    EXTRA_LARGE(1.30f),
}

enum class ReadingDirection {
    RTL,
    LTR,
}

enum class ReaderBackground {
    PAPER,
    SEPIA,
    DARK,
    BLACK,
}

data class AppSettings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val language: AppLanguage = AppLanguage.ARABIC,
    val fontScale: FontScale = FontScale.NORMAL,
    val readingDirection: ReadingDirection = ReadingDirection.RTL,
    val keepScreenOn: Boolean = false,
    val readerBackground: ReaderBackground = ReaderBackground.PAPER,
    val notificationsEnabled: Boolean = true,
)
