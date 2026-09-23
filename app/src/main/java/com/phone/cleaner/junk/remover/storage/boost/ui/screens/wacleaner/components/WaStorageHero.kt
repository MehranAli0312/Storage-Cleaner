package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaMediaGroup
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.valentinilk.shimmer.shimmer

private val HeroShape = RoundedCornerShape(28.dp)
private val ChipShape = RoundedCornerShape(14.dp)
private val BarHeight = 10.dp
private const val MIN_SEGMENT_FRACTION = 0.03f
private const val PERCENT_MAX = 100f

@Composable
internal fun WaStorageHero(
    groups: List<WaMediaGroup>,
    totalDeviceBytes: Long,
    modifier: Modifier = Modifier,
) {
    val isLoading = groups.any { it.isLoading }
    val totalBytes = groups.sumOf { it.totalBytes }
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = AppTheme.extendedColors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(HeroShape)
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon3D(
                iconRes = R.drawable.ic_wa_glyph_chat,
                palette = Icon3DPalette.Mint,
                size = 56.dp,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.wa_media_label),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurfaceVariant,
                    ),
                )
                if (isLoading) {
                    HeroShimmer(width = 120, height = 26)
                    Spacer(modifier = Modifier.height(6.dp))
                    HeroShimmer(width = 150, height = 10)
                } else {
                    Text(
                        text = totalBytes.formatStorageSize(),
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = 30.sp,
                            lineHeight = 36.sp,
                            fontWeight = FontWeight.Black,
                            color = colorScheme.onBackground,
                        ),
                        maxLines = 1,
                    )
                    Text(
                        text = stringResource(
                            R.string.wa_storage_share,
                            storagePercentLabel(totalBytes, totalDeviceBytes),
                            totalDeviceBytes.formatStorageSize(),
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = colorScheme.onSurfaceVariant,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SegmentedBar(groups = groups, isLoading = isLoading)

        Spacer(modifier = Modifier.height(14.dp))

        groups.chunked(2).forEach { row ->
            Row(
                modifier = Modifier.padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                row.forEach { group ->
                    LegendItem(group = group, modifier = Modifier.weight(1f))
                }
            }
        }

        if (!isLoading && totalBytes > 0L) {
            Spacer(modifier = Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                DirectionChip(
                    text = stringResource(R.string.wa_received_size, groups.sumOf { it.receivedBytes }.formatStorageSize()),
                    background = colorScheme.primaryContainer,
                    content = colorScheme.onPrimaryContainer,
                )
                DirectionChip(
                    text = stringResource(R.string.wa_sent_size, groups.sumOf { it.sentBytes }.formatStorageSize()),
                    background = extendedColors.softAccentGreen,
                    content = extendedColors.onSoftAccentGreen,
                )
            }
        }
    }
}

@Composable
internal fun storagePercentLabel(usedBytes: Long, totalBytes: Long): String {
    val percent = if (totalBytes > 0L) usedBytes * PERCENT_MAX / totalBytes else 0f
    return if (usedBytes > 0L && percent < 1f) {
        stringResource(R.string.less_than_one_percent)
    } else {
        stringResource(R.string.percent_label, percent.toInt())
    }
}

@Composable
private fun SegmentedBar(
    groups: List<WaMediaGroup>,
    isLoading: Boolean,
) {
    val total = groups.sumOf { it.totalBytes }.toFloat()
    val reveal by animateFloatAsState(
        targetValue = if (isLoading || total <= 0f) 0f else 1f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "waSegmentReveal",
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(BarHeight)
            .clip(CircleShape)
            .background(AppTheme.extendedColors.pedestalShade),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        if (reveal > 0f) {
            groups.filter { it.totalBytes > 0L }.forEach { group ->
                val fraction = (group.totalBytes / total).coerceAtLeast(MIN_SEGMENT_FRACTION) * reveal
                Box(
                    modifier = Modifier
                        .weight(fraction)
                        .height(BarHeight)
                        .clip(CircleShape)
                        .background(group.type.style.accent),
                )
            }
            if (reveal < 1f) Spacer(modifier = Modifier.weight(1f - reveal))
        }
    }
}

@Composable
private fun LegendItem(
    group: WaMediaGroup,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .background(group.type.style.accent, CircleShape),
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = stringResource(group.type.style.titleRes),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            maxLines = 1,
        )
        if (group.isLoading) {
            HeroShimmer(width = 36, height = 10)
        } else {
            Text(
                text = group.totalBytes.formatStorageSize(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun DirectionChip(
    text: String,
    background: Color,
    content: Color,
) {
    Text(
        text = text,
        modifier = Modifier
            .clip(ChipShape)
            .background(background)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = content,
        ),
        maxLines = 1,
    )
}

@Composable
private fun HeroShimmer(width: Int, height: Int) {
    val shimmer = rememberAppShimmer()
    ShimmerBlock(
        modifier = Modifier
            .size(width = width.dp, height = height.dp)
            .shimmer(shimmer),
        corner = (height / 2).dp,
    )
}
