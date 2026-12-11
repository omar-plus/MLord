package com.mlord.feature.search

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
import kotlinx.coroutines.launch

data class SearchUiState(
    val query: String = "",
    val recents: List<String> = emptyList(),
    val results: List<Manga> = emptyList(),
    val isLoading: Boolean = true,
) {
    val hasQuery: Boolean get() = query.isNotBlank()
}

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val repository: MangaRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")

    val uiState: StateFlow<SearchUiState> = combine(
        repository.observeAll(),
        query,
        repository.observeRecentSearches(),
    ) { catalog, text, recents ->
        val results = if (text.isBlank()) {
            emptyList()
        } else {
            catalog.filter { manga ->
                manga.title.contains(text, ignoreCase = true) ||
                    manga.author.contains(text, ignoreCase = true) ||
                    manga.description.contains(text, ignoreCase = true)
            }
        }
        SearchUiState(
            query = text,
            recents = recents,
            results = results,
            isLoading = false,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SearchUiState(),
    )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun selectRecent(value: String) {
        query.value = value
        saveSearch(value)
    }

    fun saveSearch(value: String) {
        viewModelScope.launch { repository.addRecentSearch(value) }
    }

    fun clearRecents() {
        viewModelScope.launch { repository.clearRecentSearches() }
    }
}
