package com.phone.cleaner.junk.remover.storage.boost.topLevel

import android.app.Application
import coil.Coil
import coil.ImageLoader
import coil.decode.VideoFrameDecoder
import com.android.billingclient.api.Purchase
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.koin.android.ext.koin.androidContext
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
                )
            }.koin

            firebaseAnalytics = Firebase.analytics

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
}