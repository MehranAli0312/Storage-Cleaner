package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressQualityLevel
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Green
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.GreenLight
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

private val PreviewShape = RoundedCornerShape(26.dp)
private val PreviewInnerShape = RoundedCornerShape(22.dp)
private val CardShape = RoundedCornerShape(24.dp)
private val OptionShape = RoundedCornerShape(22.dp)
private val PillShape = RoundedCornerShape(13.dp)
private const val FULL_SWEEP = 360f
private const val START_ANGLE = -90f
private const val INFO_SCRIM_ALPHA = 0.6f
private const val PILL_SCRIM_ALPHA = 0.45f
private const val SECONDARY_TEXT_ALPHA = 0.85f

@Composable
internal fun CompressPreviewCard(
    name: String,
    meta: String,
    overlayInfo: Boolean,
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(PreviewShape)
            .padding(6.dp),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(248.dp)
                .clip(PreviewInnerShape)
                .background(MaterialTheme.colorScheme.surfaceVariant),
        ) {
            content()
            if (overlayInfo) {
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(88.dp)
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color.Black.copy(alpha = INFO_SCRIM_ALPHA)),
                            ),
                        ),
                )
                FileInfo(
                    name = name,
                    meta = meta,
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp),
                )
            }
            Text(
                text = stringResource(R.string.original),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(PillShape)
                    .background(Color.Black.copy(alpha = PILL_SCRIM_ALPHA))
                    .padding(horizontal = 12.dp, vertical = 5.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                ),
            )
        }
        if (!overlayInfo) {
            FileInfo(
                name = name,
                meta = meta,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            )
        }
    }
}

@Composable
private fun FileInfo(
    name: String,
    meta: String,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier) {
        Text(
            text = name,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = color,
            ),
            maxLines = 1,
            overflow = TextOverflow.MiddleEllipsis,
        )
        Text(
            text = meta,
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = color.copy(alpha = SECONDARY_TEXT_ALPHA),
            ),
            maxLines = 1,
        )
    }
}

@Composable
internal fun CompressResultCard(
    originalBytes: Long,
    compressedBytes: Long,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val savedBytes = (originalBytes - compressedBytes).coerceAtLeast(0L)
    val targetFraction = if (originalBytes > 0L) compressedBytes.toFloat() / originalBytes else 0f
    val fraction by animateFloatAsState(targetValue = targetFraction, label = "compressResultFraction")
    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(CardShape)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            SizeColumn(
                label = stringResource(R.string.original),
                value = originalBytes.formatStorageSize(),
                valueColor = colorScheme.onBackground,
                alignment = Alignment.Start,
                modifier = Modifier.weight(1f),
            )
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primaryContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_forward),
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(16.dp),
                )
            }
            SizeColumn(
                label = stringResource(R.string.compress_after),
                value = compressedBytes.formatStorageSize(),
                valueColor = Green,
                alignment = Alignment.End,
                modifier = Modifier.weight(1f),
            )
        }
        Box(
            modifier = Modifier
                .padding(top = 14.dp)
                .fillMaxWidth()
                .height(8.dp)
                .clip(CircleShape)
                .background(AppTheme.extendedColors.pedestalShade),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction.coerceIn(0f, 1f))
                    .fillMaxHeight()
                    .clip(CircleShape)
                    .background(Brush.horizontalGradient(listOf(GreenLight, Green))),
            )
        }
        Row(
            modifier = Modifier.padding(top = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.compress_you_save, savedBytes.formatStorageSize()),
                modifier = Modifier.weight(1f),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppTheme.extendedColors.onSoftAccentGreen,
                ),
                maxLines = 1,
            )
            Text(
                text = stringResource(R.string.compress_estimated),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun SizeColumn(
    label: String,
    value: String,
    valueColor: Color,
    alignment: Alignment.Horizontal,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier, horizontalAlignment = alignment) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            maxLines = 1,
        )
        Text(
            text = value,
            modifier = Modifier.padding(top = 2.dp),
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                color = valueColor,
            ),
            maxLines = 1,
        )
    }
}

@Composable
internal fun CompressQualitySelector(
    selected: CompressQualityLevel,
    onSelect: (CompressQualityLevel) -> Unit,
    enabled: Boolean,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(11.dp),
    ) {
        CompressQualityLevel.entries.forEach { level ->
            QualityOption(
                level = level,
                isSelected = level == selected,
                enabled = enabled,
                onClick = { onSelect(level) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun QualityOption(
    level: CompressQualityLevel,
    isSelected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val background by animateColorAsState(
        targetValue = if (isSelected) AppTheme.extendedColors.softAccent else colorScheme.secondaryContainer,
        label = "qualityBackground",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary else Color.Transparent,
        label = "qualityBorder",
    )
    val sweep by animateFloatAsState(
        targetValue = level.savingsFraction * FULL_SWEEP,
        label = "qualitySweep",
    )
    val trackColor = AppTheme.extendedColors.pedestalShade
    Box(
        modifier = modifier
            .tileCardSurface(OptionShape)
            .background(background)
            .border(2.dp, borderColor, OptionShape)
            .bounceClick(enabled = enabled, onClick = onClick)
            .padding(12.dp),
    ) {
        Column {
            Canvas(modifier = Modifier.size(40.dp)) {
                val stroke = 6.dp.toPx()
                val inset = stroke / 2
                val arcSize = Size(size.width - stroke, size.height - stroke)
                drawArc(
                    color = trackColor,
                    startAngle = 0f,
                    sweepAngle = FULL_SWEEP,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke),
                )
                drawArc(
                    color = level.palette.end,
                    startAngle = START_ANGLE,
                    sweepAngle = sweep,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = stringResource(level.titleRes),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onBackground,
                ),
                maxLines = 1,
            )
            Text(
                text = stringResource(level.descriptionRes),
                modifier = Modifier.padding(top = 2.dp).basicMarquee(),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
            )
            Text(
                text = stringResource(R.string.compress_percent_off, level.savingsPercent),
                modifier = Modifier.padding(top = 6.dp),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black,
                    color = level.palette.depth,
                ),
                maxLines = 1,
            )
        }
        if (isSelected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(colorScheme.primary),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check_mark),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(10.dp),
                )
            }
        }
    }
}
