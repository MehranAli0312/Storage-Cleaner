package com.example.ads.compose.nativead

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.graphics.drawable.toBitmap
import com.example.ads.R
import com.google.android.libraries.ads.mobile.sdk.nativead.NativeAd

/**
 * The built-in native designs.
 *
 * These are ordinary composables that theme themselves from [MaterialTheme], so a native ad picks
 * up the host app's colours and typography with no configuration. Adding a design means adding a
 * composable here and one line in [NativeAdTemplateRegistry] - no public API changes anywhere.
 */

/** Compact single row: icon, headline, advertiser, CTA. No media. */
@Composable
internal fun SmallNativeTemplate(nativeAd: NativeAd, modifier: Modifier = Modifier) {
    NativeAdSurface(modifier) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            NativeAdIcon(nativeAd, size = 40.dp)

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    AdAttributionBadge()
                    NativeAdChoicesView()
                }
                NativeAdHeadlineView {
                    Text(
                        text = nativeAd.headline.orEmpty(),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
                nativeAd.advertiser?.takeIf { it.isNotBlank() }?.let { advertiser ->
                    NativeAdAdvertiserView {
                        Text(
                            text = advertiser,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }

            NativeAdCta(nativeAd)
        }
    }
}

/** Icon, headline, body and CTA above a short media strip. */
@Composable
internal fun MediumNativeTemplate(nativeAd: NativeAd, modifier: Modifier = Modifier) {
    NativeAdSurface(modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NativeAdIcon(nativeAd, size = 40.dp)

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        AdAttributionBadge()
                        NativeAdChoicesView()
                    }
                    NativeAdHeadlineView {
                        Text(
                            text = nativeAd.headline.orEmpty(),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    nativeAd.body?.takeIf { it.isNotBlank() }?.let { body ->
                        NativeAdBodyView {
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            if (nativeAd.hasMedia()) {
                NativeAdMediaView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(120.dp)
                        .clip(RoundedCornerShape(8.dp)),
                )
            }

            NativeAdCta(nativeAd, fillWidth = true)
        }
    }
}

/** Media-led template: large media, then icon, headline, body and a full-width CTA. */
@Composable
internal fun LargeNativeTemplate(nativeAd: NativeAd, modifier: Modifier = Modifier) {
    NativeAdSurface(modifier) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                AdAttributionBadge()
                NativeAdChoicesView()
            }

            if (nativeAd.hasMedia()) {
                NativeAdMediaView(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(MEDIA_ASPECT_RATIO)
                        .clip(RoundedCornerShape(10.dp)),
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                NativeAdIcon(nativeAd, size = 44.dp)

                Column(modifier = Modifier.weight(1f)) {
                    NativeAdHeadlineView {
                        Text(
                            text = nativeAd.headline.orEmpty(),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    nativeAd.body?.takeIf { it.isNotBlank() }?.let { body ->
                        NativeAdBodyView {
                            Text(
                                text = body,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            }

            NativeAdCta(nativeAd, fillWidth = true)
        }
    }
}

// region shared pieces

@Composable
private fun NativeAdSurface(modifier: Modifier = Modifier, content: @Composable () -> Unit) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = SURFACE_ALPHA)),
    ) {
        content()
    }
}

@Composable
private fun AdAttributionBadge() {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(3.dp))
            .background(MaterialTheme.colorScheme.primary)
            .padding(horizontal = 4.dp, vertical = 1.dp),
    ) {
        Text(
            text = stringResource(R.string.ads_attribution_label),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onPrimary,
        )
    }
}

@Composable
private fun NativeAdIcon(nativeAd: NativeAd, size: androidx.compose.ui.unit.Dp) {
    val iconDrawable = nativeAd.icon?.drawable ?: return
    NativeAdIconView(modifier = Modifier.size(size)) {
        androidx.compose.foundation.Image(
            painter = BitmapPainter(iconDrawable.toBitmap().asImageBitmap()),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(size).clip(RoundedCornerShape(8.dp)),
        )
    }
}

@Composable
private fun NativeAdCta(nativeAd: NativeAd, fillWidth: Boolean = false) {
    val callToAction = nativeAd.callToAction?.takeIf { it.isNotBlank() } ?: return
    NativeAdCallToActionView(
        modifier = if (fillWidth) Modifier.fillMaxWidth() else Modifier.width(CtaWidth),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = callToAction,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

// endregion

private const val SURFACE_ALPHA = 0.4f
private const val MEDIA_ASPECT_RATIO = 1.78f
private val CtaWidth = 96.dp



/** True when the ad actually carries a media asset worth reserving space for. */
private fun NativeAd.hasMedia(): Boolean =
    mediaContent.hasVideoContent || mediaContent.mainImage != null
