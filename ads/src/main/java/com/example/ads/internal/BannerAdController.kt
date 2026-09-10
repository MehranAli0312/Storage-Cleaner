package com.example.ads.internal

import android.content.Context
import com.example.ads.AdFormat
import com.example.ads.AdPlacement
import com.example.ads.BannerStyle
import com.google.android.libraries.ads.mobile.sdk.banner.AdSize
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAdRequest

internal class BannerAdController(
    private val context: Context,
    private val gate: AdGate,
    private val log: AdsLog,
) {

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
