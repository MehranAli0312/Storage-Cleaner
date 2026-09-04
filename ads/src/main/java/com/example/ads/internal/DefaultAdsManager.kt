package com.example.ads.internal

import android.app.Activity
import com.example.ads.AdFormat
import com.example.ads.AdPlacement
import com.example.ads.AdResult
import com.example.ads.AdSlotStyle
import com.example.ads.AdSlotStyleProvider
import com.example.ads.AdsManager
import com.example.ads.ConsentResult
import com.example.ads.FullscreenAdStyle
import com.example.ads.ProStatus
import com.example.ads.ProStatusProvider
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * The only [AdsManager] implementation. Holds no Activity, no view and no ad - it delegates to the
 * controllers and owns nothing that could outlive a screen.
 */
internal class DefaultAdsManager(
    private val scope: CoroutineScope,
    private val state: AdsRuntimeState,
    private val initializer: SdkInitializer,
    private val consentManager: ConsentManager,
    private val fullScreenAds: FullScreenAdController,
    private val nativeAds: NativeAdController,
    private val slotStyles: AdSlotStyleProvider,
    proStatusProvider: ProStatusProvider,
    private val log: AdsLog,
) : AdsManager {

    override val proStatus: StateFlow<ProStatus> = proStatusProvider.proStatus()

    override val isPro: StateFlow<Boolean> =
        proStatus.map { it == ProStatus.PRO }.stateIn(scope, SharingStarted.Eagerly, false)

    override val isReady: StateFlow<Boolean> =
        combine(state.sdkInitialized, state.canRequestAds) { initialized, canRequest ->
            initialized && canRequest
        }.stateIn(scope, SharingStarted.Eagerly, false)

    override val isFullScreenAdVisible: StateFlow<Boolean> = state.fullScreenAdVisible

    private val initializationStarted = MutableStateFlow(false)

    /**
     * Bumped whenever placement configuration may have changed. Every [keepWarm] subscription
     * watches it, so one call re-evaluates them all without any of them holding a config reference.
     */
    private val warmUpGeneration = MutableStateFlow(0)

    override fun initialize() {
        if (initializationStarted.value) return
        initializationStarted.value = true
        scope.launch {
            // Checked first, and independently of SDK initialisation, because it is a local read of
            // the previous session's UMP answer. On every launch after the first this opens the
            // gate immediately instead of waiting for requestConsent() to finish its network round
            // trip in the first Activity - which is what used to delay the first ad request.
            // On Main because that is the thread UMP is documented to be used from.
            val cachedConsentAllowsAds = withContext(Dispatchers.Main) {
                consentManager.canRequestAds()
            }
            if (cachedConsentAllowsAds) {
                state.setCanRequestAds(true)
                log.d("Cached consent already permits ad requests")
            }

            initializer.initialize()
        }
    }

    override suspend fun requestConsent(activity: Activity): ConsentResult {
        val result = consentManager.requestConsent(activity)
        if (result is ConsentResult.CanRequestAds) {
            initializer.initialize()
            state.setCanRequestAds(true)
            log.d("Consent resolved, ads enabled")
        } else {
            state.setCanRequestAds(false)
            log.d("Consent did not permit ad requests: $result")
        }
        return result
    }

    override fun preload(vararg formats: AdFormat, placement: AdPlacement) {
        scope.launch {
            formats.forEach { format ->
                when (format) {
                    // The gate resolves the unit and enforces pro/consent/network in both cases.
                    AdFormat.NATIVE -> nativeAds.preload(placement)
                    AdFormat.BANNER -> Unit // Banners are loaded by the composable that shows them.
                    else -> fullScreenAds.startPreloading(format, placement)
                }
            }
        }
    }

    override fun preloadFor(placements: List<AdPlacement>) {
        placements.forEach { placement ->
            // A placement is either full-screen or inline, never both, so the first match wins.
            val fullScreenFormat = fullscreenStyleFor(placement).format
            when {
                fullScreenFormat != null -> preload(fullScreenFormat, placement = placement)
                styleFor(placement) is AdSlotStyle.Native ->
                    preload(AdFormat.NATIVE, placement = placement)
                // Banners are loaded by the composable that shows them; nothing to warm up.
                else -> Unit
            }
        }
    }

    override fun keepWarm(placements: List<AdPlacement>) {
        if (placements.isEmpty()) return
        scope.launch {
            // Re-evaluates on two independent signals: the gate opening (SDK + consent) and a
            // configuration change. Neither the caller nor any screen waits on this coroutine.
            combine(isReady, warmUpGeneration) { ready, _ -> ready }
                .collect { ready -> if (ready) preloadFor(placements) }
        }
        log.d("Warm-up registered for ${placements.joinToString { it.id }}")
    }

    override fun revalidateWarmUp() {
        // update, not `value += 1`: Remote Config callbacks and lifecycle callbacks can both land
        // here, and a lost increment would silently skip a re-evaluation.
        warmUpGeneration.update { it + 1 }
    }

    override fun isAvailable(format: AdFormat, placement: AdPlacement): Boolean =
        fullScreenAds.isAvailable(format, placement)

    override fun styleFor(placement: AdPlacement): AdSlotStyle =
        if (isPro.value) AdSlotStyle.Hidden else slotStyles.styleFor(placement)

    override fun fullscreenStyleFor(placement: AdPlacement): FullscreenAdStyle =
        if (isPro.value) FullscreenAdStyle.Hidden else slotStyles.fullscreenStyleFor(placement)

    override suspend fun showFullscreen(
        activity: Activity,
        placement: AdPlacement,
        onShown: (() -> Unit)?,
    ): AdResult {
        val format = fullscreenStyleFor(placement).format ?: return AdResult.NotEligible
        return fullScreenAds.show(activity, format, placement, onShown)
    }

    override suspend fun showInterstitial(activity: Activity, placement: AdPlacement): AdResult =
        fullScreenAds.show(activity, AdFormat.INTERSTITIAL, placement)

    override suspend fun showRewarded(activity: Activity, placement: AdPlacement): AdResult =
        fullScreenAds.show(activity, AdFormat.REWARDED, placement)

    override suspend fun showRewardedInterstitial(
        activity: Activity,
        placement: AdPlacement,
    ): AdResult = fullScreenAds.show(activity, AdFormat.REWARDED_INTERSTITIAL, placement)

    override suspend fun showAppOpen(activity: Activity, placement: AdPlacement): AdResult =
        fullScreenAds.show(activity, AdFormat.APP_OPEN, placement)

    override fun destroy() {
        fullScreenAds.destroy()
        nativeAds.destroy()
    }
}
