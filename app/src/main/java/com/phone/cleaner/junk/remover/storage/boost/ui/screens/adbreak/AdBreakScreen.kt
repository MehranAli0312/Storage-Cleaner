package com.phone.cleaner.junk.remover.storage.boost.ui.screens.adbreak

import android.view.ViewGroup
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.ui.window.DialogWindowProvider
import com.phone.cleaner.junk.remover.storage.boost.ads.AdBreakCountdown
import com.phone.cleaner.junk.remover.storage.boost.ui.common.applyAppImmersiveSystemBars
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.adbreak.components.AdBreakContent
import org.koin.compose.koinInject

@Composable
fun AdBreakScreen(
    onRemoveAdsClick: () -> Unit,
    adBreakCountdown: AdBreakCountdown = koinInject(),
) {
    DisposableEffect(adBreakCountdown) {
        adBreakCountdown.onHostAttached()
        onDispose { adBreakCountdown.onHostDetached() }
    }

    val isVisible by adBreakCountdown.isVisible.collectAsState()
    if (!isVisible) return

    Dialog(
        onDismissRequest = {},
        properties = DialogProperties(
            dismissOnBackPress = false,
            dismissOnClickOutside = false,
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false,
        ),
    ) {
        FullScreenImmersiveDialogWindow()
        AdBreakContent(
            onCountdownFinished = adBreakCountdown::onCountdownFinished,
            onRemoveAdsClick = {
                if (adBreakCountdown.onRemoveAdsClick()) onRemoveAdsClick()
            },
        )
    }
}

@Composable
private fun FullScreenImmersiveDialogWindow() {
    val dialogWindow = (LocalView.current.parent as? DialogWindowProvider)?.window ?: return
    SideEffect {
        dialogWindow.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.MATCH_PARENT,
        )
        dialogWindow.setDimAmount(0f)
        dialogWindow.applyAppImmersiveSystemBars()
    }
}
