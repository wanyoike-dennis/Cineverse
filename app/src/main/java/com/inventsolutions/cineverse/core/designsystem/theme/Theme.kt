package com.inventsolutions.cineverse.core.designsystem.theme

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.inventsolutions.cineverse.core.preferences.ThemeMode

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

private val CineverseLightColorScheme = lightColorScheme(
    primary = Color(0xFFB85C00),
    onPrimary = Color.White,
    secondary = Color(0xFF087E70),
    onSecondary = Color.White,
    tertiary = Color(0xFF9A5A00),
    background = Color(0xFFF6F7FC),
    onBackground = Color(0xFF171B2B),
    surface = Color.White,
    onSurface = Color(0xFF171B2B),
    surfaceVariant = Color(0xFFE8EAF3),
    onSurfaceVariant = Color(0xFF555D70)
)

@Composable
fun CineverseTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val useDarkTheme = when (themeMode) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }
    val colorScheme = if (useDarkTheme) CineverseDarkColorScheme else CineverseLightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            content = content
        )
    }
}
