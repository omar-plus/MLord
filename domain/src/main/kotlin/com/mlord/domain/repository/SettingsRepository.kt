package com.mlord.domain.repository

import com.mlord.domain.model.AppLanguage
import com.mlord.domain.model.AppSettings
import com.mlord.domain.model.FontScale
import com.mlord.domain.model.ReaderBackground
import com.mlord.domain.model.ReadingDirection
import com.mlord.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    val settings: Flow<AppSettings>

    suspend fun setThemeMode(mode: ThemeMode)
    suspend fun setLanguage(language: AppLanguage)
    suspend fun setFontScale(scale: FontScale)
    suspend fun setReadingDirection(direction: ReadingDirection)
    suspend fun setKeepScreenOn(enabled: Boolean)
    suspend fun setReaderBackground(background: ReaderBackground)
    suspend fun setNotificationsEnabled(enabled: Boolean)
}
