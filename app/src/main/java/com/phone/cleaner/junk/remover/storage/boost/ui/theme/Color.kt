package com.phone.cleaner.junk.remover.storage.boost.ui.theme

import androidx.compose.ui.graphics.Color

val GrayGeneric = Color(0xFF6B7088)
val White = Color(0xFFFFFFFF)

/**
 * Brand seed colors — shared across light & dark.
 * Prefer MaterialTheme.colorScheme.primary / tertiary / primaryContainer in UI.
 */

val AppMainColor = Color(0xFF077EFC)
val AppSecondaryColor = Color(0xFFC445FE)

// Soft primary-container tints (not the vibrant secondary brand color)
val SoftAccentLight = Color(0xFFE6F1FF)
val OnSoftAccentLight = Color(0xFF0557B0)
val SoftAccentDark = Color(0xFF0557B0)
val OnSoftAccentDark = Color(0xFFE6F1FF)
val PrimaryContainerDark = Color(0xFF0557B0)
val OnPrimaryContainerDark = Color(0xFFE6F1FF)

// ── Light ────────────────────────────────────────────────────────────────────
/** App bar / bottom bar chrome */
val SurfaceBar = Color(0xFFFDFDFD)

/** Screen content background (common across screens) */
val Background = Color(0xFFF1F4FD)

/** Cards / elevated surfaces on [Background] */
val CardBackground = Color(0xFFFDFDFD)
val StrokeColor = Color(0xFFEFEFEF)
val TextColor = Color(0xFF212121)
val InactiveInput = Color(0xFF949494)
val MessageBackground = Color(0xFFF5F5F5)
val CardBorder = Color(0xFFEBEBEB)
val CapabilitiesBackground = Color(0xFFF4F4F4)
val Red = Color(0xFFFD434C)
val GrayLightBG = Color(0xFFEDF0F6)
val OnSoftAccentMutedLight = Color(0xFF5F6368)
val MediaPlaceholderLight = Color(0xFFDDDDDD)

val CheckboxUncheckedLight = Color(0xFF9E9E9E)

// ── Dark ─────────────────────────────────────────────────────────────────────
/** App bar / bottom bar chrome */
val SurfaceBarDark = Color(0xFF0F1216)

/** Screen content background (common across screens) */
val BackgroundDark = Color(0xFF080B0F)

/** Cards / elevated surfaces on [BackgroundDark] */
val CardBackgroundDark = Color(0xFF0F1216)
val StrokeColorDark = Color(0xFF35383F)
val TextColorDark = Color(0xFFFFFFFF)
val CardBorderDark = Color(0xFF36383F)
val CapabilitiesBackgroundDark = Color(0xFF1F222A)
val InactiveInputDark = Color(0xFFB0B3B8)
val MessageBackgroundDark = Color(0xFF1A1E24)
val GrayDarkBG = Color(0xFF0C1014)
val OnSoftAccentMutedDark = Color(0xFFE6F1FF)
val MediaPlaceholderDark = Color(0xFF3A3F4A)

val CheckboxUncheckedDark = Color(0xFFD0D4DB)

// Legacy aliases (splash gradients removed from screens; kept for any residual refs)
val SplashGradientTop = SoftAccentLight
val SplashGradientBottom = Background
val SplashGradientTopDark = SoftAccentDark
val SplashGradientBottomDark = BackgroundDark
