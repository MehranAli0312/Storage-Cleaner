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

/**
 * The three bindings `:ads` requires from the app, plus the app-side state they read.
 *
 * Note what is *not* here: [com.example.ads.AdUnitProvider]. Ad unit ids come from
 * `ads/build.gradle.kts` and nothing app-side or server-side may override them, so that a bad
 * Remote Config fetch can never change or blank out the unit a format requests with.
 */
val appAdsModule = module {

    single { ProStatusStore() }
    single { AdsRemoteConfigStore() }

    single { AppFirebaseRemote(store = get(), adsManager = get()) }

    single {
        AdsConfig(
            // Read from the same string resource the `:ads` manifest points its
            // com.google.android.gms.ads.APPLICATION_ID meta-data at, so the two cannot drift.
            // The value itself is set by the resValue in app/build.gradle.kts.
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

/**
 * Turns a Remote Config integer into an ad decision - the app's half of that contract, with the
 * arithmetic itself living in [AdRemoteStyles] so no screen ever compares a config value to `1`.
 *
 * Only the splash placement resolves to anything. Everything else is [FullscreenAdStyle.Hidden] and
 * [AdSlotStyle.Hidden], which is not a stub: it is the correct answer while this app ships no
 * inline slots and no other full-screen placement. A screen that asked for one would render
 * nothing rather than an ad nobody designed a space for.
 */
internal class AppAdSlotStyleProvider(
    private val store: AdsRemoteConfigStore,
) : AdSlotStyleProvider {

    /** No inline banner or native slot is wired in this app yet. */
    override fun styleFor(placement: AdPlacement): AdSlotStyle = AdSlotStyle.Hidden

    override fun fullscreenStyleFor(placement: AdPlacement): FullscreenAdStyle =
        when (placement) {
            AdPlacement.SplashFullscreen -> AdRemoteStyles.fullscreen(store.current.splashFullAd)
            else -> FullscreenAdStyle.Hidden
        }
}
