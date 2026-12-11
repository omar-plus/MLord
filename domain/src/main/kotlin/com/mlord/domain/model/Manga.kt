package com.mlord.domain.model

enum class MangaStatus {
    ONGOING,
    COMPLETED,
    HIATUS,
}

enum class Genre {
    ACTION,
    ROMANCE,
    FANTASY,
    ADVENTURE,
    COMEDY,
    DRAMA,
    MYSTERY,
    HORROR,
    SLICE_OF_LIFE,
    SCI_FI,
    SPORTS,
    SUPERNATURAL,
}

/**
 * A manga title. [coverSeed] selects a locally generated demo cover artwork.
 */
data class Manga(
    val id: String,
    val title: String,
    val author: String,
    val description: String,
    val status: MangaStatus,
    val genres: List<Genre>,
    val coverSeed: Int,
    val totalChapters: Int,
    val unreadChapters: Int = 0,
    val inLibrary: Boolean = false,
)
