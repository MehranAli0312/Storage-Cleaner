package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

@Composable
internal fun StorageIndicatorCard(
    modifier: Modifier = Modifier,
    waPercent: Float,
    waUsedBytes: Long,
    totalDeviceBytes: Long,
) {
    val hasData = waUsedBytes > 0L

    val animatedPercent by animateFloatAsState(
        targetValue = waPercent,
        animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
        label = "WaPercent",
    )
    val animatedFraction by animateFloatAsState(
        targetValue = if (hasData) (waPercent / 100f).coerceIn(0.02f, 1f) else 0f,
        animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
        label = "WaProgress",
    )

    val percentLabel = when {
        !hasData -> stringResource(R.string.percent_label, 0)
        waPercent < 1f -> stringResource(R.string.less_than_one_percent)
        else -> stringResource(R.string.percent_label, animatedPercent.toInt())
    }

    val onAccentMuted = Color.White.copy(alpha = 0.85f)

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primary),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(30.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Text(
                        text = stringResource(R.string.wa_memory_used),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = onAccentMuted,
                            fontSize = 11.sp,
                        ),
                    )
                    Text(
                        text = waUsedBytes.formatStorageSize(),
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 18.sp,
                        ),
                    )
                    Text(
                        text = stringResource(
                            R.string.wa_storage_of_device,
                            totalDeviceBytes.formatStorageSize(),
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Medium,
                            color = onAccentMuted,
                            fontSize = 11.sp,
                        ),
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(60.dp))
                        .background(Color.White.copy(alpha = 0.14f))
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = percentLabel,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                        ),
                    )
                }
            }

            WaStorageProgressBar(
                fraction = animatedFraction,
                modifier = Modifier.fillMaxWidth(),
            )
        }
    }
}

/** Flat track with a white fill showing how much of the device WhatsApp takes up. */
@Composable
private fun WaStorageProgressBar(
    fraction: Float,
    modifier: Modifier = Modifier,
) {
    val shape = RoundedCornerShape(60.dp)
    Box(
        modifier = modifier
            .height(6.dp)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.3f)),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(fraction.coerceIn(0f, 1f))
                .clip(shape)
                .background(Color.White),
        )
    }
}

@Composable
internal fun MediaSection(
    mediaType: WhatsAppMediaType,
    title: String,
    items: List<WhatsAppMediaEntity>,
    isLoading: Boolean,
    onSeeAll: () -> Unit,
    onPlay: (String) -> Unit,
) {
    val totalSize = remember(items) { items.sumOf { it.sizeInBytes }.formatStorageSize() }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                Text(
                    text = if (isLoading) title else "$title (${items.size})",
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                )
                Text(
                    text = if (isLoading) {
                        stringResource(R.string.scanning)
                    } else {
                        stringResource(R.string.size_label, totalSize)
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 12.sp,
                    ),
                )
            }
            if (!isLoading && items.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.see_all),
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                    ),
                    modifier = Modifier.clickable(onClick = onSeeAll),
                )
            }
        }

        when {
            isLoading -> ShimmerThumbnailRow(mediaType = mediaType)
            items.isEmpty() -> EmptyMediaHint(title)
            else -> ThumbnailRow(items = items, onPlay = onPlay)
        }
    }
}
