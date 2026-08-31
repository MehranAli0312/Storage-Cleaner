package com.phone.cleaner.junk.remover.storage.boost.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

/**
 * App-specific colors that don't map cleanly to Material 3 ColorScheme roles.
 * Access via [AppTheme.extendedColors] so new screens stay theme-aware.
 */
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
)

val LocalExtendedColors = staticCompositionLocalOf { LightExtendedColors }
