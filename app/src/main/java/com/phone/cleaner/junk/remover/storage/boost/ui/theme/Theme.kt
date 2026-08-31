package com.phone.cleaner.junk.remover.storage.boost.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable

/**
 * Material 3 roles (light / dark):
 * - [background] — screen content (#F1F4FD / #080B0F)
 * - [surface] — app bar & bottom bar chrome (#FDFDFD / #0F1216)
 * - [secondaryContainer] — generic cards on content background
 * - [onBackground] / [onSurface] — primary text
 * - [onSurfaceVariant] — secondary / muted text
 * Brand [primary] / [tertiary] stay constant across themes.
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
    onTertiary = White,
    background = BackgroundDark,
    onBackground = TextColorDark,
    surface = SurfaceBarDark,
    onSurface = TextColorDark,
    surfaceVariant = MessageBackgroundDark,
    onSurfaceVariant = InactiveInputDark,
    outline = StrokeColorDark,
    error = Red,
    onError = White,
)

private val LightColorPalette = lightColorScheme(
    primary = AppMainColor,
    onPrimary = White,
    primaryContainer = SoftAccentLight,
    onPrimaryContainer = OnSoftAccentLight,
    secondary = StrokeColor,
    onSecondary = TextColor,
    secondaryContainer = CardBackground,
    onSecondaryContainer = TextColor,
    tertiary = AppSecondaryColor,
    onTertiary = White,
    background = Background,
    onBackground = TextColor,
    surface = SurfaceBar,
    onSurface = TextColor,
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
