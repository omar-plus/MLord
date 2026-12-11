package com.mlord.feature.history

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteSweep
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mlord.core.common.DateFormats
import com.mlord.core.designsystem.component.EmptyState
import com.mlord.core.designsystem.component.MangaCover
import com.mlord.core.designsystem.component.sharedCover
import com.mlord.core.designsystem.theme.MlordSpacing
import com.mlord.domain.model.HistoryEntry
import com.mlord.domain.util.DayBucket
import java.util.Locale

@Composable
fun HistoryRoute(
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    onOpenManga: (String) -> Unit,
    onExplore: () -> Unit,
    onSearch: () -> Unit,
    viewModel: HistoryViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val deletedMessage = stringResource(R.string.hist_deleted)
    val undoLabel = stringResource(R.string.hist_undo)

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is HistoryEvent.Deleted -> {
                    val result = snackbarHostState.showSnackbar(
                        message = deletedMessage,
                        actionLabel = undoLabel,
                        duration = SnackbarDuration.Short,
                    )
                    if (result == SnackbarResult.ActionPerformed) {
                        viewModel.undoDelete(event.entry, event.index)
                    }
                }
            }
        }
    }

    HistoryScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
        onQueryChange = viewModel::onQueryChange,
        onOpenManga = onOpenManga,
        onExplore = onExplore,
        onSearch = onSearch,
        onDelete = viewModel::delete,
        onClearAll = viewModel::clearAll,
    )
}

@Composable
private fun HistoryScreen(
    state: HistoryUiState,
    snackbarHostState: SnackbarHostState,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    onQueryChange: (String) -> Unit,
    onOpenManga: (String) -> Unit,
    onExplore: () -> Unit,
    onSearch: () -> Unit,
    onDelete: (HistoryEntry) -> Unit,
    onClearAll: () -> Unit,
) {
    var showClearDialog by rememberSaveable { mutableStateOf(false) }
    val locale = Locale.getDefault()
    val configuration = LocalConfiguration.current
    val screenLocale = remember(configuration) {
        configuration.locales.takeIf { it.size() > 0 }?.get(0) ?: locale
    }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MlordSpacing.lg, vertical = MlordSpacing.sm),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.hist_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.weight(1f),
                )
                IconButton(onClick = onSearch) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = stringResource(R.string.hist_search_all),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                if (state.totalCount > 0) {
                    IconButton(onClick = { showClearDialog = true }) {
                        Icon(
                            imageVector = Icons.Outlined.DeleteSweep,
                            contentDescription = stringResource(R.string.hist_clear),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = MlordSpacing.lg),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                OutlinedTextField(
                    value = state.query,
                    onValueChange = onQueryChange,
                    modifier = Modifier.weight(1f),
                    placeholder = { Text(stringResource(R.string.hist_search_hint)) },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null)
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(MlordSpacing.md),
                )
                Spacer(Modifier.width(MlordSpacing.xs))
                IconButton(onClick = onExplore) {
                    Icon(
                        imageVector = Icons.Outlined.Explore,
                        contentDescription = stringResource(R.string.hist_explore),
                        tint = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            when {
                state.isLoading -> {
                    Column(Modifier.padding(MlordSpacing.lg)) {
                        repeat(3) { index ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = MlordSpacing.sm),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    Modifier
                                        .size(width = 56.dp, height = 84.dp)
                                        .background(
                                            MaterialTheme.colorScheme.surfaceContainerHigh,
                                            RoundedCornerShape(MlordSpacing.sm),
                                        ),
                                )
                                if (index >= 0) {
                                    Spacer(Modifier.width(MlordSpacing.md))
                                    Column {
                                        Box(
                                            Modifier
                                                .height(14.dp)
                                                .width(180.dp)
                                                .background(
                                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    RoundedCornerShape(4.dp),
                                                ),
                                        )
                                        Spacer(Modifier.height(MlordSpacing.sm))
                                        Box(
                                            Modifier
                                                .height(11.dp)
                                                .width(110.dp)
                                                .background(
                                                    MaterialTheme.colorScheme.surfaceContainerHigh,
                                                    RoundedCornerShape(4.dp),
                                                ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                state.totalCount == 0 -> {
                    EmptyState(
                        icon = Icons.Outlined.History,
                        title = stringResource(R.string.hist_empty_title),
                        body = stringResource(R.string.hist_empty_body),
                        actionLabel = stringResource(R.string.hist_explore),
                        onAction = onExplore,
                    )
                }

                !state.hasResults -> {
                    EmptyState(
                        icon = Icons.Outlined.Search,
                        title = stringResource(R.string.hist_no_match_title),
                        body = stringResource(R.string.hist_no_match_body),
                    )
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
                        verticalArrangement = Arrangement.spacedBy(MlordSpacing.xxs),
                    ) {
                        state.groups.forEach { group ->
                            item(key = group.bucket.name) {
                                Text(
                                    text = dayLabel(group.bucket, group.entries.firstOrNull()?.openedAt ?: 0L, screenLocale),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(
                                        top = MlordSpacing.lg,
                                        bottom = MlordSpacing.sm,
                                    ),
                                )
                            }
                            items(group.entries, key = { it.id }) { entry ->
                                SwipeableHistoryRow(
                                    entry = entry,
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    screenLocale = screenLocale,
                                    onOpen = { onOpenManga(entry.manga.id) },
                                    onDelete = { onDelete(entry) },
                                )
                            }
                        }
                    }
                }
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(MlordSpacing.lg),
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text(stringResource(R.string.hist_clear_title)) },
            text = { Text(stringResource(R.string.hist_clear_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showClearDialog = false
                        onClearAll()
                    },
                ) {
                    Text(stringResource(R.string.hist_clear_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text(stringResource(R.string.hist_cancel))
                }
            },
        )
    }
}

@Composable
private fun dayLabel(bucket: DayBucket, timestamp: Long, locale: Locale): String = when (bucket) {
    DayBucket.TODAY -> stringResource(R.string.hist_today)
    DayBucket.YESTERDAY -> stringResource(R.string.hist_yesterday)
    DayBucket.EARLIER -> DateFormats.fullDate(timestamp, locale)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SwipeableHistoryRow(
    entry: HistoryEntry,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    screenLocale: Locale,
    onOpen: () -> Unit,
    onDelete: () -> Unit,
) {
    val dismissState = rememberSwipeToDismissBoxState(
        confirmValueChange = { value ->
            if (value != SwipeToDismissBoxValue.Settled) {
                onDelete()
                true
            } else {
                false
            }
        },
    )

    SwipeToDismissBox(
        state = dismissState,
        backgroundContent = {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        MaterialTheme.colorScheme.errorContainer,
                        RoundedCornerShape(MlordSpacing.md),
                    )
                    .padding(horizontal = MlordSpacing.lg),
                contentAlignment = Alignment.CenterEnd,
            ) {
                Icon(
                    imageVector = Icons.Outlined.DeleteSweep,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                )
            }
        },
    ) {
        HistoryRow(
            entry = entry,
            sharedTransitionScope = sharedTransitionScope,
            animatedVisibilityScope = animatedVisibilityScope,
            screenLocale = screenLocale,
            onOpen = onOpen,
        )
    }
}

@Composable
private fun HistoryRow(
    entry: HistoryEntry,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    screenLocale: Locale,
    onOpen: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(vertical = MlordSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MangaCover(
            coverSeed = entry.manga.coverSeed,
            contentDescription = entry.manga.title,
            modifier = Modifier
                .size(width = 56.dp, height = 84.dp)
                .sharedCover(
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                    key = "cover-${entry.manga.id}",
                ),
            cornerRadius = MlordSpacing.sm,
        )
        Spacer(Modifier.width(MlordSpacing.md))
        Column(Modifier.weight(1f)) {
            Text(
                text = entry.manga.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(MlordSpacing.xxs))
            Text(
                text = stringResource(R.string.hist_chapter, entry.chapterNumber.label),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
            )
            Spacer(Modifier.height(MlordSpacing.xxs))
            Text(
                text = DateFormats.time(entry.openedAt, screenLocale),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onOpen) {
            Icon(
                imageVector = Icons.Outlined.History,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}
