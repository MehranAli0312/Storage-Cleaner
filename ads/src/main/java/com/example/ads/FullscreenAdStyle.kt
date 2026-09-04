package com.example.ads

/**
 * What a placement should present when a full-screen ad is requested there.
 *
 * This is the full-screen twin of [AdSlotStyle]: the screen names a placement, the app's
 * [AdSlotStyleProvider] resolves the style from Remote Config, and the module shows the matching
 * format. A screen therefore never decides between "interstitial" and "app open" itself, and never
 * sees the Remote Config integer behind that decision.
 *
 * [Hidden] is not an error - it is the configured way to switch a full-screen placement off.
 */
sealed interface FullscreenAdStyle {

    /** The format to present, or `null` when this placement should show nothing. */
    val format: AdFormat?

    /** True when the placement is configured to present something. */
    val isVisible: Boolean get() = format != null

    /** Show nothing. Callers continue straight to whatever came after the ad. */
    data object Hidden : FullscreenAdStyle {
        override val format: AdFormat? get() = null
    }

    data object Interstitial : FullscreenAdStyle {
        override val format: AdFormat get() = AdFormat.INTERSTITIAL
    }

    data object AppOpen : FullscreenAdStyle {
        override val format: AdFormat get() = AdFormat.APP_OPEN
    }

    data object Rewarded : FullscreenAdStyle {
        override val format: AdFormat get() = AdFormat.REWARDED
    }

    data object RewardedInterstitial : FullscreenAdStyle {
        override val format: AdFormat get() = AdFormat.REWARDED_INTERSTITIAL
    }
}
