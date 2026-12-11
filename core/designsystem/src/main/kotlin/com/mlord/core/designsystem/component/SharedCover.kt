package com.mlord.core.designsystem.component

import androidx.compose.animation.AnimatedVisibilityScope
import androidx.compose.animation.SharedTransitionScope
import androidx.compose.animation.rememberSharedContentState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Shared element modifier for cover artwork. Screens that do not run inside a
 * shared transition host (for example previews) simply get the plain modifier.
 */
@Composable
fun Modifier.sharedCover(
    sharedTransitionScope: SharedTransitionScope?,
    animatedVisibilityScope: AnimatedVisibilityScope?,
    key: String,
): Modifier {
    if (sharedTransitionScope == null || animatedVisibilityScope == null) return this
    return with(sharedTransitionScope) {
        val state = rememberSharedContentState(key = key)
        this@sharedCover.sharedElement(state, animatedVisibilityScope)
    }
}
