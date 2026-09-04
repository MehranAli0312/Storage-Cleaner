package com.example.ads

/**
 * The one place a Remote Config integer becomes a type-safe ad decision.
 *
 * Remote Config can only carry primitives, so every placement in the console is an `Int`. Those
 * integers stop here: nothing outside this file - and in particular no feature screen - is allowed
 * to compare a config value against `0`, `1` or `2`. A screen names a placement, the app's
 * [AdSlotStyleProvider] picks the scale that placement is configured on, and this object turns the
 * number into an [AdSlotStyle] or a [FullscreenAdStyle].
 *
 * ### The scales
 *
 * Four independent scales, because a value means different things depending on what the placement
 * is for. Each is versioned by *appending* only - an existing number never changes meaning, or a
 * live console value would silently start serving a different ad.
 *
 * ```
 * slot(id)        mixed slot - may serve a banner or a native ad
 *   0  Hidden          3  Banner  COLLAPSIBLE_BOTTOM      6  Native  LARGE
 *   1  Banner ADAPTIVE 4  Native  SMALL                   7  Banner  INLINE
 *   2  Banner COLLAPSIBLE_TOP                             8+ reserved -> Hidden
 *   5  Native MEDIUM
 *
 * banner(id)      banner-only slot
 *   0  Hidden     1  ADAPTIVE     2  COLLAPSIBLE_TOP   3  COLLAPSIBLE_BOTTOM   4  INLINE
 *   5+ reserved -> Hidden
 *
 * native(id)      native-only slot
 *   0  Hidden     1  SMALL        2  MEDIUM            3  LARGE
 *   4+ reserved -> Hidden
 *
 * fullscreen(id)  full-screen placement
 *   0  Hidden     1  Interstitial 2  AppOpen
 *   3+ reserved -> Hidden
 *
 * rewardOffer(id) full-screen placement behind a "watch an ad instead" dialog
 *   0  Hidden     1  Interstitial 2  RewardedInterstitial   3  Rewarded
 *   4+ reserved -> Hidden
 * ```
 *
 * Unknown values always resolve to hidden. A console set to a design this build does not ship yet
 * shows nothing rather than guessing at a format the user did not ask for.
 *
 * ### Adding a style
 *
 * Adding `CUSTOM_4` to the native scale is three edits, none of them public API and none of them in
 * a screen: add the constant to [NativeAdDesign], add its branch to `NativeAdTemplateRegistry`, and
 * append `4 -> AdSlotStyle.Native(NativeAdDesign.CUSTOM_4)` to [native] here. A new banner style is
 * the same shape against [BannerStyle] and [banner].
 */
object AdRemoteStyles {

    /** Every scale uses `0` for "this placement is switched off". */
    const val OFF: Int = 0

    /**
     * Mixed slot scale: the placement may serve either a banner or a native ad, whichever the
     * console selects. Used by the screen-level `top` / `bottom` slots.
     */
    fun slot(id: Int): AdSlotStyle = when (id) {
        1 -> AdSlotStyle.Banner(BannerStyle.ADAPTIVE)
        2 -> AdSlotStyle.Banner(BannerStyle.COLLAPSIBLE_TOP)
        3 -> AdSlotStyle.Banner(BannerStyle.COLLAPSIBLE_BOTTOM)
        4 -> AdSlotStyle.Native(NativeAdDesign.SMALL)
        5 -> AdSlotStyle.Native(NativeAdDesign.MEDIUM)
        6 -> AdSlotStyle.Native(NativeAdDesign.LARGE)
        7 -> AdSlotStyle.Banner(BannerStyle.INLINE)
        else -> AdSlotStyle.Hidden
    }

    /** Banner-only slot scale. Resolves to [AdSlotStyle.Hidden] or an [AdSlotStyle.Banner]. */
    fun banner(id: Int): AdSlotStyle = when (id) {
        1 -> AdSlotStyle.Banner(BannerStyle.ADAPTIVE)
        2 -> AdSlotStyle.Banner(BannerStyle.COLLAPSIBLE_TOP)
        3 -> AdSlotStyle.Banner(BannerStyle.COLLAPSIBLE_BOTTOM)
        4 -> AdSlotStyle.Banner(BannerStyle.INLINE)
        else -> AdSlotStyle.Hidden
    }

    /** Native-only slot scale. Resolves to [AdSlotStyle.Hidden] or an [AdSlotStyle.Native]. */
    fun native(id: Int): AdSlotStyle = when (id) {
        1 -> AdSlotStyle.Native(NativeAdDesign.SMALL)
        2 -> AdSlotStyle.Native(NativeAdDesign.MEDIUM)
        3 -> AdSlotStyle.Native(NativeAdDesign.LARGE)
        else -> AdSlotStyle.Hidden
    }

    /** Full-screen placement scale: off, interstitial, or app open. */
    fun fullscreen(id: Int): FullscreenAdStyle = when (id) {
        1 -> FullscreenAdStyle.Interstitial
        2 -> FullscreenAdStyle.AppOpen
        else -> FullscreenAdStyle.Hidden
    }

    /**
     * Scale for placements behind a "go pro, or watch an ad" dialog, where a rewarded format is the
     * point. Deliberately *not* the same scale as [fullscreen]: `2` has meant rewarded interstitial
     * in this console since before the migration and remapping it would change live behaviour.
     */
    fun rewardOffer(id: Int): FullscreenAdStyle = when (id) {
        1 -> FullscreenAdStyle.Interstitial
        2 -> FullscreenAdStyle.RewardedInterstitial
        3 -> FullscreenAdStyle.Rewarded
        else -> FullscreenAdStyle.Hidden
    }

    /**
     * For console fields that are a plain on/off switch rather than a style picker: `0` is off and
     * anything else selects [whenOn]. Keeps those fields out of the screens too, and leaves room to
     * promote one to a real scale later without touching a call site.
     */
    fun toggle(id: Int, whenOn: FullscreenAdStyle): FullscreenAdStyle =
        if (id == OFF) FullscreenAdStyle.Hidden else whenOn
}
