package com.phone.cleaner.junk.remover.storage.boost.ads

import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.withResumed
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AdsRemoteConfigStore
import com.example.ads.AdPlacement
import com.example.ads.AdResult
import com.example.ads.AdsManager
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class InnerInterstitialAds(
    private val adsManager: AdsManager,
    private val store: AdsRemoteConfigStore,
) {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private val isShowing = AtomicBoolean(false)

    private var loadJob: Job? = null

    @Volatile
    private var cappingStartedAt = NOT_STARTED

    private val placement: AdPlacement get() = AdPlacement.InnerInterstitial

    private val isEnabled: Boolean
        get() = adsManager.fullscreenStyleFor(placement).isVisible

    private val cappingMs: Long
        get() = TimeUnit.SECONDS.toMillis(
            store.current.innerInterstitialCappingSeconds.coerceAtLeast(0L),
        )

    private val isCappingDone: Boolean
        get() = cappingStartedAt != NOT_STARTED &&
            SystemClock.elapsedRealtime() - cappingStartedAt >= cappingMs

    fun startCapping() {
        if (cappingStartedAt == NOT_STARTED) restartCapping()
    }

    fun onOtherFullScreenAdShown() {
        if (cappingStartedAt != NOT_STARTED) restartCapping()
    }

    fun showThen(activity: ComponentActivity?, onContinue: () -> Unit) {
        if (isShowing.get()) return
        if (activity == null || !isEnabled || !isCappingDone) {
            onContinue()
            return
        }
        if (!adsManager.isLoadedOnDemand(placement)) {
            requestLoad()
            onContinue()
            return
        }
        if (!isShowing.compareAndSet(false, true)) return
        activity.lifecycleScope.launch {
            try {
                val result = runCatching { adsManager.showOnDemand(activity, placement) }
                    .getOrElse { error -> AdResult.Failed(error.message.orEmpty()) }
                if (result == AdResult.Shown) restartCapping() else requestLoad()
            } finally {
                isShowing.set(false)
            }
            activity.lifecycle.withResumed { onContinue() }
        }
    }

    private fun restartCapping() {
        loadJob?.cancel()
        cappingStartedAt = SystemClock.elapsedRealtime()
        val loadDelayMs = (cappingMs - LOAD_BEFORE_CAPPING_END_MS).coerceAtLeast(0L)
        loadJob = scope.launch {
            delay(loadDelayMs)
            requestLoad()
        }
    }

    private fun requestLoad() {
        if (!isEnabled || adsManager.isLoadedOnDemand(placement)) return
        adsManager.loadOnDemand(placement)
    }

    private companion object {
        const val NOT_STARTED = -1L
        val LOAD_BEFORE_CAPPING_END_MS = TimeUnit.SECONDS.toMillis(10L)
    }
}
