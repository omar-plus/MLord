package com.mlord.core.designsystem.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.mlord.core.designsystem.R

val MlordFontFamily = FontFamily(
    Font(R.font.ibm_plex_sans_arabic_regular, FontWeight.Normal),
    Font(R.font.ibm_plex_sans_arabic_medium, FontWeight.Medium),
    Font(R.font.ibm_plex_sans_arabic_semibold, FontWeight.SemiBold),
    Font(R.font.ibm_plex_sans_arabic_bold, FontWeight.Bold),
)

/**
 * Builds the type scale for one of the four font sizes. The whole UI scales,
 * not only the settings screen.
 */
fun mlordTypography(scale: Float): Typography {
    fun style(size: Float, lineHeight: Float, weight: FontWeight) = TextStyle(
        fontFamily = MlordFontFamily,
        fontWeight = weight,
        fontSize = (size * scale).sp,
        lineHeight = (lineHeight * scale).sp,
    )

    return Typography(
        displayLarge = style(52f, 60f, FontWeight.Bold),
        displayMedium = style(42f, 50f, FontWeight.Bold),
        displaySmall = style(34f, 42f, FontWeight.Bold),
        headlineLarge = style(30f, 38f, FontWeight.Bold),
        headlineMedium = style(26f, 34f, FontWeight.SemiBold),
        headlineSmall = style(23f, 30f, FontWeight.SemiBold),
        titleLarge = style(20f, 28f, FontWeight.SemiBold),
        titleMedium = style(17f, 24f, FontWeight.SemiBold),
        titleSmall = style(15f, 21f, FontWeight.Medium),
        bodyLarge = style(16f, 26f, FontWeight.Normal),
        bodyMedium = style(14f, 22f, FontWeight.Normal),
        bodySmall = style(12.5f, 19f, FontWeight.Normal),
        labelLarge = style(14f, 20f, FontWeight.Medium),
        labelMedium = style(12f, 16f, FontWeight.Medium),
        labelSmall = style(11f, 15f, FontWeight.Medium),
    )
}
