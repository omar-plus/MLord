package com.mlord.data

import com.mlord.data.fake.FakeDataSource
import com.mlord.data.repository.FakeFeedRepository
import com.mlord.data.repository.InMemoryHistoryRepository
import com.mlord.data.repository.InMemoryMangaRepository
import com.mlord.domain.model.ChapterNumber
import com.mlord.domain.model.HistoryEntry
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

private const val NOW = 1_750_000_000_000L

class FakeRepositoriesTest {

    private fun source() = FakeDataSource { NOW }

    @Test
    fun libraryAddsAndRemovesManga() = runTest {
        val source = source()
        val repository = InMemoryMangaRepository(source)

        assertFalse(repository.observeLibrary().first().any { it.id == "ash-sky" })

        repository.addToLibrary("ash-sky")
        assertTrue(repository.observeLibrary().first().any { it.id == "ash-sky" })

        repository.removeFromLibrary("ash-sky")
        assertFalse(repository.observeLibrary().first().any { it.id == "ash-sky" })
    }

    @Test
    fun recentSearchesAreUniqueAndCapped() = runTest {
        val repository = InMemoryMangaRepository(source())

        repository.addRecentSearch("ظل")
        repository.addRecentSearch("ظل")
        repository.addRecentSearch("نصل")

        assertEquals(listOf("نصل", "ظل"), repository.observeRecentSearches().first())

        repository.clearRecentSearches()
        assertTrue(repository.observeRecentSearches().first().isEmpty())
    }

    @Test
    fun readingAChapterLowersUnreadCount() = runTest {
        val repository = InMemoryMangaRepository(source())
        val before = repository.observeManga("dawn-blade").first()?.unreadChapters ?: 0
        val chapter = repository.observeChapters("dawn-blade").first().first { !it.isRead }

        repository.markChapterRead("dawn-blade", chapter.id)

        val after = repository.observeManga("dawn-blade").first()
        assertEquals(before - 1, after?.unreadChapters)
    }

    @Test
    fun historyRemoveRestoreAndClear() = runTest {
        val repository = InMemoryHistoryRepository(source())
        val initial = repository.observeHistory().first()
        assertTrue(initial.isNotEmpty())

        val entry = initial.first()
        repository.remove(entry.id)
        assertFalse(repository.observeHistory().first().any { it.id == entry.id })

        repository.restore(entry, 0)
        assertTrue(repository.observeHistory().first().any { it.id == entry.id })

        repository.clear()
        assertTrue(repository.observeHistory().first().isEmpty())
    }

    @Test
    fun feedContainsOnlyLibraryManga() = runTest {
        val source = source()
        val mangaRepository = InMemoryMangaRepository(source)
        val feedRepository = FakeFeedRepository(source)

        val libraryIds = mangaRepository.observeLibrary().first().map { it.id }.toSet()
        val feed = feedRepository.observeFeed().first()

        assertTrue(feed.isNotEmpty())
        assertTrue(feed.all { it.manga.id in libraryIds })

        libraryIds.forEach { mangaRepository.removeFromLibrary(it) }
        assertTrue(feedRepository.observeFeed().first().isEmpty())
    }

    @Test
    fun specialChapterNumbersKeepTheirLabel() {
        val special = ChapterNumber.Special("Extra", 25.5)
        assertEquals("Extra", special.label)
        assertEquals(25.5, special.order, 0.0)

        val decimal = ChapterNumber.Decimal(12.5)
        assertEquals("12.5", decimal.label)
    }
}
