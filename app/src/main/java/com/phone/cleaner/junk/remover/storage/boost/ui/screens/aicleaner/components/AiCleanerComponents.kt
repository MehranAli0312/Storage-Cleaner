package com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.models.LargeFileEntity
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.io.File

@Composable
internal fun AiStorageIndicatorCard(
    modifier: Modifier = Modifier,
    usedPercent: Float,
    usedBytes: Long,
    totalDeviceBytes: Long,
) {
    val animatedPercent by animateFloatAsState(
        targetValue = usedPercent,
        animationSpec = tween(durationMillis = 1200),
        label = "AiPercent",
    )
    val hasData = usedBytes > 0L
    val visualPercent by animateFloatAsState(
        targetValue = if (hasData) usedPercent.coerceAtLeast(2f) else 0f,
        animationSpec = tween(durationMillis = 1200),
        label = "AiPercentVisual",
    )
    val percentLabel = when {
        !hasData -> stringResource(R.string.percent_label, 0)
        usedPercent < 1f -> stringResource(R.string.less_than_one_percent)
        else -> stringResource(R.string.percent_label, animatedPercent.toInt())
    }

    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(100.dp),
            ) {
                val trackColor = MaterialTheme.colorScheme.primaryContainer
                val progressColor = MaterialTheme.colorScheme.primary
                androidx.compose.foundation.Canvas(modifier = Modifier.fillMaxSize()) {
                    val strokeWidth = 10.dp.toPx()
                    val sweepAngle = 270f * (visualPercent / 100f)
                    drawArc(
                        color = trackColor,
                        startAngle = 135f,
                        sweepAngle = 270f,
                        useCenter = false,
                        style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                    )
                    if (sweepAngle > 0f) {
                        drawArc(
                            color = progressColor,
                            startAngle = 135f,
                            sweepAngle = sweepAngle,
                            useCenter = false,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )
                    }
                }
                Text(
                    text = percentLabel,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        fontSize = if (usedPercent < 1f && hasData) 14.sp else 20.sp,
                    ),
                )
            }

            Spacer(Modifier.width(20.dp))

            Column {
                Text(
                    text = stringResource(R.string.memory_used),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Normal,
                        color = AppTheme.extendedColors.onSoftAccentMuted,
                    ),
                )
                Text(
                    text = usedBytes.formatStorageSize(),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Medium,
                        color = AppTheme.extendedColors.onSoftAccent,
                    ),
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = stringResource(R.string.remaining_memory),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Normal,
                        color = AppTheme.extendedColors.onSoftAccentMuted,
                    ),
                )
                Text(
                    text = stringResource(
                        R.string.of_storage,
                        totalDeviceBytes.formatStorageSize()
                    ),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Medium,
                        color = AppTheme.extendedColors.onSoftAccent,
                    ),
                )
            }
        }
    }
}

@Composable
internal fun AiMediaSection(
    title: String,
    count: Int,
    totalBytes: Long,
    isLoading: Boolean,
    onSeeAll: () -> Unit,
    content: @Composable () -> Unit,
) {
    Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = if (isLoading) title else "$title ($count)",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                )
                Text(
                    text = if (isLoading) stringResource(R.string.scanning)
                    else stringResource(R.string.size_label, totalBytes.formatStorageSize()),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    ),
                )
            }
            if (!isLoading && count > 0) {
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
            isLoading -> AiShimmerThumbnailRow()
            count == 0 -> AiEmptyHint(title)
            else -> content()
        }
    }
}

@Composable
internal fun AiImageThumbnailRow(
    items: List<MediaFile>,
    onPreview: (String) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items = items.take(20), key = { it.path }) { file ->
            AsyncImage(
                model = ImageRequest.Builder(LocalContext.current)
                    .data(File(file.path))
                    .crossfade(true)
                    .build(),
                contentDescription = file.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer,
                        RoundedCornerShape(10.dp)
                    )
                    .bounceClick { onPreview(file.path) },
                error = painterResource(R.drawable.ic_files),
            )
        }
    }
}

@Composable
internal fun AiVideoThumbnailRow(
    items: List<MediaFile>,
    onPlay: (String) -> Unit
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items = items.take(20), key = { it.path }) { file ->
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF1A1A2E), RoundedCornerShape(10.dp)),
                contentAlignment = Alignment.Center,
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(File(file.path))
                        .crossfade(true)
                        .build(),
                    contentDescription = file.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
                Image(
                    painter = painterResource(R.drawable.ic_video_play),
                    contentDescription = null,
                    modifier = Modifier.bounceClick { onPlay(file.path) }
                )
            }
        }
    }
}

@Composable
internal fun AiApkThumbnailRow(items: List<AppInfo>) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items = items.take(20), key = { it.path }) { apk ->
            val imageBitmap = remember(apk.icon) {
                apk.icon?.toBitmap(width = 128, height = 128)?.asImageBitmap()
            }

            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(
                        MaterialTheme.colorScheme.secondaryContainer,
                        RoundedCornerShape(10.dp)
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = apk.appName,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(RoundedCornerShape(8.dp)),
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_apk_cache),
                        contentDescription = apk.appName,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(24.dp),
                    )
                }
            }
        }
    }
}

@Composable
internal fun AiLargeFileThumbnailRow(
    items: List<LargeFileEntity>,
    onPlay: (String) -> Unit,
    onPreview: (String) -> Unit,
) {
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(items = items.take(20), key = { it.path }) { file ->
            AiLargeFileThumbnail(file = file, onPlay = onPlay, onPreview = onPreview)
        }
    }
}

@Composable
internal fun AiSectionDivider() {
    Spacer(Modifier.height(4.dp))
}
