package com.phone.cleaner.junk.remover.storage.boost.ads

import com.example.ads.AdPlacement
import com.example.ads.AdRemoteStyles
import com.example.ads.AdSlotStyle
import com.example.ads.AdSlotStyleProvider
import com.example.ads.AdsConfig
import com.example.ads.FullscreenAdStyle
import com.example.ads.ProStatusProvider
import com.phone.cleaner.junk.remover.storage.boost.BuildConfig
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AdsRemoteConfigStore
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AppFirebaseRemote
import org.koin.android.ext.koin.androidContext
import org.koin.dsl.module

val appAdsModule = module {

    single { ProStatusStore() }
    single { AdsRemoteConfigStore() }

    single { AppFirebaseRemote(store = get(), adsManager = get()) }

    single {
        AdsConfig(
            admobAppId = androidContext().getString(R.string.admob_app_id),
            isDebugBuild = BuildConfig.DEBUG,
            preloadBufferSize = 2,
            interstitialFrequency = 1,
        )
    }

    single<ProStatusProvider> {
        val store: ProStatusStore = get()
        ProStatusProvider { store.status }
    }

    single<AdSlotStyleProvider> { AppAdSlotStyleProvider(get()) }
}

internal class AppAdSlotStyleProvider(
    private val store: AdsRemoteConfigStore,
) : AdSlotStyleProvider {

    override fun styleFor(placement: AdPlacement): AdSlotStyle = AdSlotStyle.Hidden

    override fun fullscreenStyleFor(placement: AdPlacement): FullscreenAdStyle =
        when (placement) {
            AdPlacement.SplashFullscreen -> AdRemoteStyles.fullscreen(store.current.splashFullAd)
            else -> FullscreenAdStyle.Hidden
        }
}
