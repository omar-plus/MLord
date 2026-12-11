package com.mlord.feature.feed

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mlord.domain.model.FeedItem
import com.mlord.domain.repository.FeedRepository
import com.mlord.domain.repository.MangaRepository
import com.mlord.domain.util.DayBucket
import com.mlord.domain.util.DayBuckets
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FeedGroup(
    val bucket: DayBucket,
    val items: List<FeedItem>,
)

data class FeedUiState(
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val groups: List<FeedGroup> = emptyList(),
    val libraryCount: Int = 0,
)

@HiltViewModel
class FeedViewModel @Inject constructor(
    private val feedRepository: FeedRepository,
    mangaRepository: MangaRepository,
) : ViewModel() {

    private val refreshing = MutableStateFlow(false)

    val uiState: StateFlow<FeedUiState> = combine(
        feedRepository.observeFeed(),
        mangaRepository.observeLibrary(),
        refreshing,
    ) { feed, library, isRefreshing ->
        val now = System.currentTimeMillis()
        val groups = feed
            .groupBy { DayBuckets.of(it.publishedAt, now) }
            .toList()
            .sortedBy { (bucket, _) -> bucket.ordinal }
            .map { (bucket, items) ->
                FeedGroup(bucket, items.sortedByDescending { it.publishedAt })
            }
        FeedUiState(
            isLoading = false,
            isRefreshing = isRefreshing,
            groups = groups,
            libraryCount = library.size,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FeedUiState(),
    )

    fun refresh() {
        if (refreshing.value) return
        viewModelScope.launch {
            refreshing.value = true
            try {
                feedRepository.refresh()
            } finally {
                refreshing.value = false
            }
        }
    }
}
