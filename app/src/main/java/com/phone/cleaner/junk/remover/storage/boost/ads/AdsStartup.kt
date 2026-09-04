package com.phone.cleaner.junk.remover.storage.boost.ads

import com.example.ads.AdPlacement
import com.example.ads.AdsManager

/**
 * The placements this app wants warm from the moment the process starts.
 *
 * Exactly one today. Adding a second is the whole cost of warming another placement - the module
 * works out which format each one currently resolves to, so this list never mentions a format.
 */
private val STARTUP_PLACEMENTS = listOf(AdPlacement.SplashFullscreen)

/**
 * Registers the startup placements for warm-up. Call from `Application#onCreate`.
 *
 * Returns immediately: it registers interest, it does not load anything and nothing may wait on it.
 * The load starts by itself once the SDK is initialised and consent allows a request, and again on
 * every [onPlacementConfigChanged], so a placement whose configuration only arrives with Remote
 * Config is still warmed without the splash having to sequence anything.
 */
fun splashAdsLoads(adsManager: AdsManager) {
    adsManager.keepWarm(STARTUP_PLACEMENTS)
}

/**
 * Tells the ads module that placement configuration changed.
 *
 * Called after every Remote Config apply. Without it, a placement the console switches on would sit
 * cold until the next cold start: warm-up decided it had nothing to preload back when the placement
 * still read as off.
 */
fun onPlacementConfigChanged(adsManager: AdsManager) {
    adsManager.revalidateWarmUp()
}
