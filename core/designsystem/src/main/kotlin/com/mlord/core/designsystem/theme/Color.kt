package com.mlord.core.designsystem.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

/** Accent extracted from the MLord logo. It is used for accents only. */
val BrandTeal = Color(0xFF05D4CE)
private val BrandTealDark = Color(0xFF0B8F8A)
private val BrandTealLight = Color(0xFF35D6CF)
private val OnBrandDark = Color(0xFF00312F)

internal val LightColorScheme = lightColorScheme(
    primary = BrandTealDark,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFB9F1EE),
    onPrimaryContainer = Color(0xFF00312F),
    secondary = Color(0xFF4A5F5D),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFDCE8E6),
    onSecondaryContainer = Color(0xFF101E1C),
    tertiary = Color(0xFF5B5D5C),
    onTertiary = Color(0xFFFFFFFF),
    background = Color(0xFFF7F8F8),
    onBackground = Color(0xFF151918),
    surface = Color(0xFFFCFDFD),
    onSurface = Color(0xFF151918),
    surfaceVariant = Color(0xFFEDEFEF),
    onSurfaceVariant = Color(0xFF5B6261),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFF7F8F8),
    surfaceContainer = Color(0xFFF2F4F3),
    surfaceContainerHigh = Color(0xFFECEFEE),
    surfaceContainerHighest = Color(0xFFE6EAE9),
    outline = Color(0xFFCDD3D2),
    outlineVariant = Color(0xFFE1E5E4),
    error = Color(0xFFB3261E),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFF9DEDC),
    onErrorContainer = Color(0xFF410E0B),
)

internal val DarkColorScheme = darkColorScheme(
    primary = BrandTealLight,
    onPrimary = OnBrandDark,
    primaryContainer = Color(0xFF0D4B47),
    onPrimaryContainer = Color(0xFFB9F1EE),
    secondary = Color(0xFFB3C7C4),
    onSecondary = Color(0xFF1E2F2D),
    secondaryContainer = Color(0xFF334745),
    onSecondaryContainer = Color(0xFFDCE8E6),
    tertiary = Color(0xFFC4C7C6),
    onTertiary = Color(0xFF2E3130),
    background = Color(0xFF101413),
    onBackground = Color(0xFFE4E9E8),
    surface = Color(0xFF141918),
    onSurface = Color(0xFFE4E9E8),
    surfaceVariant = Color(0xFF1E2524),
    onSurfaceVariant = Color(0xFFA9B3B1),
    surfaceContainerLowest = Color(0xFF0B0F0E),
    surfaceContainerLow = Color(0xFF121716),
    surfaceContainer = Color(0xFF181E1D),
    surfaceContainerHigh = Color(0xFF1F2625),
    surfaceContainerHighest = Color(0xFF262E2D),
    outline = Color(0xFF3A4342),
    outlineVariant = Color(0xFF28302F),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
)

internal val BlackColorScheme = darkColorScheme(
    primary = BrandTealLight,
    onPrimary = OnBrandDark,
    primaryContainer = Color(0xFF0A3B38),
    onPrimaryContainer = Color(0xFFB9F1EE),
    secondary = Color(0xFFB3C7C4),
    onSecondary = Color(0xFF1E2F2D),
    secondaryContainer = Color(0xFF222B2A),
    onSecondaryContainer = Color(0xFFDCE8E6),
    tertiary = Color(0xFFC4C7C6),
    onTertiary = Color(0xFF2E3130),
    background = Color(0xFF000000),
    onBackground = Color(0xFFE4E9E8),
    surface = Color(0xFF070908),
    onSurface = Color(0xFFE4E9E8),
    surfaceVariant = Color(0xFF111615),
    onSurfaceVariant = Color(0xFFA9B3B1),
    surfaceContainerLowest = Color(0xFF000000),
    surfaceContainerLow = Color(0xFF060808),
    surfaceContainer = Color(0xFF0B0F0E),
    surfaceContainerHigh = Color(0xFF121716),
    surfaceContainerHighest = Color(0xFF181E1D),
    outline = Color(0xFF2C3534),
    outlineVariant = Color(0xFF1C2322),
    error = Color(0xFFF2B8B5),
    onError = Color(0xFF601410),
    errorContainer = Color(0xFF8C1D18),
    onErrorContainer = Color(0xFFF9DEDC),
)
