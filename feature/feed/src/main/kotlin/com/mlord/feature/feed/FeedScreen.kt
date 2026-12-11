package com.mlord.feature.feed

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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
import com.mlord.core.designsystem.component.MangaGridPlaceholder
import com.mlord.core.designsystem.component.sharedCover
import com.mlord.core.designsystem.theme.MlordSpacing
import com.mlord.domain.model.FeedItem
import com.mlord.domain.util.DayBucket
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedRoute(
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    onOpenManga: (String) -> Unit,
    onExplore: () -> Unit,
    viewModel: FeedViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val configuration = LocalConfiguration.current
    val locale = remember(configuration) {
        if (configuration.locales.size() > 0) configuration.locales[0] else Locale.getDefault()
    }

    Column(Modifier.fillMaxSize()) {
        Text(
            text = stringResource(R.string.feed_title),
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(
                start = MlordSpacing.lg,
                end = MlordSpacing.lg,
                top = MlordSpacing.sm,
                bottom = MlordSpacing.xs,
            ),
        )

        PullToRefreshBox(
            isRefreshing = state.isRefreshing,
            onRefresh = viewModel::refresh,
            modifier = Modifier.fillMaxSize(),
        ) {
            when {
                state.isLoading -> {
                    Column(Modifier.padding(MlordSpacing.lg)) {
                        repeat(4) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = MlordSpacing.sm),
                            ) {
                                MangaGridPlaceholder(
                                    modifier = Modifier
                                        .width(64.dp)
                                        .height(96.dp),
                                )
                                Spacer(Modifier.width(MlordSpacing.md))
                                Column {
                                    Box(
                                        Modifier
                                            .height(14.dp)
                                            .width(200.dp)
                                            .background(
                                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                                CircleShape,
                                            ),
                                    )
                                    Spacer(Modifier.height(MlordSpacing.sm))
                                    Box(
                                        Modifier
                                            .height(11.dp)
                                            .width(120.dp)
                                            .background(
                                                MaterialTheme.colorScheme.surfaceContainerHigh,
                                                CircleShape,
                                            ),
                                    )
                                }
                            }
                        }
                    }
                }

                state.libraryCount == 0 -> {
                    EmptyState(
                        icon = Icons.Outlined.DynamicFeed,
                        title = stringResource(R.string.feed_empty_title),
                        body = stringResource(R.string.feed_empty_body),
                        actionLabel = stringResource(R.string.feed_empty_action),
                        onAction = onExplore,
                    )
                }

                state.groups.isEmpty() -> {
                    EmptyState(
                        icon = Icons.Outlined.DynamicFeed,
                        title = stringResource(R.string.feed_no_chapters_title),
                        body = stringResource(R.string.feed_no_chapters_body),
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = MlordSpacing.lg,
                            end = MlordSpacing.lg,
                            bottom = MlordSpacing.xl,
                        ),
                        verticalArrangement = Arrangement.spacedBy(MlordSpacing.xxs),
                    ) {
                        state.groups.forEach { group ->
                            item(key = group.bucket.name) {
                                Text(
                                    text = dayLabel(group.bucket, group.items.firstOrNull()?.publishedAt ?: 0L, locale),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(
                                        top = MlordSpacing.lg,
                                        bottom = MlordSpacing.sm,
                                    ),
                                )
                            }
                            items(group.items, key = { "${it.manga.id}-${it.chapterNumber.label}" }) { item ->
                                FeedRow(
                                    item = item,
                                    sharedTransitionScope = sharedTransitionScope,
                                    animatedVisibilityScope = animatedVisibilityScope,
                                    locale = locale,
                                    onClick = { onOpenManga(item.manga.id) },
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun dayLabel(bucket: DayBucket, timestamp: Long, locale: Locale): String = when (bucket) {
    DayBucket.TODAY -> stringResource(R.string.feed_today)
    DayBucket.YESTERDAY -> stringResource(R.string.feed_yesterday)
    DayBucket.EARLIER -> DateFormats.fullDate(timestamp, locale)
}

@Composable
private fun FeedRow(
    item: FeedItem,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    locale: Locale,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = MlordSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        MangaCover(
            coverSeed = item.manga.coverSeed,
            contentDescription = item.manga.title,
            modifier = Modifier
                .size(width = 56.dp, height = 84.dp)
                .sharedCover(
                    sharedTransitionScope = sharedTransitionScope,
                    animatedVisibilityScope = animatedVisibilityScope,
                    key = "cover-${item.manga.id}",
                ),
            cornerRadius = MlordSpacing.sm,
        )
        Spacer(Modifier.width(MlordSpacing.md))
        Column(Modifier.weight(1f)) {
            Text(
                text = item.manga.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(MlordSpacing.xxs))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!item.isRead) {
                    Box(
                        Modifier
                            .size(7.dp)
                            .background(MaterialTheme.colorScheme.primary, CircleShape),
                    )
                    Spacer(Modifier.width(MlordSpacing.xs))
                }
                Text(
                    text = stringResource(R.string.feed_chapter, item.chapterNumber.label),
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (item.isRead) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                    maxLines = 1,
                )
            }
            Spacer(Modifier.height(MlordSpacing.xxs))
            Text(
                text = DateFormats.time(item.publishedAt, locale),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (!item.isRead) {
            Text(
                text = stringResource(R.string.feed_new),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.primary,
            )
        }
    }
}
