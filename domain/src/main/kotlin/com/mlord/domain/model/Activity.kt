package com.mlord.domain.model

data class HistoryEntry(
    val id: String,
    val manga: Manga,
    val chapterNumber: ChapterNumber,
    val openedAt: Long,
)

data class FeedItem(
    val manga: Manga,
    val chapterNumber: ChapterNumber,
    val publishedAt: Long,
    val isRead: Boolean,
)
