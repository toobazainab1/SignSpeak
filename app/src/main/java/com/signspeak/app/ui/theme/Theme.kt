package com.signspeak.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Teal500,
    onPrimary = Color.White,
    primaryContainer = Teal100,
    onPrimaryContainer = Navy900,
    secondary = Navy900,
    onSecondary = Color.White,
    background = Surface50,
    onBackground = Ink900,
    surface = Color.White,
    onSurface = Ink900,
    onSurfaceVariant = Ink500,
    outline = Outline200,
    error = ErrorRed
)

private val DarkColors = darkColorScheme(
    primary = Teal300,
    onPrimary = Navy900,
    primaryContainer = Navy700,
    onPrimaryContainer = Teal100,
    secondary = Teal100,
    onSecondary = Navy900,
    background = DarkBackground,
    onBackground = DarkInk,
    surface = DarkSurface,
    onSurface = DarkInk,
    onSurfaceVariant = DarkInkMuted,
    outline = DarkOutline,
    error = ErrorRed
)

@Composable
fun SignSpeakTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
