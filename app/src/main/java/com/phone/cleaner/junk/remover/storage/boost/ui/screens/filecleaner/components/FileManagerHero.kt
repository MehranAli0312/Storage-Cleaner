package com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.components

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
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.FileTypeGroup
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components.storagePercentLabel
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat

private val HeroShape = RoundedCornerShape(28.dp)
private val ChipShape = RoundedCornerShape(14.dp)
private val BarHeight = 10.dp
private const val MIN_SEGMENT_FRACTION = 0.03f
private const val LEGEND_COLUMNS = 2

@Composable
internal fun FileManagerHero(
    groups: List<FileTypeGroup>,
    oldFileCount: Int,
    totalDeviceBytes: Long,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = AppTheme.extendedColors
    val totalBytes = groups.sumOf { it.totalBytes }
    val fileCount = groups.sumOf { it.items.size }
    val numberFormat = NumberFormat.getIntegerInstance()

    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(HeroShape)
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon3D(
                iconRes = R.drawable.ic_tool_glyph_file_cleaner,
                palette = Icon3DPalette.Sky,
                size = 56.dp,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.fm_documents_label),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurfaceVariant,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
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

        Spacer(modifier = Modifier.height(16.dp))

        TypeSegmentedBar(groups = groups, totalBytes = totalBytes)

        Spacer(modifier = Modifier.height(14.dp))

        groups.chunked(LEGEND_COLUMNS).forEach { row ->
            Row(
                modifier = Modifier.padding(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                row.forEach { group ->
                    LegendItem(group = group, modifier = Modifier.weight(1f))
                }
            }
        }

        Spacer(modifier = Modifier.height(6.dp))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            HeroChip(
                text = pluralStringResource(R.plurals.wa_file_count, fileCount, numberFormat.format(fileCount)),
                background = colorScheme.primaryContainer,
                content = colorScheme.onPrimaryContainer,
            )
            if (oldFileCount > 0) {
                HeroChip(
                    text = pluralStringResource(
                        R.plurals.fm_old_files_chip,
                        oldFileCount,
                        numberFormat.format(oldFileCount),
                    ),
                    background = extendedColors.softAccentOrange,
                    content = extendedColors.onSoftAccentOrange,
                )
            }
        }
    }
}

@Composable
private fun TypeSegmentedBar(
    groups: List<FileTypeGroup>,
    totalBytes: Long,
) {
    val total = totalBytes.toFloat()
    val reveal by animateFloatAsState(
        targetValue = if (total <= 0f) 0f else 1f,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "fmSegmentReveal",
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
    group: FileTypeGroup,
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
