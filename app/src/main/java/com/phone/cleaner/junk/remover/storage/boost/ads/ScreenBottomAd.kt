package com.phone.cleaner.junk.remover.storage.boost.ads

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ads.AdPlacement
import com.example.ads.AdSlotStyle
import com.example.ads.AdsManager
import com.example.ads.compose.AdsSlot
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.AdsRemoteConfigStore
import com.phone.cleaner.junk.remover.storage.boost.ui.firebaseRemote.BottomAdPosition
import org.koin.compose.koinInject

data class BottomAdSlot(
    val placement: AdPlacement,
    val style: AdSlotStyle,
    val position: BottomAdPosition,
)

@Composable
fun rememberBottomAdSlot(isBottomBarVisible: Boolean): BottomAdSlot? {
    val adsManager: AdsManager = koinInject()
    val store: AdsRemoteConfigStore = koinInject()
    val isPro by adsManager.isPro.collectAsState()
    val config by store.config.collectAsState()

    if (isPro || !isBottomBarVisible) return null

    val placement = AdPlacement.HomeScreenBottom
    val style = config.slotStyleFor(placement)
    if (style == AdSlotStyle.Hidden) return null

    val position = config.positionFor(placement)
    if (position == BottomAdPosition.Off) return null

    return BottomAdSlot(placement, style, position)
}

@Composable
fun ScreenBottomAd(
    slot: BottomAdSlot,
    applyNavigationBarInsets: Boolean,
    modifier: Modifier = Modifier,
) {
    val insetsModifier =
        if (applyNavigationBarInsets) Modifier.navigationBarsPadding() else Modifier

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
            .padding(EdgePadding)
            // Keep the ad clear of the bottom navigation buttons to avoid accidental clicks.
            .padding(
                top = if (slot.position == BottomAdPosition.BelowBottomBar) BottomBarExtraGap else 0.dp,
                bottom = if (slot.position == BottomAdPosition.AboveBottomBar) BottomBarExtraGap else 0.dp,
            )
            .then(insetsModifier),
    ) {
        AdsSlot(
            placement = slot.placement,
            style = slot.style,
        )
    }
}

private val EdgePadding = 4.dp
private val BottomBarExtraGap = 12.dp
