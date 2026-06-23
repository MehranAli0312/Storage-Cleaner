package com.example.alldoccompose.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider

private val DarkColorPalette = darkColorScheme(
    primary = AppMainColor,
    primaryContainer = AppSecondaryColor,
    secondary = StrokeColorDark,
    secondaryContainer = CardBackgroundDark,
    background = BackgroundDark,
    surface = TextColorDark,
    error = Red,
    onPrimary = CardBorderDark,
    onSecondary = CapabilitiesBackgroundDark,
    onSurface = InactiveInputDark,
    onBackground = MessageBackgroundDark
)

private val LightColorPalette = lightColorScheme(
    primary = AppMainColor,
    primaryContainer = AppSecondaryColor,
    secondary = StrokeColor,
    secondaryContainer = CardBackground,
    background = Background,
    surface = TextColor,
    error = Red,
    onPrimary = CardBorder,
    onSecondary = CapabilitiesBackground,
    onSurface = InactiveInput,
    onBackground = MessageBackground
)

@Composable
fun MyAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        DarkColorPalette
    } else {
        LightColorPalette
    }

    val typography = if (darkTheme) {
        TypographyDark
    } else {
        Typography
    }

    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(LocalExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme, typography = typography, shapes = shapes, content = content
        )
    }
}

