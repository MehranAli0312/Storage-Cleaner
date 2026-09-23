package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.graphics.Brush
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
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressDashboardCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressDashboardKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Green
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.GreenLight
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedCompressionSavings
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat

private val HeroShape = RoundedCornerShape(28.dp)
private val ChipShape = RoundedCornerShape(14.dp)
private val BarHeight = 10.dp
private const val NOW_BAR_ALPHA = 0.35f
private const val CHIP_BACKGROUND_ALPHA = 0.14f

@Composable
internal fun CompressSavingsHero(
    cardStates: List<CompressDashboardCardState>,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val readyStates = cardStates.filterIsInstance<CompressDashboardCardState.Ready>()
    val isScanning = readyStates.isEmpty() && cardStates.any { it is CompressDashboardCardState.Loading }
    val totalBytes = readyStates.sumOf { it.totalSizeBytes }
    val savingsBytes = readyStates.sumOf { it.totalSizeBytes.estimatedCompressionSavings() }
    val fileCount = readyStates.sumOf { it.itemCount }
    val afterFraction = if (totalBytes > 0L) (totalBytes - savingsBytes).toFloat() / totalBytes else 0f
    val animatedAfter by animateFloatAsState(
        targetValue = afterFraction,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "compressAfterFraction",
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(HeroShape)
            .padding(18.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon3D(
                iconRes = R.drawable.ic_compress_glyph,
                palette = Icon3DPalette.Violet,
                size = 56.dp,
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.compress_hero_label),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = colorScheme.onSurfaceVariant,
                    ),
                    maxLines = 1,
                )
                Text(
                    text = if (isScanning) stringResource(R.string.scanning) else savingsBytes.formatStorageSize(),
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontSize = if (isScanning) 22.sp else 30.sp,
                        lineHeight = 36.sp,
                        fontWeight = FontWeight.Black,
                        color = colorScheme.onBackground,
                    ),
                    maxLines = 1,
                )
                if (!isScanning) {
                    Text(
                        text = pluralStringResource(
                            R.plurals.compress_hero_files,
                            fileCount,
                            NumberFormat.getIntegerInstance().format(fileCount),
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

        Spacer(modifier = Modifier.height(18.dp))
        SizeBarRow(
            label = stringResource(R.string.compress_now),
            value = totalBytes.formatStorageSize(),
            valueColor = colorScheme.onBackground,
            fraction = if (totalBytes > 0L) 1f else 0f,
            fill = Brush.horizontalGradient(
                listOf(
                    colorScheme.onSurfaceVariant.copy(alpha = NOW_BAR_ALPHA),
                    colorScheme.onSurfaceVariant.copy(alpha = NOW_BAR_ALPHA),
                ),
            ),
        )
        Spacer(modifier = Modifier.height(12.dp))
        SizeBarRow(
            label = stringResource(R.string.compress_after),
            value = (totalBytes - savingsBytes).formatStorageSize(),
            valueColor = Green,
            fraction = animatedAfter,
            fill = Brush.horizontalGradient(listOf(GreenLight, Green)),
        )

        if (readyStates.any { it.totalSizeBytes > 0L }) {
            Spacer(modifier = Modifier.height(16.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                readyStates.filter { it.totalSizeBytes > 0L }.forEach { state ->
                    val style = state.kind.style
                    SavingsChip(
                        text = stringResource(
                            style.savingsChipRes,
                            state.totalSizeBytes.estimatedCompressionSavings().formatStorageSize(),
                        ),
                        color = if (state.kind == CompressDashboardKind.Videos) style.palette.end else style.palette.depth,
                    )
                }
            }
        }
    }
}

@Composable
private fun SizeBarRow(
    label: String,
    value: String,
    valueColor: Color,
    fraction: Float,
    fill: Brush,
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = valueColor,
                ),
                maxLines = 1,
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(BarHeight)
                .clip(CircleShape)
                .background(AppTheme.extendedColors.pedestalShade),
        ) {
            if (fraction > 0f) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(fraction.coerceIn(0f, 1f))
                        .fillMaxHeight()
                        .clip(CircleShape)
                        .background(fill),
                )
            }
        }
    }
}

@Composable
private fun SavingsChip(
    text: String,
    color: Color,
) {
    Text(
        text = text,
        modifier = Modifier
            .clip(ChipShape)
            .background(color.copy(alpha = CHIP_BACKGROUND_ALPHA))
            .padding(horizontal = 12.dp, vertical = 6.dp),
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            color = color,
        ),
        maxLines = 1,
    )
}
