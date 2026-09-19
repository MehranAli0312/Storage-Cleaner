package com.phone.cleaner.junk.remover.storage.boost.topLevel

import android.app.Application
import coil.Coil
import coil.ImageLoader
import coil.decode.VideoFrameDecoder
import com.android.billingclient.api.Purchase
import com.example.ads.AdsManager
import com.example.ads.di.adsModule
import com.example.ads.lifecycle.AdsAppLifecycleObserver
import com.phone.cleaner.junk.remover.storage.boost.ads.ProStatusStore
import com.phone.cleaner.junk.remover.storage.boost.ads.appAdsModule
import com.phone.cleaner.junk.remover.storage.boost.ads.splashAdsLoads
import com.phone.cleaner.junk.remover.storage.boost.ui.common.appicon.AppIconFetcher
import com.phone.cleaner.junk.remover.storage.boost.ui.common.appicon.AppIconKeyer
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AppFirebaseRemote
import com.phone.cleaner.junk.remover.storage.boost.di.localModule
import com.phone.cleaner.junk.remover.storage.boost.di.notificationModule
import com.phone.cleaner.junk.remover.storage.boost.di.repositoryModule
import com.phone.cleaner.junk.remover.storage.boost.di.useCaseModule
import com.phone.cleaner.junk.remover.storage.boost.di.viewModelModule
import com.phone.cleaner.junk.remover.storage.boost.notification.daily.NotificationScheduler
import com.example.common.Constants.isProVersion
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import com.pdfutility.billing.BillingManager
import com.pdfutility.billing.presentation.states.BillingState
import com.pdfutility.billing.presentation.states.QueryResponse
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
import org.koin.core.Koin
import org.koin.core.context.startKoin
import java.util.concurrent.CopyOnWriteArrayList

class MyApp : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        var firebaseAnalytics: FirebaseAnalytics? = null

        private val _purchased = MutableStateFlow(false)
        val appPurchased = _purchased.asStateFlow()

        val purchasedProducts = CopyOnWriteArrayList<Purchase>()

        fun setPurchased(value: Boolean) {
            _purchased.value = value
            isProVersion.postValue(value)
        }

        fun addPurchasedProduct(purchase: Purchase) {
            purchasedProducts.removeAll { existing ->
                existing.purchaseToken == purchase.purchaseToken
            }
            purchasedProducts.add(purchase)
        }
    }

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

            firebaseAnalytics = Firebase.analytics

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

            koin.get<AdsAppLifecycleObserver>().register(this)

            applicationScope.launch {
                val proStatusStore = koin.get<ProStatusStore>()
                runCatching {
                    val billingManager = koin.get<BillingManager>()
                    billingManager.startConnection()
                    val connected = billingManager.connectionState.first {
                        it == BillingState.CONNECTED || it == BillingState.CONNECT_FAILED
                    } == BillingState.CONNECTED

                    if (!connected) {
                        proStatusStore.resolveUnknownAsFree()
                        return@runCatching
                    }

                    when (val response = billingManager.queryPurchases()) {
                        is QueryResponse.Success -> {
                            val isPro = response.data.isNotEmpty()
                            setPurchased(isPro)
                            proStatusStore.resolve(isPro = isPro)
                        }

                        else -> proStatusStore.resolveUnknownAsFree()
                    }
                }.onFailure { proStatusStore.resolveUnknownAsFree() }
            }
        }
    }
}
