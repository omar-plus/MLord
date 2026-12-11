package com.mlord.core.designsystem.component

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.mlord.core.designsystem.R
import com.mlord.core.designsystem.theme.MlordRadius

/**
 * Maps a demo catalogue seed to one of the locally generated artworks.
 */
fun coverResource(seed: Int): Int {
    val index = ((seed % 18) + 18) % 18
    return when (index) {
        0 -> R.drawable.cover_01
        1 -> R.drawable.cover_02
        2 -> R.drawable.cover_03
        3 -> R.drawable.cover_04
        4 -> R.drawable.cover_05
        5 -> R.drawable.cover_06
        6 -> R.drawable.cover_07
        7 -> R.drawable.cover_08
        8 -> R.drawable.cover_09
        9 -> R.drawable.cover_10
        10 -> R.drawable.cover_11
        11 -> R.drawable.cover_12
        12 -> R.drawable.cover_13
        13 -> R.drawable.cover_14
        14 -> R.drawable.cover_15
        15 -> R.drawable.cover_16
        16 -> R.drawable.cover_17
        else -> R.drawable.cover_18
    }
}

@Composable
fun MangaCover(
    coverSeed: Int,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    cornerRadius: Dp = MlordRadius.medium,
) {
    val context = LocalContext.current
    val resourceId = remember(coverSeed) { coverResource(coverSeed) }
    val model = remember(resourceId, context) {
        "android.resource://${context.packageName}/$resourceId"
    }
    val shape = RoundedCornerShape(cornerRadius)

    Box(
        modifier = modifier
            .clip(shape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        AsyncImage(
            model = model,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize(),
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, shape),
        )
    }
}
