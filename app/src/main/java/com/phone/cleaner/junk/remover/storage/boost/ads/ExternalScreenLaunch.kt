package com.phone.cleaner.junk.remover.storage.boost.ads

import com.example.ads.lifecycle.AdsAppLifecycleObserver
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

// Marks that the app itself is opening another app's screen, so coming back from it does not
// trigger an app-open ad. Activity launches are covered by MainActivity; call this from places
// that start activities from a service or application context.
object ExternalScreenLaunch : KoinComponent {

    private val observer: AdsAppLifecycleObserver by inject()

    fun mark() {
        runCatching { observer.onExternalScreenLaunched() }
    }
}
