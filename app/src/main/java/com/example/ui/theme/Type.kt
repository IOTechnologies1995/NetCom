package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.model.BrowserTheme

val SpaceGroteskFontFamily = FontFamily(
    Font(R.font.space_grotesk, FontWeight.Normal),
    Font(R.font.space_grotesk, FontWeight.Medium),
    Font(R.font.space_grotesk, FontWeight.SemiBold),
    Font(R.font.space_grotesk, FontWeight.Bold),
)

val InterFontFamily = FontFamily(
    Font(R.font.inter, FontWeight.Normal),
    Font(R.font.inter, FontWeight.Medium),
    Font(R.font.inter, FontWeight.SemiBold),
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono, FontWeight.Normal),
    Font(R.font.jetbrains_mono, FontWeight.Medium),
)

val QuicksandFontFamily = FontFamily(
    Font(R.font.quicksand, FontWeight.Normal),
    Font(R.font.quicksand, FontWeight.Medium),
    Font(R.font.quicksand, FontWeight.SemiBold),
    Font(R.font.quicksand, FontWeight.Bold),
)

val ShareTechMonoFontFamily = FontFamily(
    Font(R.font.share_tech_mono, FontWeight.Normal),
    Font(R.font.share_tech_mono, FontWeight.Medium),
    Font(R.font.share_tech_mono, FontWeight.Bold),
)

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans, FontWeight.Bold),
)

val PlayfairDisplayFontFamily = FontFamily(
    Font(R.font.playfair_display, FontWeight.Normal),
    Font(R.font.playfair_display, FontWeight.Medium),
    Font(R.font.playfair_display, FontWeight.SemiBold),
    Font(R.font.playfair_display, FontWeight.Bold),
)

private fun buildThemeTypography(
    displayFont: FontFamily,
    bodyFont: FontFamily,
    monoFont: FontFamily,
    displayLetterSpacing: Float = -0.3f,
): Typography = Typography(
    displayLarge = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = displayLetterSpacing.sp,
    ),
    headlineMedium = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = 0.sp,
    ),
    titleLarge = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 19.sp,
        lineHeight = 25.sp,
        letterSpacing = 0.2.sp,
    ),
    titleMedium = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Medium,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp,
    ),
    bodyLarge = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 15.sp,
        lineHeight = 22.sp,
        letterSpacing = 0.15.sp,
    ),
    bodyMedium = TextStyle(
        fontFamily = bodyFont,
        fontWeight = FontWeight.Normal,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.2.sp,
    ),
    labelLarge = TextStyle(
        fontFamily = displayFont,
        fontWeight = FontWeight.Medium,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.4.sp,
    ),
    labelMedium = TextStyle(
        fontFamily = monoFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 15.sp,
        letterSpacing = 0.4.sp,
    ),
    labelSmall = TextStyle(
        fontFamily = monoFont,
        fontWeight = FontWeight.Normal,
        fontSize = 10.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp,
    ),
)

val CyberTypography = buildThemeTypography(
    displayFont = SpaceGroteskFontFamily,
    bodyFont = InterFontFamily,
    monoFont = JetBrainsMonoFontFamily,
    displayLetterSpacing = -0.5f,
)

val FrutigerAeroTypography = buildThemeTypography(
    displayFont = QuicksandFontFamily,
    bodyFont = InterFontFamily,
    monoFont = QuicksandFontFamily,
    displayLetterSpacing = 0.0f,
)

val RetroTypography = buildThemeTypography(
    displayFont = ShareTechMonoFontFamily,
    bodyFont = ShareTechMonoFontFamily,
    monoFont = JetBrainsMonoFontFamily,
    displayLetterSpacing = 0.8f,
)

val MinimalismTypography = buildThemeTypography(
    displayFont = PlusJakartaSansFontFamily,
    bodyFont = PlusJakartaSansFontFamily,
    monoFont = JetBrainsMonoFontFamily,
    displayLetterSpacing = -0.6f,
)

val EleganceTypography = buildThemeTypography(
    displayFont = PlayfairDisplayFontFamily,
    bodyFont = InterFontFamily,
    monoFont = InterFontFamily,
    displayLetterSpacing = 0.3f,
)

fun typographyForTheme(theme: BrowserTheme): Typography = when (theme) {
    BrowserTheme.CYBER -> CyberTypography
    BrowserTheme.FRUTIGER_AERO -> FrutigerAeroTypography
    BrowserTheme.RETRO -> RetroTypography
    BrowserTheme.MINIMALISM -> MinimalismTypography
    BrowserTheme.ELEGANCE -> EleganceTypography
}
