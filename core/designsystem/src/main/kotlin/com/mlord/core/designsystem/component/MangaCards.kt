package com.mlord.core.designsystem.component

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.mlord.core.designsystem.theme.MlordRadius
import com.mlord.core.designsystem.theme.MlordSpacing
import com.mlord.domain.model.Manga

@Composable
fun MangaCard(
    manga: Manga,
    unreadLabel: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    coverModifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .clickable(onClick = onClick)
            .padding(bottom = MlordSpacing.xs),
    ) {
        Box {
            MangaCover(
                coverSeed = manga.coverSeed,
                contentDescription = manga.title,
                modifier = coverModifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f),
            )
            if (unreadLabel != null) {
                UnreadBadge(
                    label = unreadLabel,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(MlordSpacing.sm),
                )
            }
        }
        Spacer(Modifier.height(MlordSpacing.sm))
        Text(
            text = manga.title,
            style = MaterialTheme.typography.titleSmall,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = MlordSpacing.xs),
        )
    }
}

@Composable
fun MangaListRow(
    manga: Manga,
    metaText: String,
    unreadLabel: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    coverModifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = MlordSpacing.xs, vertical = MlordSpacing.sm),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Start,
    ) {
        Box {
            MangaCover(
                coverSeed = manga.coverSeed,
                contentDescription = manga.title,
                modifier = coverModifier
                    .width(60.dp)
                    .height(90.dp),
                cornerRadius = MlordRadius.small,
            )
            if (unreadLabel != null) {
                UnreadBadge(
                    label = unreadLabel,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(4.dp),
                )
            }
        }
        Spacer(Modifier.width(MlordSpacing.md))
        Column(Modifier.weight(1f)) {
            Text(
                text = manga.title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(MlordSpacing.xxs))
            Text(
                text = manga.author,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(Modifier.height(MlordSpacing.xs))
            Text(
                text = metaText,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun MangaGridPlaceholder(modifier: Modifier = Modifier) {
    Column(modifier.padding(bottom = MlordSpacing.xs)) {
        Box {
            ShimmerBox(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(2f / 3f),
                shape = RoundedCornerShape(MlordRadius.medium),
            )
        }
        Spacer(Modifier.height(MlordSpacing.sm))
        ShimmerBox(
            modifier = Modifier
                .fillMaxWidth(0.8f)
                .height(12.dp),
            shape = RoundedCornerShape(4.dp),
        )
    }
}
