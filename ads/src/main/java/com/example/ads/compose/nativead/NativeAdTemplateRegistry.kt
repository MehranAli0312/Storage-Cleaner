package com.example.ads.compose.nativead

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.example.ads.NativeAdDesign
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd

/**
 * The one mapping from a [NativeAdDesign] to the composable that renders it.
 *
 * This is the whole extension point for the native design system. To add `CUSTOM_4`:
 *  1. add the constant to [NativeAdDesign],
 *  2. write the template composable in `NativeAdTemplates.kt`,
 *  3. add one branch here.
 *
 * No public API changes, no new entry point, and every existing screen can select it immediately -
 * either by passing it to `AdsNative`, or through the app's `AdSlotStyleProvider` / Remote Config.
 */
internal object NativeAdTemplateRegistry {

    @Composable
    fun Render(design: NativeAdDesign, nativeAd: NativeAd, modifier: Modifier = Modifier) {
        NativeAdContainer(nativeAd = nativeAd, modifier = modifier) {
            when (design) {
                NativeAdDesign.SMALL -> SmallNativeTemplate(nativeAd)
                NativeAdDesign.MEDIUM -> MediumNativeTemplate(nativeAd)
                NativeAdDesign.LARGE -> LargeNativeTemplate(nativeAd)
            }
        }
    }

    /** Approximate height reserved for a design's loading placeholder, in dp. */
    fun placeholderHeightDp(design: NativeAdDesign): Int = when (design) {
        NativeAdDesign.SMALL -> 72
        NativeAdDesign.MEDIUM -> 260
        NativeAdDesign.LARGE -> 320
    }
}
