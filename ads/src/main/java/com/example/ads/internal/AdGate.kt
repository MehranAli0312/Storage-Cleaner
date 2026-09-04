package com.example.ads.internal

import com.example.ads.AdFormat
import com.example.ads.AdPlacement
import com.example.ads.AdUnitProvider
import com.example.ads.AdsConfig
import com.example.ads.ProStatus
import com.example.ads.ProStatusProvider

/**
 * One policy check for the whole module. The old code repeated
 * `isNetworkAvailable() && !isProVersion() && appIsForeground && !OTHER_AD_ON_DISPLAY`
 * in fourteen places; every ad request now goes through here instead.
 */
internal class AdGate(
    private val config: AdsConfig,
    private val state: AdsRuntimeState,
    private val network: NetworkChecker,
    private val proStatus: ProStatusProvider,
    private val adUnits: AdUnitProvider,
    private val log: AdsLog,
) {

    fun isPro(): Boolean = proStatus.proStatus().value == ProStatus.PRO

    /**
     * May we request (load) an ad of this format at all? Also resolves the ad unit id, since a
     * missing unit is itself a reason not to request.
     */
    fun resolveRequestableUnit(format: AdFormat, placement: AdPlacement): String? {
        if (isPro()) {
            log.d("$format blocked: pro user")
            return null
        }
        if (!state.canRequestAds.value) {
            log.d("$format blocked: consent not resolved / SDK not ready")
            return null
        }
        if (!network.isOnline()) {
            log.d("$format blocked: offline")
            return null
        }
        val unitId = adUnits.adUnitId(format, placement)
        if (unitId == null) {
            log.d("$format blocked: no ad unit configured for ${placement.id}")
            return null
        }
        return unitId
    }

    /**
     * Extra conditions that only apply to full-screen formats: pro status must be *known*, the app
     * must be foregrounded, no other full-screen ad may be on screen, and the minimum interval must
     * have elapsed.
     *
     * The pro check is stricter here than in [resolveRequestableUnit] on purpose. Preparing an ad
     * while billing is still connecting costs nothing and is thrown away if the user turns out to
     * be pro; *showing* one is irreversible, so presentation waits for a real answer. It never waits
     * long - the app-side provider resolves [ProStatus.UNKNOWN] on every billing outcome, failures
     * included - and nothing blocks on it: an unresolved status just means this presentation is
     * skipped and the caller continues.
     *
     * The caller owns the full-screen lock on success and must call [AdsRuntimeState.releaseFullScreen].
     */
    fun tryAcquireFullScreen(format: AdFormat): Boolean {
        val status = proStatus.proStatus().value
        if (!status.isEligibleForAds) {
            log.d("$format blocked: pro status is $status")
            return false
        }
        if (!state.foreground.value) {
            log.d("$format blocked: app is backgrounded")
            return false
        }
        if (!state.enoughTimeSinceLastFullScreenAd(config.minIntervalBetweenFullScreenAdsMs)) {
            log.d("$format blocked: minimum interval between full-screen ads not met")
            return false
        }
        if (!state.tryAcquireFullScreen()) {
            log.d("$format blocked: another full-screen ad is showing")
            return false
        }
        return true
    }

    fun passesInterstitialFrequency(): Boolean =
        state.passesInterstitialFrequency(config.interstitialFrequency)
}
