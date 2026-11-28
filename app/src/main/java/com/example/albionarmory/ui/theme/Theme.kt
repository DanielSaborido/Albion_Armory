package com.example.albionarmory.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val DarkColorScheme = darkColorScheme(
    primary = AlbionRedLight,
    onPrimary = DarkBackground,

    secondary = AlbionRed,
    onSecondary = DarkText,

    tertiary = AlbionRedDark,
    onTertiary = DarkText,

    background = DarkBackground,
    onBackground = DarkText,

    surface = DarkSurface,
    onSurface = DarkText,

    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkTextSecondary,

    error = AlbionError
)

private val LightColorScheme = lightColorScheme(
    primary = AlbionRedDark,
    onPrimary = LightSurface,

    secondary = AlbionRed,
    onSecondary = LightSurface,

    tertiary = AlbionBurgundy,
    onTertiary = LightSurface,

    background = LightBackground,
    onBackground = LightText,

    surface = LightSurface,
    onSurface = LightText,

    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,

    error = AlbionError
)

@Composable
fun AlbionArmoryTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorScheme
    } else {
        LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}