package com.example.ads.internal

import android.content.Context
import com.example.ads.AdFormat
import com.example.ads.AdPlacement
import com.example.ads.BannerStyle
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest

/**
 * Builds banner requests. It deliberately owns no view and no Activity: the composable that renders
 * the ad creates its own `AdView` and destroys it on dispose, so there is no shared banner instance
 * and no leaked Activity - both of which the old global `Banner` object had.
 *
 * Returning `null` means the gate said no (pro user, no consent, offline, or no ad unit).
 */
internal class BannerAdController(
    private val context: Context,
    private val gate: AdGate,
    private val log: AdsLog,
) {

    /**
     * @param widthDp the measured width of the slot. Sizing is always adaptive - the old module
     *   hard-coded [AdSize.BANNER] and never called its own adaptive helper, which cost fill.
     */
    fun buildRequest(
        placement: AdPlacement,
        style: BannerStyle,
        widthDp: Int,
    ): BannerAdRequest? {
        val adUnitId = gate.resolveRequestableUnit(AdFormat.BANNER, placement) ?: return null
        val adSize = adSizeFor(style, widthDp)
        log.d("Banner request for ${placement.id}: $style ${adSize.width}x${adSize.height}")
        return AdRequests.banner(adUnitId, adSize, style)
    }

    fun adSizeFor(style: BannerStyle, widthDp: Int): AdSize {
        val width = widthDp.coerceAtLeast(MIN_BANNER_WIDTH_DP)
        return when (style) {
            BannerStyle.INLINE ->
                AdSize.getCurrentOrientationInlineAdaptiveBannerAdSize(context, width)

            BannerStyle.ADAPTIVE,
            BannerStyle.COLLAPSIBLE_TOP,
            BannerStyle.COLLAPSIBLE_BOTTOM,
                -> AdSize.getLargeAnchoredAdaptiveBannerAdSize(context, width)
        }
    }

    fun onLoaded(placement: AdPlacement) = log.d("Banner loaded for ${placement.id}")

    fun onFailed(placement: AdPlacement, message: String) =
        log.w("Banner failed for ${placement.id}: $message")

    private companion object {
        const val MIN_BANNER_WIDTH_DP = 320
    }
}
