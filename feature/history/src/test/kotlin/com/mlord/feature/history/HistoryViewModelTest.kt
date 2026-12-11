package com.mlord.feature.history

import com.mlord.data.fake.FakeDataSource
import com.mlord.data.repository.InMemoryHistoryRepository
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class HistoryViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun deleteThenUndoRestoresEntry() = runTest(dispatcher.scheduler) {
        val repository = InMemoryHistoryRepository(FakeDataSource { 1_750_000_000_000L })
        val viewModel = HistoryViewModel(repository)
        val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.totalCount > 0)
        val entry = viewModel.uiState.value.groups.first().entries.first()
        val index = viewModel.uiState.value.groups.flatMap { it.entries }.indexOfFirst { it.id == entry.id }

        viewModel.delete(entry)
        advanceUntilIdle()
        assertFalse(
            viewModel.uiState.value.groups.flatMap { it.entries }.any { it.id == entry.id },
        )

        viewModel.undoDelete(entry, index)
        advanceUntilIdle()
        assertTrue(
            viewModel.uiState.value.groups.flatMap { it.entries }.any { it.id == entry.id },
        )
        collector.cancel()
    }

    @Test
    fun queryFiltersByTitle() = runTest(dispatcher.scheduler) {
        val repository = InMemoryHistoryRepository(FakeDataSource { 1_750_000_000_000L })
        val viewModel = HistoryViewModel(repository)
        val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        advanceUntilIdle()

        viewModel.onQueryChange("ظل الرياح")
        advanceUntilIdle()

        val entries = viewModel.uiState.value.groups.flatMap { it.entries }
        assertTrue(entries.isNotEmpty())
        assertTrue(entries.all { it.manga.title.contains("ظل الرياح") })
        collector.cancel()
    }
}
