package com.mlord.feature.feed

import com.mlord.data.fake.FakeDataSource
import com.mlord.data.repository.FakeFeedRepository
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
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class FeedViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun feedShowsLibraryItemsAndRefreshFinishes() = runTest(dispatcher.scheduler) {
        val source = FakeDataSource { 1_750_000_000_000L }
        val mangaRepository = InMemoryMangaRepository(source)
        val viewModel = FeedViewModel(FakeFeedRepository(source), mangaRepository)
        val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        advanceUntilIdle()

        assertTrue(viewModel.uiState.value.libraryCount > 0)
        val items = viewModel.uiState.value.groups.flatMap { it.items }
        assertTrue(items.isNotEmpty())

        viewModel.refresh()
        advanceUntilIdle()
        assertFalse(viewModel.uiState.value.isRefreshing)
        collector.cancel()
    }
}
