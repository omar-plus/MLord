package com.mlord.data.repository

import com.mlord.data.fake.FakeDataSource
import com.mlord.domain.model.Chapter
import com.mlord.domain.model.Manga
import com.mlord.domain.repository.MangaRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map

@Singleton
class InMemoryMangaRepository @Inject constructor(
    private val source: FakeDataSource,
) : MangaRepository {

    private fun snapshots(library: Set<String>, read: Set<String>): List<Manga> =
        source.catalog.map { manga ->
            val chapters = source.chaptersByManga[manga.id].orEmpty()
            manga.copy(
                inLibrary = manga.id in library,
                unreadChapters = chapters.count { it.id !in read },
            )
        }

    override fun observeAll(): Flow<List<Manga>> =
        combine(source.libraryIds, source.readChapterIds) { library, read -> snapshots(library, read) }
            .distinctUntilChanged()

    override fun observeLibrary(): Flow<List<Manga>> =
        observeAll().map { list -> list.filter { it.inLibrary } }

    override fun observeManga(id: String): Flow<Manga?> =
        observeAll().map { list -> list.firstOrNull { it.id == id } }

    override fun observeChapters(mangaId: String): Flow<List<Chapter>> =
        source.readChapterIds
            .map { read ->
                source.chaptersByManga[mangaId].orEmpty()
                    .map { chapter -> chapter.copy(isRead = chapter.id in read) }
                    .sortedBy { it.number.order }
            }
            .distinctUntilChanged()

    override fun observeRecentSearches(): Flow<List<String>> = source.recentSearches

    override suspend fun addRecentSearch(query: String) {
        val clean = query.trim()
        if (clean.isEmpty()) return
        source.recentSearches.value =
            (listOf(clean) + source.recentSearches.value.filterNot { it.equals(clean, ignoreCase = true) })
                .take(8)
    }

    override suspend fun clearRecentSearches() {
        source.recentSearches.value = emptyList()
    }

    override suspend fun addToLibrary(mangaId: String) {
        source.libraryIds.value = source.libraryIds.value + mangaId
    }

    override suspend fun removeFromLibrary(mangaId: String) {
        source.libraryIds.value = source.libraryIds.value - mangaId
    }

    override suspend fun markChapterRead(mangaId: String, chapterId: String) {
        source.readChapterIds.value = source.readChapterIds.value + chapterId
    }
}
