package com.phone.cleaner.junk.remover.storage.boost.ads

import com.example.ads.AdPlacement
import com.example.ads.AdResult
import com.example.ads.AdsManager
import com.example.ads.lifecycle.AdsAppLifecycleObserver
import com.example.common.Constants

// App-open is warmed up front because it is only ever shown from an already-loaded ad.
private val STARTUP_PLACEMENTS = listOf(AdPlacement.SplashFullscreen, AdPlacement.AppOpenResume)

fun splashAdsLoads(adsManager: AdsManager) {
    adsManager.keepWarm(STARTUP_PLACEMENTS)
}

fun AdsAppLifecycleObserver.enableAppOpenOnResume(
    adsManager: AdsManager,
    innerInterstitialAds: InnerInterstitialAds,
    paywallVisibility: PaywallVisibility,
    adBreakCountdown: AdBreakCountdown,
) {
    appOpenPlacement = AdPlacement.AppOpenResume
    appOpenInterlude = adBreakCountdown::showAfterCountdown
    appOpenEnabled = {
        Constants.splashEnd &&
            !paywallVisibility.isVisible &&
            adsManager.fullscreenStyleFor(AdPlacement.AppOpenResume).isVisible
    }
    onAppOpenFinished = { result ->
        if (result == AdResult.Shown) innerInterstitialAds.onOtherFullScreenAdShown()
    }
}

fun onPlacementConfigChanged(adsManager: AdsManager) {
    adsManager.revalidateWarmUp()
}
