package com.example.alldoccompose.ui.theme

import androidx.compose.ui.graphics.Color

val Black = Color(0xFF000000)
val White = Color(0xFFFFFFFF)

/**
 * Brand seed colors — shared across light & dark.
 * Prefer MaterialTheme.colorScheme.primary / primaryContainer in UI.
 */

val AppMainColor = Color(0xFF059669)
val AppSecondaryColor = Color(0xFF6EE7B7)

// ── Light ────────────────────────────────────────────────────────────────────
val Background = Color(0xFFFFFFFF)
val StrokeColor = Color(0xFFEFEFEF)
val TextColor = Color(0xFF212121)
val InactiveInput = Color(0xFF949494)
val MessageBackground = Color(0xFFF5F5F5)
val CardBackground = Color(0xFFFAFAFA)
val CardBorder = Color(0xFFEBEBEB)
val CapabilitiesBackground = Color(0xFFF4F4F4)
val Red = Color(0xFFFD434C)
val GrayLightBG = Color(0xFFEDF0F6)
val SoftAccentLight = Color(0xFFECFDF5)
val OnSoftAccentLight = Color(0xFF065F46)
val OnSoftAccentMutedLight = Color(0xFF54756A)
val MediaPlaceholderLight = Color(0xFFDDDDDD)
val CheckboxUncheckedLight = Color(0xFF9E9E9E)

// ── Dark ─────────────────────────────────────────────────────────────────────
val BackgroundDark = Color(0xFF121417)
val StrokeColorDark = Color(0xFF35383F)
val TextColorDark = Color(0xFFFFFFFF)
val CardBackgroundDark = Color(0xFF1C1F26)
val CardBorderDark = Color(0xFF36383F)
val CapabilitiesBackgroundDark = Color(0xFF1F222A)
val InactiveInputDark = Color(0xFFB0B3B8)
val MessageBackgroundDark = Color(0xFF2A2E36)
val GrayDarkBG = Color(0xFF1A1D24)
/** Soft green panel — clearly lifted from dark background. */
val SoftAccentDark = Color(0xFF064E3B)
val OnSoftAccentDark = Color(0xFFD1FAE5)
val OnSoftAccentMutedDark = Color(0xFF6EE7B7)
val MediaPlaceholderDark = Color(0xFF3A3F4A)
val CheckboxUncheckedDark = Color(0xFFD0D4DB)
/** Dark-mode filled primary container (tinted from brand green). */
val PrimaryContainerDark = Color(0xFF064E3B)
val OnPrimaryContainerDark = Color(0xFF6EE7B7)

// Legacy aliases (splash gradients removed from screens; kept for any residual refs)
val SplashGradientTop = SoftAccentLight
val SplashGradientBottom = Background
val SplashGradientTopDark = SoftAccentDark
val SplashGradientBottomDark = BackgroundDark
