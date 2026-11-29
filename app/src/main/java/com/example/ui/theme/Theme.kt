package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.model.BrowserTheme

@Immutable
data class NetComThemeExtras(
    val theme: BrowserTheme = BrowserTheme.CYBER,
    val isDark: Boolean = true,
    val cardCornerRadius: Dp = 18.dp,
    val heroCornerRadius: Dp = 24.dp,
    val pillCornerRadius: Dp = 14.dp,
    val borderWidth: Dp = 1.dp,
    val glossySheenAlpha: Float = 0f,
)

val LocalNetComThemeExtras = staticCompositionLocalOf { NetComThemeExtras() }

// ============================================================================
// Color Schemes per Theme (Dark & Light)
// ============================================================================

private val CyberDarkColorScheme = darkColorScheme(
    primary = NetCyanElectric,
    onPrimary = NetBlack,
    primaryContainer = NetCyanContainer,
    onPrimaryContainer = NetCyanSoft,
    secondary = NetGreySilver,
    onSecondary = NetBlack,
    secondaryContainer = NetGraphite,
    onSecondaryContainer = NetWhite,
    tertiary = NetCyanDeep,
    onTertiary = NetBlack,
    background = NetBlack,
    onBackground = NetWhite,
    surface = NetObsidian,
    onSurface = NetWhite,
    surfaceVariant = NetCarbon,
    onSurfaceVariant = NetGreySilver,
    surfaceContainerLow = NetObsidian,
    surfaceContainer = NetCarbon,
    surfaceContainerHigh = NetGraphite,
    outline = NetSlateBorder,
    outlineVariant = NetGreyMuted,
    error = NetAlertRed,
    onError = NetWhite,
)

private val CyberLightColorScheme = lightColorScheme(
    primary = NetLightCyan,
    onPrimary = NetWhite,
    primaryContainer = NetLightCyanContainer,
    onPrimaryContainer = NetBlack,
    secondary = NetLightTextSecondary,
    onSecondary = NetWhite,
    secondaryContainer = NetLightSurfaceVariant,
    onSecondaryContainer = NetLightTextPrimary,
    tertiary = NetCyanDeep,
    onTertiary = NetBlack,
    background = NetLightBackground,
    onBackground = NetLightTextPrimary,
    surface = NetLightSurface,
    onSurface = NetLightTextPrimary,
    surfaceVariant = NetLightSurfaceVariant,
    onSurfaceVariant = NetLightTextSecondary,
    surfaceContainerLow = NetLightSurface,
    surfaceContainer = NetLightBackground,
    surfaceContainerHigh = NetLightSurfaceVariant,
    outline = NetLightBorder,
    outlineVariant = NetGreyMuted,
    error = NetAlertRed,
    onError = NetWhite,
)

private val FrutigerAeroDarkColorScheme = darkColorScheme(
    primary = AeroSkyCyan,
    onPrimary = AeroDarkBg,
    primaryContainer = AeroDarkContainer,
    onPrimaryContainer = AeroIceWhite,
    secondary = AeroAquaMint,
    onSecondary = AeroDarkBg,
    secondaryContainer = AeroDarkElevated,
    onSecondaryContainer = AeroIceWhite,
    tertiary = AeroAquaMint,
    onTertiary = AeroDarkBg,
    background = AeroDarkBg,
    onBackground = AeroIceWhite,
    surface = AeroDarkSurface,
    onSurface = AeroIceWhite,
    surfaceVariant = AeroDarkCard,
    onSurfaceVariant = AeroIceMuted,
    surfaceContainerLow = AeroDarkSurface,
    surfaceContainer = AeroDarkCard,
    surfaceContainerHigh = AeroDarkElevated,
    outline = AeroDarkBorder,
    outlineVariant = AeroIceMuted,
    error = NetAlertRed,
    onError = NetWhite,
)

private val FrutigerAeroLightColorScheme = lightColorScheme(
    primary = AeroCerulean,
    onPrimary = Color.White,
    primaryContainer = AeroLightContainer,
    onPrimaryContainer = AeroInk,
    secondary = AeroEmerald,
    onSecondary = Color.White,
    secondaryContainer = AeroLightVariant,
    onSecondaryContainer = AeroInk,
    tertiary = AeroEmerald,
    onTertiary = Color.White,
    background = AeroLightBg,
    onBackground = AeroInk,
    surface = AeroLightSurface,
    onSurface = AeroInk,
    surfaceVariant = AeroLightVariant,
    onSurfaceVariant = AeroInkMuted,
    surfaceContainerLow = AeroLightSurface,
    surfaceContainer = AeroLightCard,
    surfaceContainerHigh = AeroLightVariant,
    outline = AeroLightBorder,
    outlineVariant = AeroInkMuted,
    error = NetAlertRed,
    onError = Color.White,
)

private val RetroDarkColorScheme = darkColorScheme(
    primary = RetroAmber,
    onPrimary = RetroDarkBg,
    primaryContainer = RetroDarkContainer,
    onPrimaryContainer = RetroAmber,
    secondary = RetroPhosphorGreen,
    onSecondary = RetroDarkBg,
    secondaryContainer = RetroDarkElevated,
    onSecondaryContainer = RetroCreamText,
    tertiary = RetroPhosphorGreen,
    onTertiary = RetroDarkBg,
    background = RetroDarkBg,
    onBackground = RetroCreamText,
    surface = RetroDarkSurface,
    onSurface = RetroCreamText,
    surfaceVariant = RetroDarkCard,
    onSurfaceVariant = RetroMutedText,
    surfaceContainerLow = RetroDarkSurface,
    surfaceContainer = RetroDarkCard,
    surfaceContainerHigh = RetroDarkElevated,
    outline = RetroDarkBorder,
    outlineVariant = RetroMutedText,
    error = NetAlertRed,
    onError = RetroDarkBg,
)

private val RetroLightColorScheme = lightColorScheme(
    primary = RetroTeal,
    onPrimary = RetroLightSurface,
    primaryContainer = RetroLightContainer,
    onPrimaryContainer = RetroInk,
    secondary = RetroBurntOrange,
    onSecondary = RetroLightSurface,
    secondaryContainer = RetroLightVariant,
    onSecondaryContainer = RetroInk,
    tertiary = RetroBurntOrange,
    onTertiary = RetroLightSurface,
    background = RetroLightBg,
    onBackground = RetroInk,
    surface = RetroLightSurface,
    onSurface = RetroInk,
    surfaceVariant = RetroLightVariant,
    onSurfaceVariant = RetroInkMuted,
    surfaceContainerLow = RetroLightSurface,
    surfaceContainer = RetroLightSurface,
    surfaceContainerHigh = RetroLightVariant,
    outline = RetroLightBorder,
    outlineVariant = RetroInkMuted,
    error = NetAlertRed,
    onError = Color.White,
)

private val MinimalismDarkColorScheme = darkColorScheme(
    primary = MinimalDarkPrimary,
    onPrimary = MinimalDarkBg,
    primaryContainer = MinimalDarkContainer,
    onPrimaryContainer = MinimalDarkPrimary,
    secondary = MinimalDarkSecondary,
    onSecondary = MinimalDarkBg,
    secondaryContainer = MinimalDarkElevated,
    onSecondaryContainer = MinimalDarkPrimary,
    tertiary = MinimalDarkSecondary,
    onTertiary = MinimalDarkBg,
    background = MinimalDarkBg,
    onBackground = MinimalDarkPrimary,
    surface = MinimalDarkSurface,
    onSurface = MinimalDarkPrimary,
    surfaceVariant = MinimalDarkCard,
    onSurfaceVariant = MinimalDarkSecondary,
    surfaceContainerLow = MinimalDarkSurface,
    surfaceContainer = MinimalDarkCard,
    surfaceContainerHigh = MinimalDarkElevated,
    outline = MinimalDarkBorder,
    outlineVariant = MinimalDarkSecondary,
    error = NetAlertRed,
    onError = Color.White,
)

private val MinimalismLightColorScheme = lightColorScheme(
    primary = MinimalLightPrimary,
    onPrimary = Color.White,
    primaryContainer = MinimalLightContainer,
    onPrimaryContainer = MinimalLightPrimary,
    secondary = MinimalLightSecondary,
    onSecondary = Color.White,
    secondaryContainer = MinimalLightVariant,
    onSecondaryContainer = MinimalLightPrimary,
    tertiary = MinimalLightSecondary,
    onTertiary = Color.White,
    background = MinimalLightBg,
    onBackground = MinimalLightPrimary,
    surface = MinimalLightSurface,
    onSurface = MinimalLightPrimary,
    surfaceVariant = MinimalLightVariant,
    onSurfaceVariant = MinimalLightSecondary,
    surfaceContainerLow = MinimalLightSurface,
    surfaceContainer = MinimalLightSurface,
    surfaceContainerHigh = MinimalLightVariant,
    outline = MinimalLightBorder,
    outlineVariant = MinimalLightSecondary,
    error = NetAlertRed,
    onError = Color.White,
)

private val EleganceDarkColorScheme = darkColorScheme(
    primary = EleganceChampagneGold,
    onPrimary = EleganceDarkBg,
    primaryContainer = EleganceDarkContainer,
    onPrimaryContainer = EleganceChampagneGold,
    secondary = EleganceRoseGold,
    onSecondary = EleganceDarkBg,
    secondaryContainer = EleganceDarkElevated,
    onSecondaryContainer = EleganceIvory,
    tertiary = EleganceRoseGold,
    onTertiary = EleganceDarkBg,
    background = EleganceDarkBg,
    onBackground = EleganceIvory,
    surface = EleganceDarkSurface,
    onSurface = EleganceIvory,
    surfaceVariant = EleganceDarkCard,
    onSurfaceVariant = EleganceTaupe,
    surfaceContainerLow = EleganceDarkSurface,
    surfaceContainer = EleganceDarkCard,
    surfaceContainerHigh = EleganceDarkElevated,
    outline = EleganceDarkBorder,
    outlineVariant = EleganceTaupe,
    error = NetAlertRed,
    onError = Color.White,
)

private val EleganceLightColorScheme = lightColorScheme(
    primary = EleganceBurnishedGold,
    onPrimary = Color.White,
    primaryContainer = EleganceLightContainer,
    onPrimaryContainer = EleganceEspresso,
    secondary = EleganceWarmBronze,
    onSecondary = Color.White,
    secondaryContainer = EleganceLightVariant,
    onSecondaryContainer = EleganceEspresso,
    tertiary = EleganceWarmBronze,
    onTertiary = Color.White,
    background = EleganceLightBg,
    onBackground = EleganceEspresso,
    surface = EleganceLightSurface,
    onSurface = EleganceEspresso,
    surfaceVariant = EleganceLightVariant,
    onSurfaceVariant = EleganceEspressoMuted,
    surfaceContainerLow = EleganceLightSurface,
    surfaceContainer = EleganceLightSurface,
    surfaceContainerHigh = EleganceLightVariant,
    outline = EleganceLightBorder,
    outlineVariant = EleganceEspressoMuted,
    error = NetAlertRed,
    onError = Color.White,
)

private val NetComIncognitoColorScheme = darkColorScheme(
    primary = IncognitoCyan,
    onPrimary = IncognitoBlack,
    primaryContainer = Color(0xFF0E2930),
    onPrimaryContainer = NetWhite,
    secondary = NetGreySilver,
    onSecondary = IncognitoBlack,
    secondaryContainer = IncognitoSurfaceElevated,
    onSecondaryContainer = NetWhite,
    tertiary = NetCyanSoft,
    onTertiary = IncognitoBlack,
    background = IncognitoBlack,
    onBackground = NetWhite,
    surface = IncognitoSurface,
    onSurface = NetWhite,
    surfaceVariant = IncognitoSurfaceElevated,
    onSurfaceVariant = NetGreySilver,
    surfaceContainerLow = IncognitoSurface,
    surfaceContainer = IncognitoSurfaceElevated,
    surfaceContainerHigh = NetGraphite,
    outline = NetSlateBorder,
    outlineVariant = NetGreyMuted,
    error = NetAlertRed,
    onError = NetWhite,
)

fun colorSchemeForTheme(theme: BrowserTheme, darkTheme: Boolean): ColorScheme = when (theme) {
    BrowserTheme.CYBER -> if (darkTheme) CyberDarkColorScheme else CyberLightColorScheme
    BrowserTheme.FRUTIGER_AERO -> if (darkTheme) FrutigerAeroDarkColorScheme else FrutigerAeroLightColorScheme
    BrowserTheme.RETRO -> if (darkTheme) RetroDarkColorScheme else RetroLightColorScheme
    BrowserTheme.MINIMALISM -> if (darkTheme) MinimalismDarkColorScheme else MinimalismLightColorScheme
    BrowserTheme.ELEGANCE -> if (darkTheme) EleganceDarkColorScheme else EleganceLightColorScheme
}

fun shapesForTheme(theme: BrowserTheme): Shapes = when (theme) {
    BrowserTheme.CYBER -> Shapes(
        small = RoundedCornerShape(10.dp),
        medium = RoundedCornerShape(16.dp),
        large = RoundedCornerShape(22.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )
    BrowserTheme.FRUTIGER_AERO -> Shapes(
        small = RoundedCornerShape(16.dp),
        medium = RoundedCornerShape(22.dp),
        large = RoundedCornerShape(28.dp),
        extraLarge = RoundedCornerShape(34.dp),
    )
    BrowserTheme.RETRO -> Shapes(
        small = RoundedCornerShape(2.dp),
        medium = RoundedCornerShape(4.dp),
        large = RoundedCornerShape(6.dp),
        extraLarge = RoundedCornerShape(8.dp),
    )
    BrowserTheme.MINIMALISM -> Shapes(
        small = RoundedCornerShape(6.dp),
        medium = RoundedCornerShape(10.dp),
        large = RoundedCornerShape(14.dp),
        extraLarge = RoundedCornerShape(18.dp),
    )
    BrowserTheme.ELEGANCE -> Shapes(
        small = RoundedCornerShape(12.dp),
        medium = RoundedCornerShape(18.dp),
        large = RoundedCornerShape(24.dp),
        extraLarge = RoundedCornerShape(28.dp),
    )
}

fun extrasForTheme(theme: BrowserTheme, darkTheme: Boolean): NetComThemeExtras = when (theme) {
    BrowserTheme.CYBER -> NetComThemeExtras(
        theme = theme,
        isDark = darkTheme,
        cardCornerRadius = 18.dp,
        heroCornerRadius = 24.dp,
        pillCornerRadius = 14.dp,
        borderWidth = 1.dp,
        glossySheenAlpha = 0f,
    )
    BrowserTheme.FRUTIGER_AERO -> NetComThemeExtras(
        theme = theme,
        isDark = darkTheme,
        cardCornerRadius = 24.dp,
        heroCornerRadius = 30.dp,
        pillCornerRadius = 22.dp,
        borderWidth = 1.25.dp,
        glossySheenAlpha = if (darkTheme) 0.14f else 0.45f,
    )
    BrowserTheme.RETRO -> NetComThemeExtras(
        theme = theme,
        isDark = darkTheme,
        cardCornerRadius = 4.dp,
        heroCornerRadius = 6.dp,
        pillCornerRadius = 3.dp,
        borderWidth = 1.5.dp,
        glossySheenAlpha = 0f,
    )
    BrowserTheme.MINIMALISM -> NetComThemeExtras(
        theme = theme,
        isDark = darkTheme,
        cardCornerRadius = 10.dp,
        heroCornerRadius = 14.dp,
        pillCornerRadius = 8.dp,
        borderWidth = 0.75.dp,
        glossySheenAlpha = 0f,
    )
    BrowserTheme.ELEGANCE -> NetComThemeExtras(
        theme = theme,
        isDark = darkTheme,
        cardCornerRadius = 18.dp,
        heroCornerRadius = 24.dp,
        pillCornerRadius = 16.dp,
        borderWidth = 1.dp,
        glossySheenAlpha = 0.06f,
    )
}

data class ThemePreviewPalette(
    val background: Color,
    val surface: Color,
    val accent: Color,
    val secondary: Color,
)

fun previewPaletteForTheme(theme: BrowserTheme, darkTheme: Boolean): ThemePreviewPalette {
    val scheme = colorSchemeForTheme(theme, darkTheme)
    return ThemePreviewPalette(
        background = scheme.background,
        surface = scheme.surfaceContainer,
        accent = scheme.primary,
        secondary = scheme.secondary,
    )
}

@Composable
fun NetComTheme(
    browserTheme: BrowserTheme = BrowserTheme.CYBER,
    darkTheme: Boolean = true,
    isIncognito: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = if (isIncognito) {
        NetComIncognitoColorScheme
    } else {
        colorSchemeForTheme(browserTheme, darkTheme)
    }

    val typography = typographyForTheme(browserTheme)
    val shapes = shapesForTheme(browserTheme)
    val extras = extrasForTheme(browserTheme, darkTheme || isIncognito)

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                val useDarkIcons = !darkTheme && !isIncognito
                controller.isAppearanceLightStatusBars = useDarkIcons
                controller.isAppearanceLightNavigationBars = useDarkIcons
            }
        }
    }

    CompositionLocalProvider(LocalNetComThemeExtras provides extras) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content,
        )
    }
}
