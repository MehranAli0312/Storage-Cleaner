package com.phone.cleaner.junk.remover.storage.boost.topLevel

import android.app.Application
import coil.Coil
import coil.ImageLoader
import coil.decode.VideoFrameDecoder
import com.android.billingclient.api.Purchase
import com.phone.cleaner.junk.remover.storage.boost.di.localModule
import com.phone.cleaner.junk.remover.storage.boost.di.repositoryModule
import com.phone.cleaner.junk.remover.storage.boost.di.useCaseModule
import com.phone.cleaner.junk.remover.storage.boost.di.viewModelModule
import com.example.common.Constants.isProVersion
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import java.util.concurrent.CopyOnWriteArrayList


// Custom Application class to initialize Koin for dependency injection
class MyApp : Application() {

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
            startKoin {
                androidContext(this@MyApp)
                modules(localModule, repositoryModule, useCaseModule, viewModelModule)
            }

            firebaseAnalytics = Firebase.analytics

        } catch (_: Exception) {
        }
    }
}