package com.mlord.core.designsystem.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.mlord.domain.model.FontScale
import com.mlord.domain.model.ThemeMode

@Composable
fun MLordTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    fontScale: FontScale = FontScale.NORMAL,
    content: @Composable () -> Unit,
) {
    val systemDark = isSystemInDarkTheme()
    val black = themeMode == ThemeMode.BLACK
    val dark = black || themeMode == ThemeMode.DARK || (themeMode == ThemeMode.SYSTEM && systemDark)
    val colorScheme = when {
        black -> BlackColorScheme
        dark -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(activity.window, view)
            controller.isAppearanceLightStatusBars = !dark
            controller.isAppearanceLightNavigationBars = !dark
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = mlordTypography(fontScale.multiplier),
        shapes = MlordShapes,
        content = content,
    )
}
