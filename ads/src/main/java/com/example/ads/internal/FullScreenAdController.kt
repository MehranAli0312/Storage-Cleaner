package com.example.ads.internal

import android.app.Activity
import com.example.ads.AdFormat
import com.example.ads.AdPlacement
import com.example.ads.AdResult
import com.example.ads.AdsConfig
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAd
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.appopen.AppOpenAdPreloader
import com.google.android.libraries.ads.mobile.sdk.common.AdLoadResult
import com.google.android.libraries.ads.mobile.sdk.common.FullScreenContentError
import com.google.android.libraries.ads.mobile.sdk.common.PreloadConfiguration
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAd
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.interstitial.InterstitialAdPreloader
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAd
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.rewarded.RewardedAdPreloader
import com.google.android.libraries.ads.mobile.sdk.rewardedinterstitial.RewardedInterstitialAd
import com.google.android.libraries.ads.mobile.sdk.rewardedinterstitial.RewardedInterstitialAdEventCallback
import com.google.android.libraries.ads.mobile.sdk.rewardedinterstitial.RewardedInterstitialAdPreloader
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Every full-screen format, behind one API.
 *
 * Built on the Next-Gen preloader architecture: the SDK keeps a warm buffer per ad unit and handles
 * reloading, retries and expiry. That removes the manual preload flags, odd/even counters and null
 * juggling the old module carried.
 *
 * Presentation is serialised through the full-screen lock in [AdsRuntimeState], so two formats can
 * never cover each other. That is the Play disruptive-ads risk the old global OTHER_AD_ON_DISPLAY
 * flag guarded against, now enforced atomically instead of by convention.
 */
internal class FullScreenAdController(
    private val config: AdsConfig,
    private val gate: AdGate,
    private val state: AdsRuntimeState,
    private val log: AdsLog,
) {

    private val preloadingUnits = ConcurrentHashMap.newKeySet<String>()

    // region preloading

    fun startPreloading(format: AdFormat, placement: AdPlacement) {
        val adUnitId = gate.resolveRequestableUnit(format, placement) ?: return
        if (!preloadingUnits.add(key(format, adUnitId))) return

        val configuration =
            PreloadConfiguration(AdRequests.fullScreen(adUnitId), config.preloadBufferSize)

        val started = runCatching {
            when (format) {
                AdFormat.INTERSTITIAL -> InterstitialAdPreloader.start(adUnitId, configuration)
                AdFormat.REWARDED -> RewardedAdPreloader.start(adUnitId, configuration)
                AdFormat.REWARDED_INTERSTITIAL ->
                    RewardedInterstitialAdPreloader.start(adUnitId, configuration)

                AdFormat.APP_OPEN -> AppOpenAdPreloader.start(adUnitId, configuration)
                AdFormat.BANNER, AdFormat.NATIVE -> false
            }
        }.getOrElse { error ->
            log.w("Preload failed to start for $format", error)
            false
        }

        if (!started) preloadingUnits.remove(key(format, adUnitId))
        log.d("Preloading $format on $adUnitId: $started")
    }

    fun isAvailable(format: AdFormat, placement: AdPlacement): Boolean {
        val adUnitId = gate.resolveRequestableUnit(format, placement) ?: return false
        return runCatching {
            when (format) {
                AdFormat.INTERSTITIAL -> InterstitialAdPreloader.isAdAvailable(adUnitId)
                AdFormat.REWARDED -> RewardedAdPreloader.isAdAvailable(adUnitId)
                AdFormat.REWARDED_INTERSTITIAL ->
                    RewardedInterstitialAdPreloader.isAdAvailable(adUnitId)

                AdFormat.APP_OPEN -> AppOpenAdPreloader.isAdAvailable(adUnitId)
                AdFormat.BANNER, AdFormat.NATIVE -> false
            }
        }.getOrDefault(false)
    }

    fun destroy() {
        runCatching { InterstitialAdPreloader.destroyAll() }
        runCatching { RewardedAdPreloader.destroyAll() }
        runCatching { RewardedInterstitialAdPreloader.destroyAll() }
        runCatching { AppOpenAdPreloader.destroyAll() }
        preloadingUnits.clear()
    }

    // endregion

    /**
     * Gate, then acquire the screen, then obtain an ad, present it and await dismissal.
     *
     * The full-screen lock is always released, including on every failure path.
     */
    suspend fun show(
        activity: Activity,
        format: AdFormat,
        placement: AdPlacement,
        onShown: (() -> Unit)? = null,
    ): AdResult {
        gate.resolveRequestableUnit(format, placement) ?: return AdResult.NotEligible

        if (format == AdFormat.INTERSTITIAL && !gate.passesInterstitialFrequency()) {
            return AdResult.NotEligible
        }

        if (!gate.tryAcquireFullScreen(format)) return AdResult.NotEligible

        return try {
            startPreloading(format, placement)
            val adUnitId = gate.resolveRequestableUnit(format, placement)
                ?: return AdResult.NotEligible
            val ad = obtainAd(format, adUnitId) ?: return AdResult.NotAvailable
            present(ad, activity, format, onShown)
        } catch (error: Throwable) {
            log.w("Showing $format failed", error)
            AdResult.Failed(error.message ?: "unknown error")
        } finally {
            state.releaseFullScreen()
        }
    }

    /** Prefers a preloaded ad; falls back to a direct load so a cold start still serves an ad. */
    private suspend fun obtainAd(format: AdFormat, adUnitId: String): Any? {
        pollPreloaded(format, adUnitId)?.let { return it }

        val request = AdRequests.fullScreen(adUnitId)
        val result: AdLoadResult<*> = when (format) {
            AdFormat.INTERSTITIAL -> InterstitialAd.load(request)
            AdFormat.REWARDED -> RewardedAd.load(request)
            AdFormat.REWARDED_INTERSTITIAL -> RewardedInterstitialAd.load(request)
            AdFormat.APP_OPEN -> AppOpenAd.load(request)
            AdFormat.BANNER, AdFormat.NATIVE -> return null
        }

        return when (result) {
            is AdLoadResult.Success -> result.ad
            is AdLoadResult.Failure -> {
                log.w("$format direct load failed: ${result.error.message}")
                null
            }
        }
    }

    private fun pollPreloaded(format: AdFormat, adUnitId: String): Any? = runCatching {
        when (format) {
            AdFormat.INTERSTITIAL -> InterstitialAdPreloader.pollAd(adUnitId)
            AdFormat.REWARDED -> RewardedAdPreloader.pollAd(adUnitId)
            AdFormat.REWARDED_INTERSTITIAL -> RewardedInterstitialAdPreloader.pollAd(adUnitId)
            AdFormat.APP_OPEN -> AppOpenAdPreloader.pollAd(adUnitId)
            AdFormat.BANNER, AdFormat.NATIVE -> null
        }
    }.getOrNull()

    /**
     * Attaches an event callback, shows the ad on the main thread and suspends until dismissal.
     *
     * Reward state lives in a [Presentation] created per presentation, so a reward earned earlier
     * can never leak into a later call. That was a real bug in the old module, where isGranted was
     * a field set to true once and never reset.
     */
    private suspend fun present(
        ad: Any,
        activity: Activity,
        format: AdFormat,
        onShown: (() -> Unit)? = null,
    ): AdResult {
        val presentation = AdPresentation(
            onShownCallback = {
                state.markFullScreenVisible()
                onShown?.invoke()
            },
        )

        when (ad) {
            is InterstitialAd -> {
                ad.adEventCallback = object : InterstitialAdEventCallback {
                    override fun onAdShowedFullScreenContent() = presentation.onShown()
                    override fun onAdDismissedFullScreenContent() = presentation.onDismissed()
                    override fun onAdFailedToShowFullScreenContent(
                        fullScreenContentError: FullScreenContentError,
                    ) = presentation.onFailed(fullScreenContentError.message)
                }
                withContext(Dispatchers.Main.immediate) { ad.show(activity) }
            }

            is RewardedAd -> {
                ad.adEventCallback = object : RewardedAdEventCallback {
                    override fun onAdShowedFullScreenContent() = presentation.onShown()
                    override fun onAdDismissedFullScreenContent() = presentation.onDismissed()
                    override fun onAdFailedToShowFullScreenContent(
                        fullScreenContentError: FullScreenContentError,
                    ) = presentation.onFailed(fullScreenContentError.message)
                }
                withContext(Dispatchers.Main.immediate) {
                    ad.show(activity) { item -> presentation.onReward(item.type, item.amount) }
                }
            }

            is RewardedInterstitialAd -> {
                ad.adEventCallback = object : RewardedInterstitialAdEventCallback {
                    override fun onAdShowedFullScreenContent() = presentation.onShown()
                    override fun onAdDismissedFullScreenContent() = presentation.onDismissed()
                    override fun onAdFailedToShowFullScreenContent(
                        fullScreenContentError: FullScreenContentError,
                    ) = presentation.onFailed(fullScreenContentError.message)
                }
                withContext(Dispatchers.Main.immediate) {
                    ad.show(activity) { item -> presentation.onReward(item.type, item.amount) }
                }
            }

            is AppOpenAd -> {
                ad.adEventCallback = object : AppOpenAdEventCallback {
                    override fun onAdShowedFullScreenContent() = presentation.onShown()
                    override fun onAdDismissedFullScreenContent() = presentation.onDismissed()
                    override fun onAdFailedToShowFullScreenContent(
                        fullScreenContentError: FullScreenContentError,
                    ) = presentation.onFailed(fullScreenContentError.message)
                }
                withContext(Dispatchers.Main.immediate) { ad.show(activity) }
            }

            else -> return AdResult.NotAvailable
        }

        val result = presentation.await()
        log.d("$format finished with $result")
        return result
    }

    private fun key(format: AdFormat, adUnitId: String) = "${format.name}:$adUnitId"
}
