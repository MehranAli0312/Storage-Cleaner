package com.example.ads.compose

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.view.ViewGroup
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import com.google.android.libraries.ads.mobile.sdk.banner.BannerAd

@Composable
internal fun BannerAdView(
    ad: BannerAd,
    widthDp: Int,
    heightDp: Int,
    containerColor: Color,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() } ?: return
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(heightDp.dp)
            .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        AndroidView(
            modifier = Modifier.size(widthDp.dp, heightDp.dp),
            factory = {
                val view = ad.getView(activity)
                (view.parent as? ViewGroup)?.removeView(view)
                view
            },
            onRelease = { view -> (view.parent as? ViewGroup)?.removeView(view) },
        )
    }
}

internal tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}
