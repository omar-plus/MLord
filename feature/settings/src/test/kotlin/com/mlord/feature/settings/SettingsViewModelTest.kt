package com.mlord.feature.settings

import com.mlord.domain.model.AppLanguage
import com.mlord.domain.model.AppSettings
import com.mlord.domain.model.FontScale
import com.mlord.domain.model.ReaderBackground
import com.mlord.domain.model.ReadingDirection
import com.mlord.domain.model.ThemeMode
import com.mlord.domain.repository.SettingsRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private class FakeSettingsRepository : SettingsRepository {
        val state = MutableStateFlow(AppSettings())
        override val settings: Flow<AppSettings> = state

        override suspend fun setThemeMode(mode: ThemeMode) {
            state.value = state.value.copy(themeMode = mode)
        }

        override suspend fun setLanguage(language: AppLanguage) {
            state.value = state.value.copy(language = language)
        }

        override suspend fun setFontScale(scale: FontScale) {
            state.value = state.value.copy(fontScale = scale)
        }

        override suspend fun setReadingDirection(direction: ReadingDirection) {
            state.value = state.value.copy(readingDirection = direction)
        }

        override suspend fun setKeepScreenOn(enabled: Boolean) {
            state.value = state.value.copy(keepScreenOn = enabled)
        }

        override suspend fun setReaderBackground(background: ReaderBackground) {
            state.value = state.value.copy(readerBackground = background)
        }

        override suspend fun setNotificationsEnabled(enabled: Boolean) {
            state.value = state.value.copy(notificationsEnabled = enabled)
        }
    }

    @Test
    fun updatesAreVisibleImmediately() = runTest(dispatcher.scheduler) {
        val repository = FakeSettingsRepository()
        val viewModel = SettingsViewModel(repository)
        val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        advanceUntilIdle()

        viewModel.setThemeMode(ThemeMode.BLACK)
        viewModel.setFontScale(FontScale.EXTRA_LARGE)
        viewModel.setNotificationsEnabled(false)
        advanceUntilIdle()

        assertEquals(ThemeMode.BLACK, viewModel.uiState.value.themeMode)
        assertEquals(FontScale.EXTRA_LARGE, viewModel.uiState.value.fontScale)
        assertEquals(false, viewModel.uiState.value.notificationsEnabled)
        collector.cancel()
    }
}
