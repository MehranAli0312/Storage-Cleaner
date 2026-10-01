package com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomSheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.example.ads.AdPlacement
import com.example.ads.AdResult
import com.phone.cleaner.junk.remover.storage.boost.ads.PremiumFeatureReward
import com.phone.cleaner.junk.remover.storage.boost.ads.ScreenAds
import com.phone.cleaner.junk.remover.storage.boost.ads.rememberScreenAds
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.CheckInternetConnectivityUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import org.koin.compose.koinInject

@Stable
class PremiumFeatureGate internal constructor(
    private val screenAds: ScreenAds,
    private val checkInternetConnectivity: CheckInternetConnectivityUseCase,
    private val scope: CoroutineScope,
) {

    var isDialogVisible by mutableStateOf(false)
        private set

    var isNoInternetVisible by mutableStateOf(false)
        private set

    var isAdLoading by mutableStateOf(false)
        private set

    private var pendingAction: (() -> Unit)? = null

    private val isLocked: Boolean
        get() = screenAds.styleFor(AdPlacement.PremiumFeatureReward).isVisible

    fun runUnlocked(action: () -> Unit) {
        if (!isLocked) {
            action()
            return
        }
        pendingAction = action
        isDialogVisible = true
    }

    fun watchAd() {
        if (isAdLoading) return
        isAdLoading = true
        scope.launch {
            if (!checkInternetConnectivity()) {
                showNoInternet()
                return@launch
            }
            screenAds.loadAndShow(
                placement = AdPlacement.PremiumFeatureReward,
                onShown = {
                    isAdLoading = false
                    isDialogVisible = false
                },
                onResult = ::onAdResult,
            )
        }
    }

    fun dismiss() {
        if (isAdLoading) return
        isDialogVisible = false
        pendingAction = null
    }

    fun dismissNoInternet() {
        if (!isNoInternetVisible) return
        isNoInternetVisible = false
        isDialogVisible = true
    }

    suspend fun dismissNoInternetWhenOnline() {
        checkInternetConnectivity.observe().first { connected -> connected }
        dismissNoInternet()
    }

    private fun onAdResult(result: AdResult) {
        when {
            result.wasRewarded -> {
                isAdLoading = false
                unlock()
            }

            result.wasShown -> {
                isAdLoading = false
                isDialogVisible = true
            }

            else -> scope.launch {
                val isOnline = checkInternetConnectivity()
                isAdLoading = false
                if (isOnline) unlock() else showNoInternet()
            }
        }
    }

    private fun showNoInternet() {
        isAdLoading = false
        isDialogVisible = false
        isNoInternetVisible = true
    }

    private fun unlock() {
        val action = pendingAction
        dismiss()
        action?.invoke()
    }
}

@Composable
fun rememberPremiumFeatureGate(): PremiumFeatureGate {
    val screenAds = rememberScreenAds()
    val checkInternetConnectivity: CheckInternetConnectivityUseCase = koinInject()
    val scope = rememberCoroutineScope()
    return remember(screenAds, checkInternetConnectivity, scope) {
        PremiumFeatureGate(screenAds, checkInternetConnectivity, scope)
    }
}

@Composable
fun PremiumFeatureGateDialog(
    gate: PremiumFeatureGate,
    onGoPremiumClick: () -> Unit,
) {
    if (gate.isNoInternetVisible) {
        LaunchedEffect(gate) { gate.dismissNoInternetWhenOnline() }
        NoInternetBottomSheet(
            onDismissRequest = gate::dismissNoInternet,
            onLaterClick = gate::dismissNoInternet,
        )
        return
    }
    if (!gate.isDialogVisible) return
    PremiumFeatureDialog(
        isAdLoading = gate.isAdLoading,
        onWatchAdClick = gate::watchAd,
        onGoPremiumClick = {
            gate.dismiss()
            onGoPremiumClick()
        },
        onDismissRequest = gate::dismiss,
    )
}
