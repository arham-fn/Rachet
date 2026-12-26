package com.ratchet.app.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

@Immutable
data class RatchetTypography(
    val displayLarge: TextStyle,
    val displayMedium: TextStyle,
    val titleLarge: TextStyle,
    val titleMedium: TextStyle,
    val bodyLarge: TextStyle,
    val bodyMedium: TextStyle,
    val labelLarge: TextStyle,
    val labelSmall: TextStyle,
    val numeralHero: TextStyle
)

/**
 * Uses system sans-serif fallback until the two OFL .ttf font families
 * (Barlow Condensed for display, IBM Plex Sans for body) are placed in res/font/.
 * Tabular numerals ("tnum") are enforced on numeric readouts and labels.
 */
object RatchetTypographyTokens {
    val DisplayFont: FontFamily = FontFamily.SansSerif
    val BodyFont: FontFamily = FontFamily.SansSerif

    val Default = RatchetTypography(
        displayLarge = TextStyle(
            fontFamily = DisplayFont,
            fontWeight = FontWeight.Black,
            fontSize = 36.sp,
            lineHeight = 38.sp,
            letterSpacing = (-0.5).sp
        ),
        displayMedium = TextStyle(
            fontFamily = DisplayFont,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 26.sp,
            lineHeight = 28.sp,
            letterSpacing = 0.2.sp
        ),
        titleLarge = TextStyle(
            fontFamily = DisplayFont,
            fontWeight = FontWeight.Bold,
            fontSize = 20.sp,
            lineHeight = 24.sp,
            letterSpacing = 0.4.sp
        ),
        titleMedium = TextStyle(
            fontFamily = BodyFont,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp
        ),
        bodyLarge = TextStyle(
            fontFamily = BodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp
        ),
        bodyMedium = TextStyle(
            fontFamily = BodyFont,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 18.sp
        ),
        labelLarge = TextStyle(
            fontFamily = BodyFont,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.8.sp,
            fontFeatureSettings = "tnum"
        ),
        labelSmall = TextStyle(
            fontFamily = BodyFont,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.6.sp,
            fontFeatureSettings = "tnum"
        ),
        numeralHero = TextStyle(
            fontFamily = DisplayFont,
            fontWeight = FontWeight.Black,
            fontSize = 44.sp,
            lineHeight = 46.sp,
            fontFeatureSettings = "tnum"
        )
    )
}
