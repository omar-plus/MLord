package com.mlord.feature.details

import androidx.lifecycle.SavedStateHandle
import com.mlord.data.fake.FakeDataSource
import com.mlord.data.repository.InMemoryHistoryRepository
import com.mlord.data.repository.InMemoryMangaRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetailsViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    private fun viewModel(source: FakeDataSource): DetailsViewModel {
        val mangaRepository = InMemoryMangaRepository(source)
        return DetailsViewModel(
            mangaRepository = mangaRepository,
            historyRepository = InMemoryHistoryRepository(source),
            savedStateHandle = SavedStateHandle(mapOf("mangaId" to "ash-sky")),
        )
    }

    @Test
    fun loadsMangaAndTogglesLibrary() = runTest(dispatcher.scheduler) {
        val source = FakeDataSource { 1_750_000_000_000L }
        val viewModel = viewModel(source)
        val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        advanceUntilIdle()

        val manga = viewModel.uiState.value.manga
        assertNotNull(manga)
        assertTrue(viewModel.uiState.value.chapters.isNotEmpty())
        assertFalse(manga!!.inLibrary)

        viewModel.toggleLibrary()
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.manga?.inLibrary == true)

        viewModel.toggleLibrary()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.manga?.inLibrary == true)
        collector.cancel()
    }

    @Test
    fun orderCanBeReversed() = runTest(dispatcher.scheduler) {
        val source = FakeDataSource { 1_750_000_000_000L }
        val viewModel = viewModel(source)
        val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.descending)
        viewModel.toggleOrder()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.descending)
        collector.cancel()
    }
}
