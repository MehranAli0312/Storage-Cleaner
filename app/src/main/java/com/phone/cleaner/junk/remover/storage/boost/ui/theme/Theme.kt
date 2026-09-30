package com.phone.cleaner.junk.remover.storage.boost.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.example.ads.compose.AdSlotColors
import com.example.ads.compose.LocalAdSlotColors

private const val FIXED_FONT_SCALE = 1f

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
    tertiaryContainer = SoftAccentSecondaryDark,
    onTertiaryContainer = OnSoftAccentSecondaryDark,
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

private val DarkAdSlotColors = AdSlotColors(
    container = CardBackgroundDark,
    headline = TextColorDark,
    body = InactiveInputDark,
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
    tertiaryContainer = SoftAccentSecondaryLight,
    onTertiaryContainer = OnSoftAccentSecondaryLight,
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

private val LightAdSlotColors = AdSlotColors(
    container = CardBackground,
    headline = TextColor,
    body = InactiveInput,
)

@Composable
fun MyAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colorScheme = if (darkTheme) DarkColorPalette else LightColorPalette
    val typography = if (darkTheme) TypographyDark else Typography
    val extendedColors = if (darkTheme) DarkExtendedColors else LightExtendedColors
    val adSlotColors = if (darkTheme) DarkAdSlotColors else LightAdSlotColors
    val systemDensity = LocalDensity.current
    val fixedFontScaleDensity = remember(systemDensity.density) {
        Density(density = systemDensity.density, fontScale = FIXED_FONT_SCALE)
    }

    CompositionLocalProvider(
        LocalDensity provides fixedFontScaleDensity,

        LocalExtendedColors provides extendedColors,
        LocalAdSlotColors provides adSlotColors,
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
