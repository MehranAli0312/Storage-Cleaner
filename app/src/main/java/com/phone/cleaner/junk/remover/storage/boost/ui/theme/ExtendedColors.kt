package com.phone.cleaner.junk.remover.storage.boost.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

@Immutable
data class ExtendedColors(
    val mutedBackground: Color,
    val softAccent: Color,
    val onSoftAccent: Color,
    val onSoftAccentMuted: Color,
    val mediaPlaceholder: Color,
    val stroke: Color,
    val cardBorder: Color,
    val checkboxUnchecked: Color,
    val accentOrange: Color,
    val onAccentOrange: Color,
    val softAccentOrange: Color,
    val onSoftAccentOrange: Color,
    val accentGreen: Color,
    val onAccentGreen: Color,
    val softAccentGreen: Color,
    val onSoftAccentGreen: Color,
)

val LightExtendedColors = ExtendedColors(
    mutedBackground = GrayLightBG,
    softAccent = SoftAccentLight,
    onSoftAccent = OnSoftAccentLight,
    onSoftAccentMuted = OnSoftAccentMutedLight,
    mediaPlaceholder = MediaPlaceholderLight,
    stroke = StrokeColor,
    cardBorder = CardBorder,
    checkboxUnchecked = CheckboxUncheckedLight,
    accentOrange = Orange,
    onAccentOrange = White,
    softAccentOrange = SoftAccentOrangeLight,
    onSoftAccentOrange = OnSoftAccentOrangeLight,
    accentGreen = Green,
    onAccentGreen = White,
    softAccentGreen = SoftAccentGreenLight,
    onSoftAccentGreen = OnSoftAccentGreenLight,
)

val DarkExtendedColors = ExtendedColors(
    mutedBackground = GrayDarkBG,
    softAccent = SoftAccentDark,
    onSoftAccent = OnSoftAccentDark,
    onSoftAccentMuted = OnSoftAccentMutedDark,
    mediaPlaceholder = MediaPlaceholderDark,
    stroke = StrokeColorDark,
    cardBorder = CardBorderDark,
    checkboxUnchecked = CheckboxUncheckedDark,
    accentOrange = Orange,
    onAccentOrange = White,
    softAccentOrange = SoftAccentOrangeDark,
    onSoftAccentOrange = OnSoftAccentOrangeDark,
    accentGreen = Green,
    onAccentGreen = White,
    softAccentGreen = SoftAccentGreenDark,
    onSoftAccentGreen = OnSoftAccentGreenDark,
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }
