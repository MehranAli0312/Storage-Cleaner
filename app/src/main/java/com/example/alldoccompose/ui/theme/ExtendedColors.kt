package com.example.alldoccompose.ui.theme

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class ExtendedColors(
    val splashGradientTop: Color,
    val splashGradientBottom: Color,
    val grayBackground: Color,
)

val LightExtendedColors = ExtendedColors(
    splashGradientTop = SplashGradientTop,
    splashGradientBottom = SplashGradientBottom,
    grayBackground = GrayLightBG,
)

val DarkExtendedColors = ExtendedColors(
    splashGradientTop = SplashGradientTopDark,
    splashGradientBottom = SplashGradientBottomDark,
    grayBackground = GrayDarkBG,
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }

object AppTheme {
    val extendedColors: ExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalExtendedColors.current
}
