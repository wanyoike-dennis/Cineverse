package com.inventsolutions.cineverse.core.designsystem.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val CineverseDarkColorScheme = darkColorScheme(
    primary = CineversePrimary,
    onPrimary = CineverseBackground,
    secondary = CineverseSecondary,
    onSecondary = CineverseBackground,
    tertiary = CineverseAccent,
    background = CineverseBackground,
    onBackground = CineverseTextPrimary,
    surface = CineverseSurface,
    onSurface = CineverseTextPrimary,
    surfaceVariant = CineverseSurfaceVariant,
    onSurfaceVariant = CineverseTextSecondary
)

@Composable
fun CineverseTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = CineverseDarkColorScheme,
        typography = Typography,
        content = content
    )
}
