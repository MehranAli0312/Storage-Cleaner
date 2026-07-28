package com.example.alldoccompose.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * Material 3 color schemes built from brand seeds [AppMainColor] / [AppSecondaryColor].
 *
 * Role mapping (stable for existing screens):
 * - primary / onPrimary — CTAs, accents
 * - primaryContainer — soft brand tint chips / highlights
 * - secondaryContainer — cards / grouped surfaces
 * - background — screen canvas
 * - onBackground — primary content color on canvas (default LocalContentColor)
 * - surface — primary text / icon tint (app convention used widely)
 * - onSurface — secondary / muted text
 * - surfaceVariant — tertiary fills (message / muted panels)
 *
 * For app-only tokens (placeholders, soft accents), use [AppTheme.extendedColors].
 */
private val DarkColorPalette = darkColorScheme(
    primary = AppMainColor,
    onPrimary = White,
    primaryContainer = PrimaryContainerDark,
    onPrimaryContainer = OnPrimaryContainerDark,
    secondary = StrokeColorDark,
    onSecondary = TextColorDark,
    secondaryContainer = CardBackgroundDark,
    onSecondaryContainer = TextColorDark,
    tertiary = AppSecondaryColor,
    onTertiary = TextColorDark,
    background = BackgroundDark,
    onBackground = TextColorDark,
    surface = TextColorDark,
    onSurface = InactiveInputDark,
    surfaceVariant = MessageBackgroundDark,
    onSurfaceVariant = InactiveInputDark,
    outline = StrokeColorDark,
    error = Red,
    onError = White,
)

private val LightColorPalette = lightColorScheme(
    primary = AppMainColor,
    onPrimary = White,
    primaryContainer = AppSecondaryColor,
    onPrimaryContainer = TextColor,
    secondary = StrokeColor,
    onSecondary = TextColor,
    secondaryContainer = CardBackground,
    onSecondaryContainer = TextColor,
    tertiary = AppSecondaryColor,
    onTertiary = TextColor,
    background = Background,
    onBackground = TextColor,
    surface = TextColor,
    onSurface = InactiveInput,
    surfaceVariant = MessageBackground,
    onSurfaceVariant = InactiveInput,
    outline = StrokeColor,
    error = Red,
    onError = White,
)

@Composable
fun MyAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorPalette else LightColorPalette
    val typography = if (darkTheme) TypographyDark else Typography
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors

    CompositionLocalProvider(
        LocalExtendedColors provides extendedColors,
        // Default content (Text/Icon without explicit color) = primary readable text
        LocalContentColor provides colorScheme.onBackground,
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typography,
            shapes = shapes,
            content = content,
        )
    }
}

/** Convenience accessors — prefer these over importing Color.kt tokens in screens. */
object AppTheme {
    val extendedColors: ExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalExtendedColors.current

    val colorScheme
        @Composable
        @ReadOnlyComposable
        get() = MaterialTheme.colorScheme
}
