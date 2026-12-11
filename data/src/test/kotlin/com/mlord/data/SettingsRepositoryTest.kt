package com.mlord.data

import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import com.mlord.data.settings.DataStoreSettingsRepository
import com.mlord.domain.model.AppLanguage
import com.mlord.domain.model.FontScale
import com.mlord.domain.model.ThemeMode
import java.io.File
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class SettingsRepositoryTest {

    @Test
    fun settingsAreStoredAndReadBack() = runTest {
        val file = File(
            System.getProperty("java.io.tmpdir"),
            "mlord-settings-${System.nanoTime()}.preferences_pb",
        )
        val scope = CoroutineScope(Dispatchers.IO + SupervisorJob())
        val dataStore = PreferenceDataStoreFactory.create(scope = scope) { file }
        val repository = DataStoreSettingsRepository(dataStore)

        val defaults = repository.settings.first()
        assertEquals(AppLanguage.ARABIC, defaults.language)

        repository.setThemeMode(ThemeMode.BLACK)
        repository.setLanguage(AppLanguage.ENGLISH)
        repository.setFontScale(FontScale.LARGE)
        repository.setNotificationsEnabled(false)
        repository.setKeepScreenOn(true)

        val updated = repository.settings.first()
        assertEquals(ThemeMode.BLACK, updated.themeMode)
        assertEquals(AppLanguage.ENGLISH, updated.language)
        assertEquals(FontScale.LARGE, updated.fontScale)
        assertEquals(false, updated.notificationsEnabled)
        assertTrue(updated.keepScreenOn)
        assertTrue(file.exists())
    }
}
