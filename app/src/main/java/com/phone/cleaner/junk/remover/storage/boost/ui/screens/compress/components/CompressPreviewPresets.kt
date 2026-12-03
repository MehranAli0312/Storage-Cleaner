package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.StartOffset
import androidx.compose.animation.core.StartOffsetType
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressQualityLevel
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.OnSoftAccentSecondaryDark
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import kotlin.math.PI
import kotlin.math.sin

private val PreviewShape = RoundedCornerShape(24.dp)
private val PresetTileShape = RoundedCornerShape(20.dp)
private val PresetOrder = listOf(
    CompressQualityLevel.HIGH,
    CompressQualityLevel.MEDIUM,
    CompressQualityLevel.LOW,
)
internal val PreviewSizeScrimColor = Color.Black.copy(alpha = 0.76f)
internal val PreviewSizeFadeHeight = 16.dp
private val PreviewSizeFade = Brush.verticalGradient(listOf(Color.Transparent, PreviewSizeScrimColor))
private val PreviewSizeCaptionColor = Color.White.copy(alpha = 0.82f)

@Composable
internal fun CompressPreviewPresets(
    previewHeight: Dp,
    originalBytes: Long,
    estimatedBytes: Long,
    selected: CompressQualityLevel,
    enabled: Boolean,
    showSizeOverlayFade: Boolean,
    onSelect: (CompressQualityLevel) -> Unit,
    preview: @Composable BoxScope.(sizeOverlayHeightPx: Int) -> Unit,
) {
    var sizeOverlayHeightPx by remember { mutableIntStateOf(0) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(previewHeight)
            .clip(PreviewShape)
            .background(MaterialTheme.colorScheme.surfaceVariant),
    ) {
        preview(sizeOverlayHeightPx)
        PreviewSizeOverlay(
            originalBytes = originalBytes,
            estimatedBytes = estimatedBytes,
            showFade = showSizeOverlayFade,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .onSizeChanged { sizeOverlayHeightPx = it.height },
        )
    }

    Spacer(Modifier.height(16.dp))

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min)
            .selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PresetOrder.forEach { level ->
            PreviewPresetTile(
                level = level,
                selected = level == selected,
                enabled = enabled,
                onClick = { onSelect(level) },
                modifier = Modifier.weight(1f).fillMaxHeight(),
            )
        }
    }
}

@Composable
private fun PreviewSizeOverlay(
    originalBytes: Long,
    estimatedBytes: Long,
    showFade: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(PreviewSizeFadeHeight)
                .then(if (showFade) Modifier.background(PreviewSizeFade) else Modifier),
        )
        PreviewSizeBand(originalBytes = originalBytes, estimatedBytes = estimatedBytes)
    }
}

@Composable
private fun PreviewSizeBand(originalBytes: Long, estimatedBytes: Long) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(PreviewSizeScrimColor)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        PreviewSizeAmount(
            amount = originalBytes.formatStorageSize(),
            label = stringResource(R.string.original),
            amountColor = Color.White,
            modifier = Modifier.weight(1f),
        )
        PreviewSizeChevrons()
        PreviewSizeAmount(
            amount = estimatedBytes.formatStorageSize(),
            label = stringResource(R.string.compress_estimated),
            amountColor = OnSoftAccentSecondaryDark,
            modifier = Modifier.weight(1f),
        )
    }
}

@Composable
private fun PreviewSizeChevrons() {
    val transition = rememberInfiniteTransition(label = "Preview size chevron wave")
    val wave = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1_100, delayMillis = 550, easing = LinearEasing),
            initialStartOffset = StartOffset(350, StartOffsetType.FastForward),
        ),
        label = "Chevron wave progress",
    )
    val chevron = painterResource(R.drawable.ic_photo_size_chevron)
    val forward = if (LocalLayoutDirection.current == LayoutDirection.Rtl) -1f else 1f

    Box(modifier = Modifier.size(width = 27.dp, height = 16.dp), contentAlignment = Alignment.Center) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            repeat(3) { index ->
                Icon(
                    painter = chevron,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier
                        .size(width = 7.dp, height = 16.dp)
                        .graphicsLayer {
                            val phase = ((wave.value - index * 0.25f) / 0.5f).coerceIn(0f, 1f)
                            val pulse = sin(phase * PI.toFloat()).coerceIn(0f, 1f)
                            alpha = 0.56f + 0.44f * pulse
                            translationX = 1.25.dp.toPx() * forward * pulse
                            translationY = -1.dp.toPx() * pulse
                            scaleX = 1f + 0.1f * pulse
                            scaleY = scaleX
                        },
                )
            }
        }
    }
}

@Composable
private fun PreviewSizeAmount(amount: String, label: String, amountColor: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        Text(
            text = amount,
            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
            color = amountColor,
            textAlign = TextAlign.Center,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = PreviewSizeCaptionColor,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun PreviewPresetTile(
    level: CompressQualityLevel,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val appColors = AppTheme.extendedColors
    val (iconRes, labelRes) = when (level) {
        CompressQualityLevel.LOW -> R.drawable.ic_photo_preset_quality to R.string.photo_compress_best
        CompressQualityLevel.MEDIUM -> R.drawable.ic_photo_preset_balance to R.string.photo_compress_balance
        CompressQualityLevel.HIGH -> R.drawable.ic_photo_preset_smallest to R.string.photo_compress_smallest
    }
    val fill by animateColorAsState(
        if (selected) appColors.softAccent else colors.secondaryContainer,
        label = "previewPresetFill",
    )
    val border by animateColorAsState(
        if (selected) colors.primary else appColors.cardBorder,
        label = "previewPresetBorder",
    )
    val contentColor = if (selected) appColors.onSoftAccent else colors.onSecondaryContainer

    Box(
        modifier = modifier
            .heightIn(min = 92.dp)
            .tileCardSurface(PresetTileShape)
            .background(fill)
            .border(1.dp, border, PresetTileShape)
            .selectable(
                selected = selected,
                enabled = enabled,
                role = Role.RadioButton,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(25.dp),
            )
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                color = contentColor,
                textAlign = TextAlign.Center,
            )
        }
        if (selected) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(7.dp)
                    .size(16.dp)
                    .background(colors.primary, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check_mark),
                    contentDescription = null,
                    tint = colors.onPrimary,
                    modifier = Modifier.size(10.dp),
                )
            }
        }
    }
}
