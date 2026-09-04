package com.example.ads

import android.app.Activity
import kotlinx.coroutines.flow.StateFlow

/**
 * The entire public surface of this module, plus the `AdsSlot` / `AdsBanner` / `AdsNative`
 * composables.
 *
 * Nothing here exposes a Google Mobile Ads type. Feature code never sees `AdView`, `NativeAd`,
 * `AdRequest`, a preloader, or an SDK callback.
 *
 * Typical wiring in a new project:
 * ```
 * startKoin { modules(adsModule, myAdsBindings) }   // adsModule ships with this library
 * adsManager.initialize()                          // once, from Application
 * adsManager.requestConsent(activity)              // once, from the first Activity
 * ```
 */
interface AdsManager {

    /** True once the SDK is initialised and consent allows ad requests. */
    val isReady: StateFlow<Boolean>

    /** True while a full-screen ad owns the screen. Useful for pausing app UI or timers. */
    val isFullScreenAdVisible: StateFlow<Boolean>

    /** Mirrors the app's [ProStatusProvider]; when true no ad is requested or shown. */
    val isPro: StateFlow<Boolean>

    /**
     * The full three-state answer behind [isPro]. [ProStatus.UNKNOWN] means billing has not replied
     * yet: ads are still prepared, but no full-screen ad is presented until it resolves.
     */
    val proStatus: StateFlow<ProStatus>

    /**
     * Initialises the Google Mobile Ads SDK. Safe to call more than once and safe to call from the
     * main thread - the blocking work is moved to a background dispatcher, as the Next-Gen SDK
     * requires.
     */
    fun initialize()

    /**
     * Runs the UMP consent flow, initialising the SDK if consent allows it. Suspends until the
     * form is dismissed. Must be called with a visible Activity.
     */
    suspend fun requestConsent(activity: Activity): ConsentResult

    /**
     * Starts preloading the given full-screen formats. Call once ad ids are known (for example
     * after Remote Config resolves). Repeat calls are cheap - a format already preloading is left
     * alone.
     */
    fun preload(vararg formats: AdFormat, placement: AdPlacement = AdPlacement.Default)

    /**
     * Preloads whatever format each placement is *currently configured* for, so a caller never has
     * to translate a Remote Config value into an [AdFormat] itself. A placement configured off is
     * skipped.
     */
    fun preloadFor(placements: List<AdPlacement>)

    /**
     * Keeps [placements] warm for the life of the process, starting as early as it is legal to.
     *
     * Returns immediately - it registers interest, it does not wait for anything. The actual
     * preload runs the moment [isReady] turns true (SDK initialised *and* consent resolved), and
     * again on every [revalidateWarmUp] call, so a placement whose configuration arrives late, or
     * whose prerequisites are met late, is still warmed without any caller polling or sequencing.
     *
     * This is the generic startup hook: it preloads whatever format each placement resolves to -
     * interstitial, app open, rewarded, rewarded interstitial or native - so adding a format is a
     * configuration change, never a new API. Nothing may ever wait on it: a placement that is not
     * warm when it is needed simply falls back to the normal load path.
     *
     * Repeat calls for a format already preloading are no-ops, so revalidation is cheap.
     */
    fun keepWarm(placements: List<AdPlacement>)

    /**
     * Re-runs every registered [keepWarm] set. Call it when placement configuration changes - for
     * example when Remote Config activates and a placement switches format.
     */
    fun revalidateWarmUp()

    /** Whether a full-screen ad of this format is ready to show right now. */
    fun isAvailable(format: AdFormat, placement: AdPlacement = AdPlacement.Default): Boolean

    /** Resolved style for a placement. Screens rarely need this; `AdsSlot` calls it for them. */
    fun styleFor(placement: AdPlacement): AdSlotStyle

    /**
     * Resolved full-screen style for a placement - what [showFullscreen] would present. Screens use
     * it to ask "is there an ad here at all?" without ever seeing the Remote Config value.
     */
    fun fullscreenStyleFor(placement: AdPlacement): FullscreenAdStyle

    /**
     * Shows whichever full-screen format [placement] is configured for and suspends until it is
     * dismissed. Returns [AdResult.NotEligible] when the placement is switched off, exactly as it
     * does for a pro user or a missing ad unit, so the caller has one path to handle either way.
     *
     * [onShown] fires once when the SDK reports full-screen content is visible - useful when a
     * caller wants to leave the underlying screen (e.g. splash) before the ad is dismissed, so the
     * user never sees that screen flash underneath when the ad closes. It is not called when
     * nothing is shown.
     *
     * This is the placement-driven twin of [showInterstitial] and friends; use those only when a
     * call site must pin one format regardless of configuration.
     */
    suspend fun showFullscreen(
        activity: Activity,
        placement: AdPlacement,
        onShown: (() -> Unit)? = null,
    ): AdResult

    /**
     * Shows an interstitial and suspends until it is dismissed. Returns without showing anything
     * when the user is pro, offline, without consent, capped by frequency, or no ad is ready.
     */
    suspend fun showInterstitial(
        activity: Activity,
        placement: AdPlacement = AdPlacement.Default,
    ): AdResult

    /**
     * Shows a rewarded ad. Returns [AdResult.Rewarded] only when the SDK reports a reward for this
     * presentation - reward state never carries over between calls.
     */
    suspend fun showRewarded(
        activity: Activity,
        placement: AdPlacement = AdPlacement.Default,
    ): AdResult

    /** Rewarded interstitial. Same reward guarantees as [showRewarded]. */
    suspend fun showRewardedInterstitial(
        activity: Activity,
        placement: AdPlacement = AdPlacement.Default,
    ): AdResult

    /** Shows an app open ad, typically on a foreground transition. */
    suspend fun showAppOpen(
        activity: Activity,
        placement: AdPlacement = AdPlacement.Default,
    ): AdResult

    /** Releases every cached and preloaded ad. Call from `Application#onTerminate` if you like. */
    fun destroy()
}
