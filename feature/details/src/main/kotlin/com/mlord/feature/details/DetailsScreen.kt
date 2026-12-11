package com.mlord.feature.details

import android.content.Intent
import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.animateContentSize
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.BookmarkAdd
import androidx.compose.material.icons.outlined.BookmarkRemove
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.SwapVert
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.mlord.core.common.DateFormats
import com.mlord.core.designsystem.component.ChapterRow
import com.mlord.core.designsystem.component.EmptyState
import com.mlord.core.designsystem.component.MangaCover
import com.mlord.core.designsystem.component.sharedCover
import com.mlord.core.designsystem.theme.MlordRadius
import com.mlord.core.designsystem.theme.MlordSpacing
import com.mlord.domain.model.Chapter
import com.mlord.domain.model.Genre
import com.mlord.domain.model.Manga
import com.mlord.domain.model.MangaStatus
import java.util.Locale

@Composable
fun DetailsRoute(
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    onBack: () -> Unit,
    onStartReading: (String) -> Unit,
    viewModel: DetailsViewModel = hiltViewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    DetailsScreen(
        state = state,
        sharedTransitionScope = sharedTransitionScope,
        animatedVisibilityScope = animatedVisibilityScope,
        onBack = onBack,
        onToggleLibrary = viewModel::toggleLibrary,
        onToggleOrder = viewModel::toggleOrder,
        onStartReading = onStartReading,
        onChapterClick = { chapter ->
            viewModel.markRead(chapter)
            onStartReading(chapter.mangaId)
        },
    )
}

@Composable
private fun DetailsScreen(
    state: DetailsUiState,
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    onBack: () -> Unit,
    onToggleLibrary: () -> Unit,
    onToggleOrder: () -> Unit,
    onStartReading: (String) -> Unit,
    onChapterClick: (Chapter) -> Unit,
) {
    val manga = state.manga
    if (state.isLoading || manga == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    val context = LocalContext.current
    val shareText = stringResource(R.string.det_share_text, manga.title)
    var descriptionExpanded by rememberSaveable { mutableStateOf(false) }
    val configuration = LocalConfiguration.current
    val locale = remember(configuration) {
        if (configuration.locales.size() > 0) configuration.locales[0] else Locale.getDefault()
    }

    Box(Modifier.fillMaxSize()) {
        MangaCover(
            coverSeed = manga.coverSeed,
            contentDescription = null,
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp),
            cornerRadius = 0.dp,
        )
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(360.dp)
                .background(
                    Brush.verticalGradient(
                        0.35f to Color.Transparent,
                        0.7f to MaterialTheme.colorScheme.background.copy(alpha = 0.85f),
                        1f to MaterialTheme.colorScheme.background,
                    ),
                ),
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(top = 200.dp, bottom = MlordSpacing.xxl),
        ) {
            item(key = "header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MlordSpacing.lg),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    MangaCover(
                        coverSeed = manga.coverSeed,
                        contentDescription = manga.title,
                        modifier = Modifier
                            .size(width = 116.dp, height = 174.dp)
                            .sharedCover(
                                sharedTransitionScope = sharedTransitionScope,
                                animatedVisibilityScope = animatedVisibilityScope,
                                key = "cover-${manga.id}",
                            ),
                        cornerRadius = MlordSpacing.md,
                    )
                    Spacer(Modifier.width(MlordSpacing.lg))
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = manga.title,
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis,
                        )
                        Spacer(Modifier.height(MlordSpacing.xs))
                        Text(
                            text = manga.author,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(Modifier.height(MlordSpacing.sm))
                        StatusPill(status = manga.status)
                    }
                }
            }

            item(key = "genres") {
                LazyRow(
                    modifier = Modifier.padding(top = MlordSpacing.lg),
                    contentPadding = PaddingValues(horizontal = MlordSpacing.lg),
                    horizontalArrangement = Arrangement.spacedBy(MlordSpacing.sm),
                ) {
                    items(manga.genres, key = { it.name }) { genre ->
                        GenreChip(genre = genre)
                    }
                }
            }

            item(key = "description") {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MlordSpacing.lg, vertical = MlordSpacing.lg),
                ) {
                    Text(
                        text = stringResource(R.string.det_synopsis),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(Modifier.height(MlordSpacing.sm))
                    Text(
                        text = manga.description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = if (descriptionExpanded) Int.MAX_VALUE else 4,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.animateContentSize(),
                    )
                    TextButton(
                        onClick = { descriptionExpanded = !descriptionExpanded },
                        contentPadding = PaddingValues(horizontal = 0.dp),
                    ) {
                        Text(
                            text = if (descriptionExpanded) {
                                stringResource(R.string.det_read_less)
                            } else {
                                stringResource(R.string.det_read_more)
                            },
                        )
                    }
                }
            }

            item(key = "actions") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = MlordSpacing.lg),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val hasProgress = manga.unreadChapters < manga.totalChapters
                    Button(
                        onClick = { onStartReading(manga.id) },
                        modifier = Modifier
                            .weight(1f)
                            .height(50.dp),
                        shape = RoundedCornerShape(MlordSpacing.md),
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(Modifier.width(MlordSpacing.sm))
                        Text(
                            text = if (hasProgress) {
                                stringResource(R.string.det_continue_reading)
                            } else {
                                stringResource(R.string.det_start_reading)
                            },
                            maxLines = 1,
                        )
                    }
                    Spacer(Modifier.width(MlordSpacing.sm))
                    OutlinedButton(
                        onClick = onToggleLibrary,
                        modifier = Modifier.height(50.dp),
                        shape = RoundedCornerShape(MlordSpacing.md),
                    ) {
                        Icon(
                            imageVector = if (manga.inLibrary) {
                                Icons.Outlined.BookmarkRemove
                            } else {
                                Icons.Outlined.BookmarkAdd
                            },
                            contentDescription = null,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                }
            }

            item(key = "chapters_header") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            start = MlordSpacing.lg,
                            end = MlordSpacing.sm,
                            top = MlordSpacing.xl,
                            bottom = MlordSpacing.xs,
                        ),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.det_chapters, state.chapters.size),
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f),
                    )
                    IconButton(onClick = onToggleOrder) {
                        Icon(
                            imageVector = Icons.Outlined.SwapVert,
                            contentDescription = stringResource(R.string.det_sort),
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
            }

            if (state.chapters.isEmpty()) {
                item(key = "chapters_empty") {
                    EmptyState(
                        icon = Icons.Outlined.SwapVert,
                        title = stringResource(R.string.det_no_chapters_title),
                        body = stringResource(R.string.det_no_chapters_body),
                    )
                }
            } else {
                items(state.chapters, key = { it.id }) { chapter ->
                    ChapterRow(
                        numberLabel = chapter.number.label,
                        title = stringResource(R.string.det_chapter, chapter.number.label),
                        metaText = DateFormats.shortDate(chapter.releasedAt, locale) + " · " +
                            stringResource(R.string.det_pages, chapter.pageCount),
                        isRead = chapter.isRead,
                        onClick = { onChapterClick(chapter) },
                        modifier = Modifier.padding(horizontal = MlordSpacing.md),
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = MlordSpacing.lg, vertical = MlordSpacing.sm),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            OverlayIconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                    contentDescription = stringResource(R.string.det_back),
                )
            }
            OverlayIconButton(
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, shareText)
                    }
                    context.startActivity(Intent.createChooser(intent, null))
                },
            ) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = stringResource(R.string.det_share),
                )
            }
        }
    }
}

@Composable
private fun OverlayIconButton(onClick: () -> Unit, icon: @Composable () -> Unit) {
    Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surface.copy(alpha = 0.82f),
    ) {
        IconButton(onClick = onClick) { icon() }
    }
}

@Composable
private fun StatusPill(status: MangaStatus) {
    val label = when (status) {
        MangaStatus.ONGOING -> stringResource(R.string.status_ongoing)
        MangaStatus.COMPLETED -> stringResource(R.string.status_completed)
        MangaStatus.HIATUS -> stringResource(R.string.status_hiatus)
    }
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onPrimaryContainer,
        modifier = Modifier
            .background(
                MaterialTheme.colorScheme.primaryContainer,
                RoundedCornerShape(MlordSpacing.sm),
            )
            .padding(horizontal = MlordSpacing.sm, vertical = MlordSpacing.xxs),
    )
}

@Composable
private fun GenreChip(genre: Genre) {
    val label = stringResource(genreLabel(genre))
    Text(
        text = label,
        style = MaterialTheme.typography.labelMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .background(
                MaterialTheme.colorScheme.surfaceContainerHigh,
                RoundedCornerShape(MlordRadius.pill),
            )
            .padding(horizontal = MlordSpacing.md, vertical = MlordSpacing.xs),
    )
}

private fun genreLabel(genre: Genre): Int = when (genre) {
    Genre.ACTION -> R.string.genre_action
    Genre.ROMANCE -> R.string.genre_romance
    Genre.FANTASY -> R.string.genre_fantasy
    Genre.ADVENTURE -> R.string.genre_adventure
    Genre.COMEDY -> R.string.genre_comedy
    Genre.DRAMA -> R.string.genre_drama
    Genre.MYSTERY -> R.string.genre_mystery
    Genre.HORROR -> R.string.genre_horror
    Genre.SLICE_OF_LIFE -> R.string.genre_slice_of_life
    Genre.SCI_FI -> R.string.genre_sci_fi
    Genre.SPORTS -> R.string.genre_sports
    Genre.SUPERNATURAL -> R.string.genre_supernatural
}
