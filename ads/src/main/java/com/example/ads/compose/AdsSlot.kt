package com.example.ads.compose

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import com.example.ads.AdPlacement
import com.example.ads.AdSlotStyle
import com.example.ads.AdsManager
import org.koin.compose.koinInject

/**
 * A placement-driven ad slot: the screen says *where*, the module decides *what*.
 *
 * ```
 * AdsSlot(placement = AdPlacement.Home)
 * ```
 *
 * The style comes from the app's `AdSlotStyleProvider`, which is where Remote Config plugs in. A
 * placement can therefore switch between a collapsible banner and a large native ad at runtime with
 * no screen change at all. Pass [style] to override the resolved value for a specific call site.
 *
 * This is the composable most screens should use; [AdsBanner] and [AdsNative] are there for when a
 * screen genuinely needs to pin one format.
 */
@Composable
fun AdsSlot(
    placement: AdPlacement,
    modifier: Modifier = Modifier,
    style: AdSlotStyle? = null,
    showPlaceholderWhileLoading: Boolean = true,
) {
    val adsManager: AdsManager = koinInject()
    val isPro by adsManager.isPro.collectAsState()
    if (isPro) return

    when (val resolved = style ?: adsManager.styleFor(placement)) {
        AdSlotStyle.Hidden -> Unit

        is AdSlotStyle.Banner -> AdsBanner(
            placement = placement,
            modifier = modifier,
            style = resolved.style,
            showPlaceholderWhileLoading = showPlaceholderWhileLoading,
        )

        is AdSlotStyle.Native -> AdsNative(
            placement = placement,
            modifier = modifier,
            design = resolved.design,
            showPlaceholderWhileLoading = showPlaceholderWhileLoading,
        )
    }
}
