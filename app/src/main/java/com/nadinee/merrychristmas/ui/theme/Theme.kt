package com.nadinee.merrychristmas.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val MerryChristmasDarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    tertiary = DarkTertiary,
    onTertiary = DarkOnTertiary,
    background = MidnightSky,
    onBackground = DarkOnBackground,
    surface = MidnightSky,
    onSurface = DarkOnSurface,
    surfaceVariant = SurfaceContainerLow,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutlineVariant
)

@Composable
fun MerryChristmasTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = MerryChristmasDarkColorScheme,
        typography = MerryChristmasTypography,
        content = content
    )
}
