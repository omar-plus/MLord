package com.mlord.feature.library

import com.mlord.data.fake.FakeDataSource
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
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class LibraryViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun showsLibraryAndSortsByUnread() = runTest(dispatcher.scheduler) {
        val repository = InMemoryMangaRepository(FakeDataSource { 1_750_000_000_000L })
        val viewModel = LibraryViewModel(repository)
        val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.totalCount > 0)
        assertTrue(viewModel.uiState.value.items.all { it.inLibrary })

        viewModel.setSort(LibrarySort.UNREAD)
        advanceUntilIdle()
        val unread = viewModel.uiState.value.items.map { it.unreadChapters }
        assertEquals(unread.sortedDescending(), unread)

        viewModel.toggleViewMode()
        advanceUntilIdle()
        assertEquals(LibraryViewMode.LIST, viewModel.uiState.value.viewMode)
        collector.cancel()
    }

    @Test
    fun searchFiltersWithinLibrary() = runTest(dispatcher.scheduler) {
        val repository = InMemoryMangaRepository(FakeDataSource { 1_750_000_000_000L })
        val viewModel = LibraryViewModel(repository)
        val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        advanceUntilIdle()

        viewModel.onQueryChange("نصل الفجر")
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.items.isNotEmpty())
        assertTrue(viewModel.uiState.value.items.all { it.title.contains("نصل الفجر") })
        collector.cancel()
    }
}
