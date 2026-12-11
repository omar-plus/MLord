package com.mlord.domain.repository

import com.mlord.domain.model.FeedItem
import kotlinx.coroutines.flow.Flow

interface FeedRepository {
    fun observeFeed(): Flow<List<FeedItem>>
    suspend fun refresh()
}
