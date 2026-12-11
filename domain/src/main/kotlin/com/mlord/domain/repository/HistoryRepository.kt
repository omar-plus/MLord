package com.mlord.domain.repository

import com.mlord.domain.model.HistoryEntry
import kotlinx.coroutines.flow.Flow

interface HistoryRepository {
    fun observeHistory(): Flow<List<HistoryEntry>>
    suspend fun remove(entryId: String)
    suspend fun restore(entry: HistoryEntry, index: Int)
    suspend fun clear()
    suspend fun recordOpen(mangaId: String)
}
