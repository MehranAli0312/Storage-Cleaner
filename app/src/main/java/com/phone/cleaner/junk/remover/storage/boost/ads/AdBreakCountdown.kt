package com.phone.cleaner.junk.remover.storage.boost.ads

import androidx.annotation.MainThread
import com.example.ads.AdResult
import com.example.ads.AdsManager
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class AdBreakCountdown(
    private val adsManager: AdsManager,
) {

    private val _isVisible = MutableStateFlow(false)
    val isVisible: StateFlow<Boolean> = _isVisible.asStateFlow()

    private var countdown: CompletableDeferred<Boolean>? = null

    private var hostCount = 0

    @MainThread
    fun onHostAttached() {
        hostCount++
    }

    @MainThread
    fun onHostDetached() {
        hostCount = (hostCount - 1).coerceAtLeast(0)
        if (hostCount == 0) countdown?.complete(false)
    }

    @MainThread
    fun onCountdownFinished() {
        countdown?.complete(true)
    }

    @MainThread
    fun onRemoveAdsClick(): Boolean = countdown?.complete(false) == true

    @MainThread
    suspend fun showAfterCountdown(showAd: suspend () -> AdResult): AdResult? {
        if (hostCount == 0) return showAd()
        if (countdown != null) return null

        val current = CompletableDeferred<Boolean>()
        countdown = current
        _isVisible.value = true
        return try {
            if (current.await()) showThenHide(showAd) else null
        } finally {
            _isVisible.value = false
            countdown = null
        }
    }

    private suspend fun showThenHide(showAd: suspend () -> AdResult): AdResult = coroutineScope {
        val hideWhenAdVisible = launch {
            adsManager.isFullScreenAdVisible.first { visible -> visible }
            _isVisible.value = false
        }
        try {
            showAd()
        } finally {
            hideWhenAdVisible.cancel()
        }
    }
}
