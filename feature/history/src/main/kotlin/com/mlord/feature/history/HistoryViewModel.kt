package com.mlord.feature.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mlord.domain.model.HistoryEntry
import com.mlord.domain.repository.HistoryRepository
import com.mlord.domain.util.DayBucket
import com.mlord.domain.util.DayBuckets
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class HistoryGroup(
    val bucket: DayBucket,
    val entries: List<HistoryEntry>,
)

data class HistoryUiState(
    val query: String = "",
    val isLoading: Boolean = true,
    val groups: List<HistoryGroup> = emptyList(),
    val totalCount: Int = 0,
) {
    val hasResults: Boolean get() = groups.isNotEmpty()
}

sealed interface HistoryEvent {
    data class Deleted(val entry: HistoryEntry, val index: Int) : HistoryEvent
}

@HiltViewModel
class HistoryViewModel @Inject constructor(
    private val repository: HistoryRepository,
) : ViewModel() {

    private val query = MutableStateFlow("")
    private val _events = MutableSharedFlow<HistoryEvent>(extraBufferCapacity = 4)
    val events = _events.asSharedFlow()

    val uiState: StateFlow<HistoryUiState> =
        combine(repository.observeHistory(), query) { history, text ->
            val now = System.currentTimeMillis()
            val filtered = if (text.isBlank()) {
                history
            } else {
                history.filter { entry ->
                    entry.manga.title.contains(text, ignoreCase = true) ||
                        entry.manga.author.contains(text, ignoreCase = true)
                }
            }
            val groups = filtered
                .groupBy { DayBuckets.of(it.openedAt, now) }
                .toList()
                .sortedBy { (bucket, _) -> bucket.ordinal }
                .map { (bucket, entries) ->
                    HistoryGroup(bucket, entries.sortedByDescending { it.openedAt })
                }
            HistoryUiState(
                query = text,
                isLoading = false,
                groups = groups,
                totalCount = history.size,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HistoryUiState(),
        )

    fun onQueryChange(value: String) {
        query.value = value
    }

    fun delete(entry: HistoryEntry) {
        val index = uiState.value.groups
            .flatMap { it.entries }
            .indexOfFirst { it.id == entry.id }
            .coerceAtLeast(0)
        viewModelScope.launch {
            repository.remove(entry.id)
            _events.emit(HistoryEvent.Deleted(entry, index))
        }
    }

    fun undoDelete(entry: HistoryEntry, index: Int) {
        viewModelScope.launch { repository.restore(entry, index) }
    }

    fun clearAll() {
        viewModelScope.launch { repository.clear() }
    }
}
