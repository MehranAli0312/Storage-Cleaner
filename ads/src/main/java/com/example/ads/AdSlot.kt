package com.example.ads

/**
 * Visual treatment for a banner slot.
 *
 * Adding a style is a change *inside* this module: add an entry here, size it in
 * `BannerAdController`, and append it to `AdRemoteStyles.banner`. No public API changes and no
 * screen has to be touched.
 */
enum class BannerStyle {
    /** Anchored adaptive banner sized to the slot width. Best default. */
    ADAPTIVE,

    /** Inline adaptive banner - taller, meant to sit inside scrolling content. */
    INLINE,

    /** Collapsible banner that expands upward from the top of the screen. */
    COLLAPSIBLE_TOP,

    /** Collapsible banner that expands downward from the bottom of the screen. */
    COLLAPSIBLE_BOTTOM,
}

/**
 * Which built-in native template to render.
 *
 * Adding a design is a change *inside* this module only: add an entry here, map it in
 * `NativeAdTemplateRegistry`, and append it to `AdRemoteStyles.native`. Every existing screen can
 * then select it - through Remote Config or an explicit `design` argument - without any public API
 * change.
 */
enum class NativeAdDesign {
    /** Compact single row: icon, headline, CTA. No media. */
    SMALL,

    /** Icon, headline, body, CTA plus a short media strip. */
    MEDIUM,

    /** Full media-led template. */
    LARGE,
}

/**
 * What a placement should render. Resolved per placement by [AdSlotStyleProvider], which is how
 * Remote Config drives design selection without screens knowing about it.
 *
 * The Remote Config integers behind these values live in one place, [AdRemoteStyles].
 */
sealed interface AdSlotStyle {

    /** Render nothing at all - the slot collapses to zero height. */
    data object Hidden : AdSlotStyle

    data class Banner(val style: BannerStyle) : AdSlotStyle

    data class Native(val design: NativeAdDesign) : AdSlotStyle
}

/**
 * Resolution order for a banner slot: an explicit argument from the call site wins, then the style
 * configured for the placement, then `null` - meaning render nothing.
 *
 * A placement configured as native returns `null` here rather than a banner, so a mismatch collapses
 * the slot instead of quietly serving a format the configuration did not ask for.
 */
internal fun AdSlotStyle.bannerStyleOr(explicit: BannerStyle?): BannerStyle? =
    explicit ?: (this as? AdSlotStyle.Banner)?.style

/** The native counterpart of [bannerStyleOr]; same order, same mismatch behaviour. */
internal fun AdSlotStyle.nativeDesignOr(explicit: NativeAdDesign?): NativeAdDesign? =
    explicit ?: (this as? AdSlotStyle.Native)?.design
