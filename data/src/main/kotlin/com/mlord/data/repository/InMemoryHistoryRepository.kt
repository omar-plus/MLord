package com.mlord.data.repository

import com.mlord.data.fake.FakeDataSource
import com.mlord.domain.model.ChapterNumber
import com.mlord.domain.model.HistoryEntry
import com.mlord.domain.repository.HistoryRepository
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

@Singleton
class InMemoryHistoryRepository @Inject constructor(
    private val source: FakeDataSource,
) : HistoryRepository {

    override fun observeHistory(): Flow<List<HistoryEntry>> =
        source.history.map { entries -> entries.sortedByDescending { it.openedAt } }

    override suspend fun remove(entryId: String) {
        source.history.value = source.history.value.filterNot { it.id == entryId }
    }

    override suspend fun restore(entry: HistoryEntry, index: Int) {
        val entries = source.history.value.toMutableList()
        if (entries.any { it.id == entry.id }) return
        entries.add(index.coerceIn(0, entries.size), entry)
        source.history.value = entries
    }

    override suspend fun clear() {
        source.history.value = emptyList()
    }

    override suspend fun recordOpen(mangaId: String) {
        val manga = source.mangaSnapshot(mangaId) ?: return
        val chapter = source.chaptersByManga[mangaId].orEmpty().lastOrNull()?.number
            ?: ChapterNumber.Decimal(1.0)
        val existing = source.history.value.firstOrNull { it.manga.id == mangaId }
        val entry = HistoryEntry(
            id = existing?.id ?: "history-$mangaId",
            manga = manga,
            chapterNumber = chapter,
            openedAt = System.currentTimeMillis(),
        )
        source.history.value =
            listOf(entry) + source.history.value.filterNot { it.manga.id == mangaId }
    }
}
