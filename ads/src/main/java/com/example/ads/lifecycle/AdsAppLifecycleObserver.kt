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

class AdsAppLifecycleObserver internal constructor(
    private val adsManager: AdsManager,
    private val state: AdsRuntimeState,
    private val scope: CoroutineScope,
) : DefaultLifecycleObserver, Application.ActivityLifecycleCallbacks {

    private var currentActivity: Activity? = null

    var appOpenEnabled: () -> Boolean = { false }

    var appOpenPlacement: AdPlacement = AdPlacement.Default

    var onAppOpenFinished: (AdResult) -> Unit = {}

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
