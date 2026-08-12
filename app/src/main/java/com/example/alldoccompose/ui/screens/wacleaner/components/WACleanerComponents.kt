package com.example.alldoccompose.ui.screens.wacleaner.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.WhatsAppMediaEntity
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.util.formatStorageSize

@Composable
internal fun StorageIndicatorCard(
    modifier: Modifier = Modifier,
    waPercent: Float,
    waUsedBytes: Long,
    totalDeviceBytes: Long,
    freeDeviceBytes: Long,
) {
    val hasData = waUsedBytes > 0L
    val targetFraction = if (hasData) (waPercent / 100f).coerceIn(0.02f, 1f) else 0f

    val animatedFraction by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
        label = "WaProgress",
    )
    val animatedPercent by animateFloatAsState(
        targetValue = waPercent,
        animationSpec = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
        label = "WaPercent",
    )

    val percentLabel = when {
        !hasData -> stringResource(R.string.percent_label, 0)
        waPercent < 1f -> stringResource(R.string.less_than_one_percent)
        else -> stringResource(R.string.percent_label, animatedPercent.toInt())
    }

    val primary = MaterialTheme.colorScheme.primary
    val secondary = MaterialTheme.colorScheme.tertiary
    val trackColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
    val onAccent = AppTheme.extendedColors.onSoftAccent
    val onAccentMuted = AppTheme.extendedColors.onSoftAccentMuted

    val infinite = rememberInfiniteTransition(label = "WaStorageLux")
    val shimmerPhase by infinite.animateFloat(
        initialValue = -0.35f,
        targetValue = 1.35f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "shimmer",
    )
    val glowPulse by infinite.animateFloat(
        initialValue = 0.4f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "glow",
    )
    val ripplePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ripple",
    )

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = AppTheme.extendedColors.softAccent),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 18.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(R.string.wa_memory_used),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Medium,
                            color = onAccentMuted,
                            letterSpacing = 0.3.sp,
                        ),
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = waUsedBytes.formatStorageSize(),
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = onAccent,
                            fontSize = 26.sp,
                        ),
                    )
                    Text(
                        text = stringResource(
                            R.string.wa_storage_of_device,
                            totalDeviceBytes.formatStorageSize(),
                        ),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = onAccentMuted,
                        ),
                    )
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    primary.copy(alpha = 0.18f),
                                    secondary.copy(alpha = 0.28f),
                                )
                            )
                        )
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = percentLabel,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = primary,
                            fontSize = if (waPercent < 1f && hasData) 15.sp else 18.sp,
                        ),
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            LuxuryLinearProgress(
                progress = animatedFraction,
                showEffects = hasData && animatedFraction > 0f,
                primary = primary,
                secondary = secondary,
                trackColor = trackColor,
                shimmerPhase = shimmerPhase,
                glowPulse = glowPulse,
                ripplePhase = ripplePhase,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp),
            )

            Spacer(Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                StorageStatChip(
                    color = primary,
                    label = stringResource(R.string.used_label),
                    value = waUsedBytes.formatStorageSize(),
                    muted = onAccentMuted,
                    strong = onAccent,
                )
                StorageStatChip(
                    color = secondary,
                    label = stringResource(R.string.device_free),
                    value = freeDeviceBytes.formatStorageSize(),
                    muted = onAccentMuted,
                    strong = onAccent,
                    alignEnd = true,
                )
            }
        }
    }
}

@Composable
internal fun MediaSection(
    title: String,
    items: List<WhatsAppMediaEntity>,
    isLoading: Boolean,
    onSeeAll: () -> Unit,
    onPlay: (String) -> Unit
) {
    val totalSize = remember(items) { items.sumOf { it.sizeInBytes }.formatStorageSize() }

    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isLoading) title else "$title (${items.size})",
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
                Text(
                    text = if (isLoading) stringResource(R.string.scanning)
                    else stringResource(R.string.size_label, totalSize),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    ),
                )
            }
            if (!isLoading && items.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.see_all),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.Medium,
                    ),
                    modifier = Modifier.clickable(onClick = onSeeAll),
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        when {
            isLoading -> ShimmerThumbnailRow()
            items.isEmpty() -> EmptyMediaHint(title)
            else -> ThumbnailRow(items = items, onPlay = onPlay)
        }
    }
}

@Composable
internal fun MediaSectionDivider() {
    Spacer(Modifier.height(4.dp))
}
