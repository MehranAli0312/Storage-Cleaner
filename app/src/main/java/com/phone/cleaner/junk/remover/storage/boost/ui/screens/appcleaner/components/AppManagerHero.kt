package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DGlyphFit
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models.AppManagerSummary
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models.AppUsageBucket
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.storagePercentLabel
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat

private val HeroShape = RoundedCornerShape(28.dp)
private val ChipShape = RoundedCornerShape(14.dp)
private val BarHeight = 10.dp
private const val MIN_SEGMENT_FRACTION = 0.03f

@Composable
internal fun AppManagerHero(
    summary: AppManagerSummary,
    totalDeviceBytes: Long,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = AppTheme.extendedColors
    val numberFormat = NumberFormat.getIntegerInstance()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(HeroShape)
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon3D(
                iconRes = R.drawable.ic_tool_glyph_app_manager,
                palette = Icon3DPalette.Indigo,
                size = 56.dp,
                glyphFit = Icon3DGlyphFit.FullFace,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.am_installed_apps),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurfaceVariant,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = summary.totalBytes.formatStorageSize(),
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
                        storagePercentLabel(summary.totalBytes, totalDeviceBytes),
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

        Spacer(modifier = Modifier.height(16.dp))
        UsageSegmentedBar(summary = summary)
        Spacer(modifier = Modifier.height(14.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            AppUsageBucket.entries.forEach { bucket ->
                LegendItem(
                    bucket = bucket,
                    bytes = summary.bytesOf(bucket),
                    modifier = Modifier.weight(1f),
                )
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HeroChip(
                text = pluralStringResource(
                    R.plurals.am_app_count,
                    summary.appCount,
                    numberFormat.format(summary.appCount),
                ),
                background = colorScheme.primaryContainer,
                content = colorScheme.onPrimaryContainer,
            )
            if (summary.unusedCount > 0) {
                HeroChip(
                    text = pluralStringResource(
                        R.plurals.am_unused_chip,
                        summary.unusedCount,
                        numberFormat.format(summary.unusedCount),
                    ),
                    background = extendedColors.softAccentOrange,
                    content = extendedColors.onSoftAccentOrange,
                )
            }
        }
    }
}

@Composable
private fun UsageSegmentedBar(summary: AppManagerSummary) {
    val total = summary.totalBytes.toFloat()
    val reveal by animateFloatAsState(
        targetValue = if (total <= 0f) 0f else 1f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "amSegmentReveal",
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
            AppUsageBucket.entries
                .filter { summary.bytesOf(it) > 0L }
                .forEach { bucket ->
                    val fraction = (summary.bytesOf(bucket) / total).coerceAtLeast(MIN_SEGMENT_FRACTION) * reveal
                    Box(
                        modifier = Modifier
                            .weight(fraction)
                            .height(BarHeight)
                            .clip(CircleShape)
                            .background(bucket.style.accent),
                    )
                }
            if (reveal < 1f) Spacer(modifier = Modifier.weight(1f - reveal))
        }
    }
}

@Composable
private fun LegendItem(
    bucket: AppUsageBucket,
    bytes: Long,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .background(bucket.style.accent, CircleShape),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = stringResource(bucket.style.labelRes),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Text(
            text = bytes.formatStorageSize(),
            modifier = Modifier.padding(top = 3.dp),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            maxLines = 1,
        )
    }
}

@Composable
private fun HeroChip(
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
