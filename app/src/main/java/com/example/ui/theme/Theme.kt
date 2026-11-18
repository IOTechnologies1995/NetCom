package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat

private val NetComDarkColorScheme = darkColorScheme(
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

private val NetComIncognitoColorScheme = darkColorScheme(
    primary = IncognitoCyan,
    onPrimary = IncognitoBlack,
    primaryContainer = ColorTokens.IncognitoContainer,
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

private object ColorTokens {
    val IncognitoContainer = androidx.compose.ui.graphics.Color(0xFF0E2930)
}

private val NetComLightColorScheme = lightColorScheme(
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

val NetComShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp),
)

@Composable
fun NetComTheme(
    darkTheme: Boolean = true,
    isIncognito: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        isIncognito -> NetComIncognitoColorScheme
        darkTheme -> NetComDarkColorScheme
        else -> NetComLightColorScheme
    }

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

    MaterialTheme(
        colorScheme = colorScheme,
        typography = NetComTypography,
        shapes = NetComShapes,
        content = content,
    )
}
