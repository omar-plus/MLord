package com.mlord.data.settings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import com.mlord.domain.model.AppLanguage
import com.mlord.domain.model.AppSettings
import com.mlord.domain.model.FontScale
import com.mlord.domain.model.ReaderBackground
import com.mlord.domain.model.ReadingDirection
import com.mlord.domain.model.ThemeMode
import com.mlord.domain.repository.SettingsRepository
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map

@Singleton
class DataStoreSettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>,
) : SettingsRepository {

    override val settings: Flow<AppSettings> = dataStore.data
        .catch { error ->
            if (error is IOException) emit(emptyPreferences()) else throw error
        }
        .map { preferences -> preferences.toAppSettings() }

    override suspend fun setThemeMode(mode: ThemeMode) = put(Keys.THEME, mode.name)

    override suspend fun setLanguage(language: AppLanguage) = put(Keys.LANGUAGE, language.name)

    override suspend fun setFontScale(scale: FontScale) = put(Keys.FONT_SCALE, scale.name)

    override suspend fun setReadingDirection(direction: ReadingDirection) =
        put(Keys.READING_DIRECTION, direction.name)

    override suspend fun setKeepScreenOn(enabled: Boolean) {
        dataStore.edit { it[Keys.KEEP_SCREEN_ON] = enabled }
    }

    override suspend fun setReaderBackground(background: ReaderBackground) =
        put(Keys.READER_BACKGROUND, background.name)

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        dataStore.edit { it[Keys.NOTIFICATIONS] = enabled }
    }

    private suspend fun put(key: Preferences.Key<String>, value: String) {
        dataStore.edit { preferences -> preferences[key] = value }
    }
}

private object Keys {
    val THEME = stringPreferencesKey("theme_mode")
    val LANGUAGE = stringPreferencesKey("app_language")
    val FONT_SCALE = stringPreferencesKey("font_scale")
    val READING_DIRECTION = stringPreferencesKey("reading_direction")
    val KEEP_SCREEN_ON = booleanPreferencesKey("keep_screen_on")
    val READER_BACKGROUND = stringPreferencesKey("reader_background")
    val NOTIFICATIONS = booleanPreferencesKey("notifications_enabled")
}

private fun Preferences.toAppSettings(): AppSettings {
    val defaults = AppSettings()
    return AppSettings(
        themeMode = valueOfOrNull<ThemeMode>(this[Keys.THEME]) ?: defaults.themeMode,
        language = valueOfOrNull<AppLanguage>(this[Keys.LANGUAGE]) ?: defaults.language,
        fontScale = valueOfOrNull<FontScale>(this[Keys.FONT_SCALE]) ?: defaults.fontScale,
        readingDirection = valueOfOrNull<ReadingDirection>(this[Keys.READING_DIRECTION])
            ?: defaults.readingDirection,
        keepScreenOn = this[Keys.KEEP_SCREEN_ON] ?: defaults.keepScreenOn,
        readerBackground = valueOfOrNull<ReaderBackground>(this[Keys.READER_BACKGROUND])
            ?: defaults.readerBackground,
        notificationsEnabled = this[Keys.NOTIFICATIONS] ?: defaults.notificationsEnabled,
    )
}

private inline fun <reified T : Enum<T>> valueOfOrNull(name: String?): T? =
    name?.let { raw -> runCatching { enumValueOf<T>(raw) }.getOrNull() }
