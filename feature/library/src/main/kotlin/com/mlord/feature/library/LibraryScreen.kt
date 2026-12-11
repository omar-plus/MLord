package com.mlord.feature.library

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CollectionsBookmark
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Sort
import androidx.compose.material.icons.outlined.ViewList
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mlord.core.designsystem.component.EmptyState
import com.mlord.core.designsystem.component.MangaCard
import com.mlord.core.designsystem.component.MangaGridPlaceholder
import com.mlord.core.designsystem.component.MangaListRow
import com.mlord.core.designsystem.component.sharedCover
import com.mlord.core.designsystem.theme.MlordSpacing
import com.mlord.domain.model.Manga

@Composable
fun LibraryRoute(
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    onOpenManga: (String) -> Unit,
    onExplore: () -> Unit,
    viewModel: LibraryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LibraryScreen(
        state = state,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
        onQueryChange = viewModel::onQueryChange,
        onToggleView = viewModel::toggleViewMode,
        onSortChange = viewModel::setSort,
        onOpenManga = onOpenManga,
        onExplore = onExplore,
    )
}

@Composable
private fun LibraryScreen(
    state: LibraryUiState,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    onQueryChange: (String) -> Unit,
    onToggleView: () -> Unit,
    onSortChange: (LibrarySort) -> Unit,
    onOpenManga: (String) -> Unit,
    onExplore: () -> Unit,
) {
    var showSortDialog by rememberSaveable { mutableStateOf(false) }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MlordSpacing.lg, vertical = MlordSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.lib_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                )
                if (state.totalCount > 0) {
                    Text(
                        text = stringResource(R.string.lib_count, state.totalCount),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            IconButton(onClick = { showSortDialog = true }) {
                Icon(
                    imageVector = Icons.Outlined.Sort,
                    contentDescription = stringResource(R.string.lib_sort),
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            IconButton(onClick = onToggleView) {
                Icon(
                    imageVector = if (state.viewMode == LibraryViewMode.GRID) {
                        Icons.Outlined.ViewList
                    } else {
                        Icons.Outlined.GridView
                    },
                    contentDescription = if (state.viewMode == LibraryViewMode.GRID) {
                        stringResource(R.string.lib_view_list)
                    } else {
                        stringResource(R.string.lib_view_grid)
                    },
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }

        OutlinedTextField(
            value = state.query,
            onValueChange = onQueryChange,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MlordSpacing.lg),
            placeholder = { Text(stringResource(R.string.lib_search_hint)) },
            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
            singleLine = true,
            shape = RoundedCornerShape(MlordSpacing.md),
        )

        when {
            state.isLoading -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(118.dp),
                    contentPadding = PaddingValues(MlordSpacing.lg),
                    horizontalArrangement = Arrangement.spacedBy(MlordSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(MlordSpacing.md),
                ) {
                    items(6) { MangaGridPlaceholder() }
                }
            }

            state.totalCount == 0 -> {
                EmptyState(
                    icon = Icons.Outlined.CollectionsBookmark,
                    title = stringResource(R.string.lib_empty_title),
                    body = stringResource(R.string.lib_empty_body),
                    actionLabel = stringResource(R.string.lib_empty_action),
                    onAction = onExplore,
                )
            }

            !state.hasResults -> {
                EmptyState(
                    icon = Icons.Outlined.Search,
                    title = stringResource(R.string.lib_no_match_title),
                    body = stringResource(R.string.lib_no_match_body),
                )
            }

            state.viewMode == LibraryViewMode.GRID -> {
                LazyVerticalGrid(
                    columns = GridCells.Adaptive(118.dp),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = MlordSpacing.lg,
                        end = MlordSpacing.lg,
                        top = MlordSpacing.md,
                        bottom = MlordSpacing.xl,
                    ),
                    horizontalArrangement = Arrangement.spacedBy(MlordSpacing.md),
                    verticalArrangement = Arrangement.spacedBy(MlordSpacing.md),
                ) {
                    items(state.items, key = { it.id }) { manga ->
                        MangaCard(
                            manga = manga,
                            unreadLabel = unreadLabel(manga),
                            onClick = { onOpenManga(manga.id) },
                            coverModifier = Modifier.sharedCover(
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = animatedVisibilityScope,
                                key = "cover-${manga.id}",
                            ),
                        )
                    }
                }
            }

            else -> {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(
                        start = MlordSpacing.lg,
                        end = MlordSpacing.lg,
                        top = MlordSpacing.sm,
                        bottom = MlordSpacing.xl,
                    ),
                ) {
                    items(state.items, key = { it.id }) { manga ->
                        MangaListRow(
                            manga = manga,
                            metaText = stringResource(R.string.lib_chapters, manga.totalChapters),
                            unreadLabel = unreadLabel(manga),
                            onClick = { onOpenManga(manga.id) },
                            coverModifier = Modifier.sharedCover(
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = animatedVisibilityScope,
                                key = "cover-${manga.id}",
                            ),
                        )
                    }
                }
            }
        }
    }

    if (showSortDialog) {
        AlertDialog(
            onDismissRequest = { showSortDialog = false },
            title = { Text(stringResource(R.string.lib_sort)) },
            text = {
                Column {
                    SortOption(
                        label = stringResource(R.string.lib_sort_recent),
                        selected = state.sort == LibrarySort.RECENT,
                        onClick = {
                            onSortChange(LibrarySort.RECENT)
                            showSortDialog = false
                        },
                    )
                    SortOption(
                        label = stringResource(R.string.lib_sort_unread),
                        selected = state.sort == LibrarySort.UNREAD,
                        onClick = {
                            onSortChange(LibrarySort.UNREAD)
                            showSortDialog = false
                        },
                    )
                    SortOption(
                        label = stringResource(R.string.lib_sort_title),
                        selected = state.sort == LibrarySort.TITLE,
                        onClick = {
                            onSortChange(LibrarySort.TITLE)
                            showSortDialog = false
                        },
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showSortDialog = false }) {
                    Text(stringResource(R.string.lib_close))
                }
            },
        )
    }
}

@Composable
private fun unreadLabel(manga: Manga): String? =
    if (manga.unreadChapters > 0) manga.unreadChapters.toString() else null

@Composable
private fun SortOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(MlordSpacing.xs))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(vertical = MlordSpacing.md),
        )
    }
}

@Composable
private fun MangaGridPlaceholderList() {
    Box(Modifier.height(MlordSpacing.lg))
}
