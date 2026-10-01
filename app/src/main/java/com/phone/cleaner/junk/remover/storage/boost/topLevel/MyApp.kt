package com.phone.cleaner.junk.remover.storage.boost.topLevel

import android.app.Application
import coil.Coil
import coil.ImageLoader
import coil.decode.VideoFrameDecoder
import com.example.ads.AdsManager
import com.example.ads.di.adsModule
import com.example.ads.lifecycle.AdsAppLifecycleObserver
import com.pdfutility.billing.BillingManager
import com.pdfutility.billing.presentation.states.PurchaseResult
import com.phone.cleaner.junk.remover.storage.boost.ads.ProStatusForegroundObserver
import com.phone.cleaner.junk.remover.storage.boost.ads.ProStatusRefresher
import com.phone.cleaner.junk.remover.storage.boost.ads.ProStatusStore
import com.phone.cleaner.junk.remover.storage.boost.ads.appAdsModule
import com.phone.cleaner.junk.remover.storage.boost.ads.enableAppOpenOnResume
import com.phone.cleaner.junk.remover.storage.boost.ads.splashAdsLoads
import com.phone.cleaner.junk.remover.storage.boost.di.localModule
import com.phone.cleaner.junk.remover.storage.boost.di.notificationModule
import com.phone.cleaner.junk.remover.storage.boost.di.repositoryModule
import com.phone.cleaner.junk.remover.storage.boost.di.useCaseModule
import com.phone.cleaner.junk.remover.storage.boost.di.viewModelModule
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationScheduler
import com.phone.cleaner.junk.remover.storage.boost.ui.common.appicon.AppIconFetcher
import com.phone.cleaner.junk.remover.storage.boost.ui.common.appicon.AppIconKeyer
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AppFirebaseRemote
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.Koin
import org.koin.core.context.startKoin

class MyApp : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()

        try {

            Coil.setImageLoader(
                ImageLoader.Builder(this)
                    .components {
                        add(VideoFrameDecoder.Factory())
                        add(AppIconFetcher.Factory())
                        add(AppIconKeyer())
                    }
                    .crossfade(true)
                    .build()
            )

            val koin = startKoin {
                androidContext(this@MyApp)
                modules(
                    localModule,
                    repositoryModule,
                    useCaseModule,
                    viewModelModule,
                    notificationModule,
                    adsModule,
                    appAdsModule,
                )
            }.koin

            startAds(koin)

            applicationScope.launch {
                runCatching { koin.get<NotificationScheduler>().sync() }
            }

        } catch (_: Exception) {
        }
    }

    private fun startAds(koin: Koin) {
        runCatching {
            val adsManager = koin.get<AdsManager>()

            adsManager.initialize()

            splashAdsLoads(adsManager)

            koin.get<AppFirebaseRemote>().create()

            koin.get<AdsAppLifecycleObserver>().apply {
                enableAppOpenOnResume(
                    adsManager = adsManager,
                    innerInterstitialAds = koin.get(),
                    paywallVisibility = koin.get(),
                    adBreakCountdown = koin.get(),
                )
                register(this@MyApp)
            }

            resolveProStatus(koin)
        }
    }

    private fun resolveProStatus(koin: Koin) {
        val proStatusStore = koin.get<ProStatusStore>()
        val billingManager = koin.get<BillingManager>()
        val proStatusRefresher = koin.get<ProStatusRefresher>()
        applicationScope.launch {
            runCatching {
                proStatusRefresher.applySavedStatus()
                proStatusRefresher.connectAndRefresh()
            }.onFailure { proStatusStore.resolveUnknownAsFree() }
        }
        ProStatusForegroundObserver(proStatusRefresher, applicationScope).register()
        applicationScope.launch {
            billingManager.purchaseResults.collect { result ->
                when (result) {
                    is PurchaseResult.Success -> {
                        proStatusStore.resolve(isPro = true)
                        proStatusRefresher.refresh()
                    }

                    PurchaseResult.AlreadyOwned -> proStatusRefresher.refresh()
                    else -> Unit
                }
            }
        }
    }
}
