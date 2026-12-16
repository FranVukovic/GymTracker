package com.example.gymtracker.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

// Red is only used through primary (the + button, selected states)
// and outline (card borders). Everything else is gray.

private val DarkColorScheme = darkColorScheme(
    primary = DarkRed,
    onPrimary = White,
    primaryContainer = DarkSurfaceVariant,
    onPrimaryContainer = DarkOnText,
    secondary = DarkMutedGray,
    onSecondary = DarkBackground,
    secondaryContainer = DarkSurfaceVariant,
    onSecondaryContainer = DarkOnText,
    tertiary = DarkMutedGray,
    onTertiary = DarkBackground,
    tertiaryContainer = DarkSurfaceVariant,
    onTertiaryContainer = DarkOnText,
    background = DarkBackground,
    onBackground = DarkOnText,
    surface = DarkSurface,
    onSurface = DarkOnText,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkMutedGray,
    surfaceContainerLowest = DarkSurface,
    surfaceContainerLow = DarkSurface,
    surfaceContainer = DarkSurface,
    surfaceContainerHigh = DarkSurfaceVariant,
    surfaceContainerHighest = DarkSurfaceVariant,
    outline = DarkRed,
    outlineVariant = DarkSurfaceVariant
)

private val LightColorScheme = lightColorScheme(
    primary = LightRed,
    onPrimary = White,
    primaryContainer = LightSurfaceVariant,
    onPrimaryContainer = LightOnText,
    secondary = LightMutedGray,
    onSecondary = White,
    secondaryContainer = LightSurfaceVariant,
    onSecondaryContainer = LightOnText,
    tertiary = LightMutedGray,
    onTertiary = White,
    tertiaryContainer = LightSurfaceVariant,
    onTertiaryContainer = LightOnText,
    background = LightBackground,
    onBackground = LightOnText,
    surface = LightSurface,
    onSurface = LightOnText,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightMutedGray,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightSurface,
    surfaceContainer = LightSurface,
    surfaceContainerHigh = LightSurfaceVariant,
    surfaceContainerHighest = LightSurfaceVariant,
    outline = LightRed,
    outlineVariant = LightSurfaceVariant
)

// The app's custom theme: colors + shapes + typography in one place.
// Dynamic (wallpaper) color is intentionally not used.
@Composable
fun GymTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        shapes = GymShapes,
        typography = Typography,
        content = content
    )
}
