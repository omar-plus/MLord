package com.mlord.feature.library

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mlord.domain.model.Manga
import com.mlord.domain.repository.MangaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

enum class LibraryViewMode { GRID, LIST }

enum class LibrarySort { RECENT, UNREAD, TITLE }

data class LibraryUiState(
    val query: String = "",
    val viewMode: LibraryViewMode = LibraryViewMode.GRID,
    val sort: LibrarySort = LibrarySort.RECENT,
    val isLoading: Boolean = true,
    val items: List<Manga> = emptyList(),
    val totalCount: Int = 0,
) {
    val hasResults: Boolean get() = items.isNotEmpty()
}

@HiltViewModel
class LibraryViewModel @Inject constructor(
    repository: MangaRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val viewMode = MutableStateFlow(LibraryViewMode.GRID)
    private val sort = MutableStateFlow(LibrarySort.RECENT)

    val uiState: StateFlow<LibraryUiState> =
        combine(repository.observeLibrary(), query, viewMode, sort) { library, text, mode, order ->
            val filtered = if (text.isBlank()) {
                library
            } else {
                library.filter { manga ->
                    manga.title.contains(text, ignoreCase = true) ||
                        manga.author.contains(text, ignoreCase = true)
                }
            }
            val sorted = when (order) {
                LibrarySort.RECENT -> filtered
                LibrarySort.UNREAD -> filtered.sortedWith(
                    compareByDescending<Manga> { it.unreadChapters }.thenBy { it.title },
                )
                LibrarySort.TITLE -> filtered.sortedBy { it.title }
            }
            LibraryUiState(
                query = text,
                viewMode = mode,
                sort = order,
                isLoading = false,
                items = sorted,
                totalCount = library.size,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LibraryUiState(),
        )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun toggleViewMode() {
        viewMode.value = if (viewMode.value == LibraryViewMode.GRID) {
            LibraryViewMode.LIST
        } else {
            LibraryViewMode.GRID
        }
    }

    fun setSort(value: LibrarySort) {
        sort.value = value
    }
}
