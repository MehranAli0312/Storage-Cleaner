package com.example.alldoccompose.topLevel

import android.app.Application
import coil.Coil
import coil.ImageLoader
import coil.decode.VideoFrameDecoder
import com.example.alldoccompose.di.localModule
import com.example.alldoccompose.di.remoteModule
import com.example.alldoccompose.di.repositoryModule
import com.example.alldoccompose.di.useCaseModule
import com.example.alldoccompose.di.viewModelModule
import com.google.firebase.Firebase
import com.google.firebase.analytics.FirebaseAnalytics
import com.google.firebase.analytics.analytics
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin


// Custom Application class to initialize Koin for dependency injection
class MyApp : Application() {

    companion object {
        var firebaseAnalytics: FirebaseAnalytics? = null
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
                modules(localModule, remoteModule, repositoryModule, useCaseModule, viewModelModule)
            }

            firebaseAnalytics = Firebase.analytics

        } catch (_: Exception) {
        }
    }
}