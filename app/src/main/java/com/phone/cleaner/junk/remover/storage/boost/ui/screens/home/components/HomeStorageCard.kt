package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.components

import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.progressSemantics
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.BlueLight
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OnPrimaryContainerDark
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OnSoftAccentMutedLight
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

private val StorageCardShape = RoundedCornerShape(24.dp)
private val StorageGradientStartDark = Color(0xFF17283E)
private val StorageGradientMiddleDark = Color(0xFF18212D)

@Composable
internal fun HomeStorageCard(storageSpecs: StorageSpecs?, modifier: Modifier = Modifier) {
    val storage = storageSpecs?.takeIf { it.totalBytes > 0L }
    val usage = storage?.let { (it.usedBytes.toDouble() / it.totalBytes).coerceIn(0.0, 1.0).toFloat() }
    val unavailable = stringResource(R.string.app_usage_unavailable)
    val colors = MaterialTheme.colorScheme
    val typography = MaterialTheme.typography
    val isDark = colors.background.luminance() < 0.5f
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val startX = if (isRtl) Float.POSITIVE_INFINITY else 0f
    val endX = if (isRtl) 0f else Float.POSITIVE_INFINITY
    val accent = if (isDark) BlueLight else colors.primary
    val tintedText = if (isDark) OnPrimaryContainerDark else colors.onPrimaryContainer
    val caption = if (isDark) colors.onSurfaceVariant else OnSoftAccentMutedLight
    val cardBrush = Brush.horizontalGradient(
        0f to if (isDark) StorageGradientStartDark else colors.primaryContainer,
        0.54f to if (isDark) StorageGradientMiddleDark else colors.background,
        1f to if (isDark) colors.surfaceVariant else colors.secondaryContainer,
        startX = startX,
        endX = endX,
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(cardBrush, StorageCardShape)
            .border(1.dp, accent.copy(alpha = 0.22f), StorageCardShape)
            .padding(17.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.home_storage_title),
                modifier = Modifier.weight(1f),
                style = typography.titleSmall.copy(fontWeight = FontWeight.Bold, lineHeight = 18.sp),
                color = tintedText,
            )
            Text(
                text = storage?.let {
                    stringResource(R.string.home_storage_total, it.totalBytes.formatStorageSize())
                } ?: unavailable,
                modifier = Modifier
                    .background(accent.copy(alpha = 0.13f), CircleShape)
                    .padding(horizontal = 9.dp, vertical = 4.dp),
                style = typography.labelSmall.copy(fontWeight = FontWeight.SemiBold, lineHeight = 14.sp),
                color = tintedText,
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.Bottom,
        ) {
            StorageMetric(
                value = storage?.availableBytes?.formatStorageSize() ?: unavailable,
                label = stringResource(R.string.home_storage_free),
                valueStyle = typography.headlineSmall.copy(
                    fontSize = 30.sp,
                    lineHeight = 34.sp,
                    letterSpacing = (-0.8).sp,
                    color = colors.onSurface,
                ),
                captionColor = caption,
                alignment = Alignment.Start,
                modifier = Modifier.weight(1.2f),
            )
            StorageMetric(
                value = storage?.usedBytes?.formatStorageSize() ?: unavailable,
                label = stringResource(R.string.home_storage_used),
                valueStyle = typography.titleSmall.copy(
                    fontSize = 17.sp,
                    lineHeight = 21.sp,
                    letterSpacing = (-0.3).sp,
                    color = tintedText,
                ),
                captionColor = caption,
                alignment = Alignment.End,
                modifier = Modifier.weight(1f),
            )
        }

        StorageUsageMeter(
            usage = usage,
            trackColor = accent.copy(alpha = 0.25f),
            fill = Brush.horizontalGradient(
                listOf(colors.primary, BlueLight),
                startX = startX,
                endX = endX,
            ),
        )
    }
}

@Composable
private fun StorageMetric(
    value: String,
    label: String,
    valueStyle: TextStyle,
    captionColor: Color,
    alignment: Alignment.Horizontal,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = alignment,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = value,
            modifier = Modifier.basicMarquee(),
            maxLines = 1,
            style = valueStyle,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Medium, lineHeight = 15.sp),
            color = captionColor,
        )
    }
}

@Composable
private fun StorageUsageMeter(usage: Float?, trackColor: Color, fill: Brush) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(9.dp)
            .then(if (usage != null) Modifier.progressSemantics(usage) else Modifier)
            .clip(CircleShape)
            .background(trackColor),
    ) {
        if (usage != null && usage > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(usage)
                    .fillMaxHeight()
                    .background(fill, CircleShape),
            )
        }
    }
}
