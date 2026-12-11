package com.mlord.domain.repository

import com.mlord.domain.model.Chapter
import com.mlord.domain.model.Manga
import kotlinx.coroutines.flow.Flow

interface MangaRepository {
    fun observeAll(): Flow<List<Manga>>
    fun observeLibrary(): Flow<List<Manga>>
    fun observeManga(id: String): Flow<Manga?>
    fun observeChapters(mangaId: String): Flow<List<Chapter>>

    fun observeRecentSearches(): Flow<List<String>>
    suspend fun addRecentSearch(query: String)
    suspend fun clearRecentSearches()

    suspend fun addToLibrary(mangaId: String)
    suspend fun removeFromLibrary(mangaId: String)
    suspend fun markChapterRead(mangaId: String, chapterId: String)
}
