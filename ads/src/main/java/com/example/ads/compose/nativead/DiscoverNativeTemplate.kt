package com.example.ads.compose.nativead

import android.widget.ImageView
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ads.NativeAdColors
import com.example.ads.compose.AdSlotDefaults
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd

@Composable
internal fun DiscoverNativeTemplate(nativeAd: NativeAd, colors: NativeAdColors) {
    NativeAdSurface(Modifier.fillMaxSize(), cornerRadius = 28.dp, strokeWidth = 0.dp) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                AdAttributionBadge(colors)
                Spacer(modifier = Modifier.weight(1f))
                NativeAdChoicesView()
            }
            if (nativeAd.hasMedia()) {
                NativeAdMediaView(
                    modifier = Modifier.fillMaxWidth().weight(1f),
                    scaleType = ImageView.ScaleType.FIT_CENTER,
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }
            Column(
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    NativeAdIcon(nativeAd, size = 48.dp)
                    NativeAdHeadlineView(modifier = Modifier.weight(1f)) {
                        Text(
                            text = nativeAd.headline.orEmpty(),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = AdSlotDefaults.colors.headline,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                nativeAd.body?.takeIf { it.isNotBlank() }?.let { body ->
                    NativeAdBodyView {
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyMedium,
                            color = AdSlotDefaults.colors.body,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                NativeAdCta(
                    nativeAd = nativeAd,
                    colors = colors,
                    fillWidth = true,
                    verticalPadding = 16.dp,
                    shape = RoundedCornerShape(16.dp),
                )
            }
        }
    }
}
