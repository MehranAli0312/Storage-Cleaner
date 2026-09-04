/*
 * Adapted from the official Google Mobile Ads Next-Gen sample "NativeComposeUtility.kt"
 * (github.com/googleads/gma-next-gen-sdk-android-examples), Copyright 2026 Google LLC,
 * licensed under the Apache License, Version 2.0.
 *
 * These are the SDK-facing plumbing for rendering a native ad in Compose. They stay internal to
 * this module: feature code never touches NativeAdView, MediaView or asset registration.
 */
package com.example.ads.compose.nativead

import android.view.ViewGroup
import android.widget.ImageView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.ComposeView
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.libraries.ads.mobile.sdk.common.AdChoicesView
import com.google.android.libraries.ads.mobile.sdk.nativead.MediaView
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAdView

internal val LocalNativeAd = staticCompositionLocalOf<NativeAd?> { null }

internal val LocalNativeAdView = staticCompositionLocalOf<NativeAdView?> { null }

/**
 * Lets the [MediaView] created deep in the template hand itself back to the [NativeAdContainer]
 * that must pass it to `registerNativeAd`.
 */
internal val LocalMediaViewRegister = staticCompositionLocalOf<(MediaView?) -> Unit> { {} }

/**
 * Wraps a [NativeAdView] so a Compose template can be rendered inside it and its asset views
 * registered with the SDK. Registration is what makes clicks, impressions and the AdChoices overlay
 * work, so every template must be hosted by this container.
 */
@Composable
internal fun NativeAdContainer(
    nativeAd: NativeAd,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val nativeAdViewRef = remember { mutableStateOf<NativeAdView?>(null) }
    val mediaViewRef = remember { mutableStateOf<MediaView?>(null) }

    AndroidView(
        factory = { context ->
            val composeView = ComposeView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
            }
            NativeAdView(context).apply {
                layoutParams = ViewGroup.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                )
                addView(composeView)
                nativeAdViewRef.value = this
            }
        },
        modifier = modifier,
        update = { view ->
            val composeView = view.getChildAt(0) as? ComposeView
            composeView?.setContent {
                val registerMediaView: (MediaView?) -> Unit =
                    remember { { mediaView -> mediaViewRef.value = mediaView } }
                CompositionLocalProvider(
                    LocalNativeAdView provides view,
                    LocalNativeAd provides nativeAd,
                    LocalMediaViewRegister provides registerMediaView,
                ) {
                    content()
                }
            }
        },
    )

    val currentNativeAd by rememberUpdatedState(nativeAd)
    val currentNativeAdView = nativeAdViewRef.value
    val currentMediaView = mediaViewRef.value

    DisposableEffect(currentNativeAd, currentNativeAdView, currentMediaView) {
        currentNativeAdView?.register(currentNativeAd, currentMediaView)
        // The SDK unregisters automatically when the NativeAdView leaves the window. Destroying the
        // NativeAd itself is the caller's job and happens in AdsNative.
        onDispose { }
    }
}

private fun NativeAdView.register(nativeAd: NativeAd, mediaView: MediaView?) {
    if (mediaView != null) {
        // Registering after a layout pass, so the media view is measured. Registering while it is
        // still 0x0 makes the SDK's native validator reject the impression.
        mediaView.post { registerNativeAd(nativeAd, mediaView) }
    } else {
        registerNativeAd(nativeAd, null)
    }
}

@Composable
internal fun NativeAdHeadlineView(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val nativeAdView = LocalNativeAdView.current ?: return
    AndroidView(
        factory = { context -> ComposeView(context) },
        modifier = modifier,
        update = { view ->
            nativeAdView.headlineView = view
            view.setContent(content)
        },
    )
}

@Composable
internal fun NativeAdBodyView(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val nativeAdView = LocalNativeAdView.current ?: return
    AndroidView(
        factory = { context -> ComposeView(context) },
        modifier = modifier,
        update = { view ->
            nativeAdView.bodyView = view
            view.setContent(content)
        },
    )
}

@Composable
internal fun NativeAdCallToActionView(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val nativeAdView = LocalNativeAdView.current ?: return
    AndroidView(
        factory = { context -> ComposeView(context) },
        modifier = modifier,
        update = { view ->
            nativeAdView.callToActionView = view
            view.setContent(content)
        },
    )
}

@Composable
internal fun NativeAdIconView(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val nativeAdView = LocalNativeAdView.current ?: return
    AndroidView(
        factory = { context -> ComposeView(context) },
        modifier = modifier,
        update = { view ->
            nativeAdView.iconView = view
            view.setContent(content)
        },
    )
}

@Composable
internal fun NativeAdAdvertiserView(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val nativeAdView = LocalNativeAdView.current ?: return
    AndroidView(
        factory = { context -> ComposeView(context) },
        modifier = modifier,
        update = { view ->
            nativeAdView.advertiserView = view
            view.setContent(content)
        },
    )
}

@Composable
internal fun NativeAdStarRatingView(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    val nativeAdView = LocalNativeAdView.current ?: return
    AndroidView(
        factory = { context -> ComposeView(context) },
        modifier = modifier,
        update = { view ->
            nativeAdView.starRatingView = view
            view.setContent(content)
        },
    )
}

@Composable
internal fun NativeAdMediaView(
    modifier: Modifier = Modifier,
    scaleType: ImageView.ScaleType? = ImageView.ScaleType.CENTER_CROP,
) {
    val registerMediaView = LocalMediaViewRegister.current
    AndroidView(
        factory = { context -> MediaView(context) },
        modifier = modifier,
        update = { view ->
            registerMediaView(view)
            scaleType?.let { view.imageScaleType = it }
        },
    )
    DisposableEffect(Unit) { onDispose { registerMediaView(null) } }
}

@Composable
internal fun NativeAdChoicesView(modifier: Modifier = Modifier) {
    val nativeAdView = LocalNativeAdView.current ?: return
    AndroidView(
        factory = { context ->
            AdChoicesView(context).apply {
                minimumWidth = 15
                minimumHeight = 15
            }
        },
        modifier = modifier,
        update = { view -> nativeAdView.adChoicesView = view },
    )
}
