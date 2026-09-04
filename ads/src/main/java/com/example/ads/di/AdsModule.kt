package com.example.ads.di

import com.example.ads.AdUnitProvider
import com.example.ads.AdsManager
import com.example.ads.internal.AdGate
import com.example.ads.internal.AdsLog
import com.example.ads.internal.AdsRuntimeState
import com.example.ads.internal.BannerAdController
import com.example.ads.internal.BuildConfigAdUnitProvider
import com.example.ads.internal.ConsentManager
import com.example.ads.internal.DefaultAdsManager
import com.example.ads.internal.FullScreenAdController
import com.example.ads.internal.NativeAdController
import com.example.ads.internal.NetworkChecker
import com.example.ads.internal.SdkInitializer
import com.example.ads.lifecycle.AdsAppLifecycleObserver
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.plus
import org.koin.android.ext.koin.androidContext
import org.koin.core.qualifier.named
import org.koin.dsl.module

/** Qualifier for the module's own coroutine scope, so it never collides with an app scope. */
internal val AdsScopeQualifier = named("ads-scope")

/**
 * Everything this module needs, wired by constructor injection. No service locator, no global
 * mutable ad objects, and nothing that holds an Activity.
 *
 * A consuming app supplies three bindings of its own - see the module README block in
 * [com.example.ads.AdsManager]:
 * ```
 * single { AdsConfig(admobAppId = ..., isDebugBuild = BuildConfig.DEBUG) }
 * single<ProStatusProvider> { MyProStatusProvider() }
 * single<AdSlotStyleProvider> { MyAdSlotStyleProvider() }
 * ```
 * then `modules(adsModule, myAdsBindings)`.
 *
 * [AdUnitProvider] is deliberately *not* one of them: ad unit ids come from this module's own
 * `buildConfigField`s (see `ads/build.gradle.kts`) so that no app-side or server-side value can
 * change which unit a format requests with.
 */
val adsModule = module {

    single(AdsScopeQualifier) { CoroutineScope(SupervisorJob() + Dispatchers.Default) }

    single { AdsLog(get()) }
    single { AdsRuntimeState() }
    single { NetworkChecker(androidContext()) }

    // Ad unit ids come from this module's build configuration, never from the app or a server.
    single<AdUnitProvider> { BuildConfigAdUnitProvider() }

    single { AdGate(get(), get(), get(), get(), get(), get()) }

    single { ConsentManager(androidContext(), get()) }
    single { SdkInitializer(androidContext(), get(), get(), get()) }

    single { BannerAdController(androidContext(), get(), get()) }
    single { NativeAdController(get(), get(), get()) }
    single { FullScreenAdController(get(), get(), get(), get()) }

    single<AdsManager> {
        DefaultAdsManager(
            scope = get(AdsScopeQualifier),
            state = get(),
            initializer = get(),
            consentManager = get(),
            fullScreenAds = get(),
            nativeAds = get(),
            slotStyles = get(),
            proStatusProvider = get(),
            log = get(),
        )
    }

    single {
        AdsAppLifecycleObserver(
            adsManager = get(),
            state = get(),
            scope = get(AdsScopeQualifier),
        )
    }
}
