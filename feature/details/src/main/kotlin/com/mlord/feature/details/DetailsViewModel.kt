package com.mlord.feature.details

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mlord.domain.model.Chapter
import com.mlord.domain.model.Manga
import com.mlord.domain.repository.HistoryRepository
import com.mlord.domain.repository.MangaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DetailsUiState(
    val isLoading: Boolean = true,
    val manga: Manga? = null,
    val chapters: List<Chapter> = emptyList(),
    val descending: Boolean = true,
)

@HiltViewModel
class DetailsViewModel @Inject constructor(
    private val mangaRepository: MangaRepository,
    private val historyRepository: HistoryRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val mangaId: String = savedStateHandle.get<String>("mangaId").orEmpty()
    private val descending = MutableStateFlow(true)

    init {
        if (mangaId.isNotEmpty()) {
            viewModelScope.launch { historyRepository.recordOpen(mangaId) }
        }
    }

    val uiState: StateFlow<DetailsUiState> =
        combine(
            mangaRepository.observeManga(mangaId),
            mangaRepository.observeChapters(mangaId),
            descending,
        ) { manga, chapters, isDescending ->
            DetailsUiState(
                isLoading = false,
                manga = manga,
                chapters = if (isDescending) {
                    chapters.sortedByDescending { it.number.order }
                } else {
                    chapters.sortedBy { it.number.order }
                },
                descending = isDescending,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailsUiState(),
        )

    fun toggleLibrary() {
        val manga = uiState.value.manga ?: return
        viewModelScope.launch {
            if (manga.inLibrary) {
                mangaRepository.removeFromLibrary(manga.id)
            } else {
                mangaRepository.addToLibrary(manga.id)
            }
        }
    }

    fun toggleOrder() {
        descending.value = !descending.value
    }

    fun markRead(chapter: Chapter) {
        viewModelScope.launch { mangaRepository.markChapterRead(mangaId, chapter.id) }
    }
}
