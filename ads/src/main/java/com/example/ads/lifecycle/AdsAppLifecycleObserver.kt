package com.example.ads.lifecycle

import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.example.ads.AdFormat
import com.example.ads.AdPlacement
import com.example.ads.AdResult
import com.example.ads.AdsManager
import com.example.ads.internal.AdsRuntimeState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

/**
 * Tracks foreground state for the ad gate and, optionally, shows an app open ad when the app
 * returns to the foreground.
 *
 * This replaces the ad-specific half of the app's own `AppObserver`. The app keeps whatever
 * lifecycle logic it needs for its own features; everything ad-related lives here so a new project
 * gets app open handling by registering one object.
 */
class AdsAppLifecycleObserver internal constructor(
    private val adsManager: AdsManager,
    private val state: AdsRuntimeState,
    private val scope: CoroutineScope,
) : DefaultLifecycleObserver, Application.ActivityLifecycleCallbacks {

    private var currentActivity: Activity? = null

    /**
     * When set, the app open ad is shown on each foreground transition. Return false to skip - for
     * example while a splash screen is still running, or when the app itself brought the user back.
     */
    var appOpenEnabled: () -> Boolean = { false }

    /** Placement used for the app open ad. */
    var appOpenPlacement: AdPlacement = AdPlacement.Default

    /** Invoked after an app open attempt completes, whether or not an ad was shown. */
    var onAppOpenFinished: (AdResult) -> Unit = {}

    /** Registers this observer for both process lifecycle and activity tracking. */
    fun register(application: Application) {
        ProcessLifecycleOwner.get().lifecycle.addObserver(this)
        application.registerActivityLifecycleCallbacks(this)
    }

    fun unregister(application: Application) {
        ProcessLifecycleOwner.get().lifecycle.removeObserver(this)
        application.unregisterActivityLifecycleCallbacks(this)
        currentActivity = null
    }

    override fun onStart(owner: LifecycleOwner) {
        state.setForeground(true)
        if (!appOpenEnabled()) return

        val activity = currentActivity ?: return
        scope.launch {
            adsManager.preload(AdFormat.APP_OPEN, placement = appOpenPlacement)
            val result = adsManager.showAppOpen(activity, appOpenPlacement)
            onAppOpenFinished(result)
        }
    }

    override fun onStop(owner: LifecycleOwner) {
        state.setForeground(false)
    }

    override fun onActivityStarted(activity: Activity) {
        // Never retarget while an ad owns the screen: the ad's own Activity would be captured.
        if (!state.fullScreenAdVisible.value) currentActivity = activity
    }

    override fun onActivityDestroyed(activity: Activity) {
        if (currentActivity === activity) currentActivity = null
    }

    override fun onActivityCreated(activity: Activity, savedInstanceState: Bundle?) = Unit
    override fun onActivityResumed(activity: Activity) = Unit
    override fun onActivityPaused(activity: Activity) = Unit
    override fun onActivityStopped(activity: Activity) = Unit
    override fun onActivitySaveInstanceState(activity: Activity, outState: Bundle) = Unit
}
