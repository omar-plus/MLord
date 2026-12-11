package com.mlord.feature.search

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mlord.core.designsystem.component.EmptyState
import com.mlord.core.designsystem.component.MangaCard
import com.mlord.core.designsystem.component.MangaGridPlaceholder
import com.mlord.core.designsystem.component.sharedCover
import com.mlord.core.designsystem.theme.MlordSpacing
import com.mlord.domain.model.Manga

@Composable
fun SearchRoute(
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    onOpenManga: (String) -> Unit,
    onBack: () -> Unit,
    viewModel: SearchViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    SearchScreen(
        state = state,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
        onQueryChange = viewModel::onQueryChange,
        onSelectRecent = viewModel::selectRecent,
        onClearRecents = viewModel::clearRecents,
        onSearch = viewModel::saveSearch,
        onOpenManga = { manga ->
            viewModel.saveSearch(state.query)
            onOpenManga(manga.id)
        },
        onBack = onBack,
    )
}

@Composable
private fun SearchScreen(
    state: SearchUiState,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    onQueryChange: (String) -> Unit,
    onSelectRecent: (String) -> Unit,
    onClearRecents: () -> Unit,
    onSearch: (String) -> Unit,
    onOpenManga: (Manga) -> Unit,
    onBack: () -> Unit,
) {
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = MlordSpacing.lg, vertical = MlordSpacing.sm),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                modifier = Modifier
                    .weight(1f)
                    .focusRequester(focusRequester),
                placeholder = { Text(stringResource(R.string.search_hint)) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                onQueryChange("")
                                focusManager.clearFocus()
                            },
                        ) {
                            Icon(
                                imageVector = Icons.Outlined.Close,
                                contentDescription = stringResource(R.string.search_clear_query),
                            )
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        onSearch(state.query)
                        focusManager.clearFocus()
                    },
                ),
                shape = RoundedCornerShape(MlordSpacing.md),
            )
            Spacer(Modifier.width(MlordSpacing.xs))
            TextButton(onClick = onBack) {
                Text(stringResource(R.string.search_back))
            }
        }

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

            !state.hasQuery -> {
                if (state.recents.isEmpty()) {
                    EmptyState(
                        icon = Icons.Outlined.Search,
                        title = stringResource(R.string.search_idle_title),
                        body = stringResource(R.string.search_idle_body),
                    )
                } else {
                    Column(Modifier.padding(horizontal = MlordSpacing.lg)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Text(
                                text = stringResource(R.string.search_recent),
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.weight(1f),
                            )
                            TextButton(onClick = onClearRecents) {
                                Text(stringResource(R.string.search_clear_recent))
                            }
                        }
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(MlordSpacing.sm)) {
                            items(state.recents, key = { it }) { recent ->
                                SuggestionChip(
                                    onClick = { onSelectRecent(recent) },
                                    label = {
                                        Text(
                                            text = recent,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = Icons.Outlined.History,
                                            contentDescription = null,
                                            modifier = Modifier.width(16.dp),
                                        )
                                    },
                                )
                            }
                        }
                    }
                }
            }

            state.results.isEmpty() -> {
                EmptyState(
                    icon = Icons.Outlined.Search,
                    title = stringResource(R.string.search_no_results_title),
                    body = stringResource(R.string.search_no_results_body, state.query),
                )
            }

            else -> {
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
                    items(state.results, key = { it.id }) { manga ->
                        MangaCard(
                            manga = manga,
                            unreadLabel = null,
                            onClick = { onOpenManga(manga) },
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
}
