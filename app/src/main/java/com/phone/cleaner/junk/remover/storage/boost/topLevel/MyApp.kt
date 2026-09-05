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


// Custom Application class to initialize Koin for dependency injection
class MyApp : Application() {

    /** Outlives every screen, for the startup work that must not be tied to one. */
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


    // Called when the application is starting, before any activity, service, or receiver objects have been created
    override fun onCreate() {
        super.onCreate()

        try {

            // Register VideoFrameDecoder so Coil can extract thumbnails from video URIs
            Coil.setImageLoader(
                ImageLoader.Builder(this)
                    .components {
                        add(VideoFrameDecoder.Factory())
                    }
                    .crossfade(true)
                    .build()
            )

            // Initialize Koin for dependency injection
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

            // The daily planner is a chain of one-time work requests, and a chain can be
            // broken by a force stop or a "clear data". Re-syncing on every start is what
            // repairs it; the scheduler keeps an existing slot rather than moving it, and
            // cancels everything outright when the user has switched notifications off.
            applicationScope.launch {
                runCatching { koin.get<NotificationScheduler>().sync() }
            }

        } catch (_: Exception) {
        }
    }

    /**
     * Brings the ads module up, in the order the splash interstitial depends on.
     *
     * Nothing here blocks and nothing here waits for anything else. `initialize` moves its own
     * blocking work off the main thread, `splashAdsLoads` only registers interest, and billing
     * answers whenever it answers. The splash is what waits, and only ever with a ceiling.
     *
     * Guarded as a whole: an ad module that fails to start must not cost the app its notification
     * scheduling, which is the next thing `onCreate` does.
     */
    private fun startAds(koin: Koin) {
        runCatching {
            val adsManager = koin.get<AdsManager>()

            // Applies cached UMP consent and initialises the SDK. No Activity needed; the consent
            // *form*, if one is due, is raised later from MainActivity.
            adsManager.initialize()

            // Registers the splash placement for warm-up. The load itself starts the moment the
            // SDK is ready and consent allows it, and again whenever Remote Config changes.
            splashAdsLoads(adsManager)

            // Started here rather than from the first Activity purely to win time. On a first
            // launch the splash cannot preload until Remote Config says the placement is on, so
            // every millisecond this fetch starts earlier is a millisecond the ad has to arrive.
            // It needs no Activity and no network for its first pass.
            koin.get<AppFirebaseRemote>().create()

            // Foreground tracking for the ad gate. App Open on resume stays off - its
            // `appOpenEnabled` default is `{ false }` and this app does not wire that placement.
            koin.get<AdsAppLifecycleObserver>().register(this)

            // Billing has to be asked at launch, not when the upgrade screen opens: until it
            // answers, pro status is UNKNOWN and no full-screen ad may be presented at all.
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