package com.phone.cleaner.junk.remover.storage.boost.ui.screens.bottomSheet

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.example.ads.AdPlacement
import com.phone.cleaner.junk.remover.storage.boost.ads.PremiumFeatureReward
import com.phone.cleaner.junk.remover.storage.boost.ads.ScreenAds
import com.phone.cleaner.junk.remover.storage.boost.ads.rememberScreenAds

@Stable
class PremiumFeatureGate internal constructor(
    private val screenAds: ScreenAds,
) {

    var isDialogVisible by mutableStateOf(false)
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
        screenAds.loadAndShow(
            placement = AdPlacement.PremiumFeatureReward,
            onShown = {
                isAdLoading = false
                isDialogVisible = false
            },
        ) { result ->
            isAdLoading = false
            if (result.wasRewarded || !result.wasShown) unlock() else isDialogVisible = true
        }
    }

    fun dismiss() {
        if (isAdLoading) return
        isDialogVisible = false
        pendingAction = null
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
    return remember(screenAds) { PremiumFeatureGate(screenAds) }
}

@Composable
fun PremiumFeatureGateDialog(
    gate: PremiumFeatureGate,
    onGoPremiumClick: () -> Unit,
) {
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
