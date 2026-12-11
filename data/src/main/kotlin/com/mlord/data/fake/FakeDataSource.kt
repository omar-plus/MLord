package com.mlord.data.fake

import com.mlord.domain.model.Chapter
import com.mlord.domain.model.Manga
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * Single in-memory store for the demo phase. It is the only place that holds
 * mutable demo state, so every repository sees the same library and read state.
 */
@Singleton
class FakeDataSource @Inject constructor(
    now: () -> Long = System::currentTimeMillis,
) {
    private val startedAt = now()

    val catalog: List<Manga> = FakeCatalog.mangas
    val chaptersByManga: Map<String, List<Chapter>> = FakeCatalog.chapters(startedAt)
    val initialHistory = FakeCatalog.historySeed(startedAt)

    val libraryIds = MutableStateFlow(FakeCatalog.librarySeedIds)
    val readChapterIds = MutableStateFlow(FakeCatalog.initialReadChapterIds())
    val recentSearches = MutableStateFlow<List<String>>(emptyList())
    val history = MutableStateFlow(initialHistory)
    val refreshTick = MutableStateFlow(0)

    fun mangaSnapshot(id: String): Manga? = catalog.firstOrNull { it.id == id }?.let { manga ->
        val chapters = chaptersByManga[id].orEmpty()
        manga.copy(
            inLibrary = id in libraryIds.value,
            unreadChapters = chapters.count { chapter -> chapter.id !in readChapterIds.value },
        )
    }
}
