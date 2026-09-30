package com.example.ads.lifecycle

import android.app.Activity
import android.app.Application
import android.os.Bundle
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.example.ads.AdPlacement
import com.example.ads.AdResult
import com.example.ads.AdsConfig
import com.example.ads.AdsManager
import com.example.ads.internal.AdsRuntimeState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds

class AdsAppLifecycleObserver internal constructor(
    private val adsManager: AdsManager,
    private val state: AdsRuntimeState,
    private val config: AdsConfig,
    private val scope: CoroutineScope,
) : DefaultLifecycleObserver, Application.ActivityLifecycleCallbacks {

    private var currentActivity: Activity? = null

    private var wentToBackground = false

    private var appOpenJob: Job? = null

    private val _isAppOpenLoading = MutableStateFlow(false)
    val isAppOpenLoading: StateFlow<Boolean> = _isAppOpenLoading.asStateFlow()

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
        val returningFromBackground = wentToBackground
        wentToBackground = false
        if (returningFromBackground) showAppOpenOnResume()
    }

    override fun onStop(owner: LifecycleOwner) {
        state.setForeground(false)
        wentToBackground = true
    }

    private fun showAppOpenOnResume() {
        if (appOpenJob?.isActive == true) return
        if (!appOpenEnabled() || !adsManager.isReady.value || adsManager.isPro.value) return
        val activity = currentActivity ?: return

        appOpenJob = scope.launch(Dispatchers.Main.immediate) {
            _isAppOpenLoading.value = true
            val timeout = launch {
                delay(config.appOpenLoadTimeoutMs.milliseconds)
                if (!_isAppOpenLoading.value) return@launch
                _isAppOpenLoading.value = false
                appOpenJob?.cancel()
            }
            try {
                val result = adsManager.showFullscreen(activity, appOpenPlacement) {
                    _isAppOpenLoading.value = false
                }
                onAppOpenFinished(result)
            } finally {
                timeout.cancel()
                _isAppOpenLoading.value = false
            }
        }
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
