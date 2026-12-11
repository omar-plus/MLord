package com.mlord.feature.search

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
class SearchViewModelTest {

    private val dispatcher = StandardTestDispatcher()

    @Before
    fun setUp() = Dispatchers.setMain(dispatcher)

    @After
    fun tearDown() = Dispatchers.resetMain()

    @Test
    fun filtersCatalogInstantlyAndSavesRecent() = runTest(dispatcher.scheduler) {
        val repository = InMemoryMangaRepository(FakeDataSource { 1_750_000_000_000L })
        val viewModel = SearchViewModel(repository)
        val collector = launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect { }
        }
        advanceUntilIdle()

        viewModel.onQueryChange("المحيط")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.results.isNotEmpty())
        assertTrue(viewModel.uiState.value.results.all { it.title.contains("المحيط") })

        viewModel.onQueryChange("كلمة غير موجودة")
        advanceUntilIdle()
        assertTrue(viewModel.uiState.value.results.isEmpty())

        viewModel.saveSearch("المحيط")
        advanceUntilIdle()
        assertEquals(listOf("المحيط"), viewModel.uiState.value.recents)
        collector.cancel()
    }
}
