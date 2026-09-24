package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.BrandGradient
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Green
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DAmberStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DCoralStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DRoseStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DSkyStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletStart
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import kotlin.math.roundToInt

private val CardShape = RoundedCornerShape(24.dp)
private val ThumbShape = RoundedCornerShape(18.dp)
private val PillShape = RoundedCornerShape(13.dp)
private val ActionIconShape = RoundedCornerShape(14.dp)
private const val PERCENT_SCALE = 100
private const val HALO_ALPHA = 0.10f
private const val WHITE_ICON_ALPHA = 0.2f
private const val SECONDARY_TEXT_ALPHA = 0.85f
private const val BADGE_SCRIM_ALPHA = 0.45f

private data class Confetti(val x: Float, val y: Float, val radius: Float, val color: Color)

private val ConfettiDots = listOf(
    Confetti(-0.34f, -0.18f, 5f, Icon3DCoralStart),
    Confetti(0.36f, -0.26f, 4f, Icon3DRoseStart),
    Confetti(-0.28f, 0.34f, 3f, Icon3DSkyStart),
    Confetti(0.30f, 0.34f, 5f, Icon3DVioletStart),
    Confetti(-0.16f, -0.40f, 3f, Green),
    Confetti(0.22f, 0.08f, 3f, Icon3DAmberStart),
)

@Composable
internal fun CompressSuccessContent(
    originalBytes: Long,
    compressedBytes: Long,
    isSaving: Boolean,
    deleteOriginalLabel: String,
    thumbnail: @Composable BoxScope.() -> Unit,
    onKeepBoth: () -> Unit,
    onDeleteOriginal: () -> Unit,
    onClose: () -> Unit,
) {
    val savedBytes = (originalBytes - compressedBytes).coerceAtLeast(0L)
    val savedLabel = savedBytes.formatStorageSize()
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_close),
            contentDescription = stringResource(R.string.close),
            tint = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier
                .padding(start = 4.dp, top = 14.dp)
                .bounceClick(onClick = onClose),
        )

        SuccessHero(savedLabel = savedLabel)

        Spacer(modifier = Modifier.height(20.dp))
        CompareCard(
            originalBytes = originalBytes,
            compressedBytes = compressedBytes,
            thumbnail = thumbnail,
        )

        Spacer(modifier = Modifier.height(24.dp))
        Text(
            text = stringResource(R.string.compress_original_question),
            modifier = Modifier.padding(horizontal = 4.dp),
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            ),
        )
        Text(
            text = stringResource(R.string.compress_original_hint),
            modifier = Modifier.padding(start = 4.dp, end = 4.dp, top = 4.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
        Spacer(modifier = Modifier.height(14.dp))

        if (isSaving) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center,
            ) {
                CircularProgressIndicator(color = AppMainColor)
            }
        } else {
            DeleteOriginalAction(
                title = deleteOriginalLabel,
                subtitle = stringResource(R.string.compress_delete_recommended, savedLabel),
                onClick = onDeleteOriginal,
            )
            Spacer(modifier = Modifier.height(12.dp))
            KeepBothAction(onClick = onKeepBoth)
        }
    }
}

@Composable
private fun SuccessHero(savedLabel: String) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp),
            contentAlignment = Alignment.Center,
        ) {
            Canvas(modifier = Modifier.size(width = 220.dp, height = 150.dp)) {
                drawCircle(
                    color = Green.copy(alpha = HALO_ALPHA),
                    radius = 54.dp.toPx(),
                    center = center,
                )
                ConfettiDots.forEach { dot ->
                    drawCircle(
                        color = dot.color,
                        radius = dot.radius.dp.toPx(),
                        center = Offset(center.x + dot.x * size.width, center.y + dot.y * size.height),
                    )
                }
            }
            Icon3D(
                iconRes = R.drawable.ic_compress_glyph_check,
                palette = Icon3DPalette.Mint,
                size = 72.dp,
            )
        }
        Text(
            text = stringResource(R.string.compress_you_saved, savedLabel),
            style = MaterialTheme.typography.headlineSmall.copy(
                fontSize = 26.sp,
                fontWeight = FontWeight.Black,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            textAlign = TextAlign.Center,
        )
        Text(
            text = stringResource(R.string.compression_complete),
            modifier = Modifier.padding(top = 4.dp),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun CompareCard(
    originalBytes: Long,
    compressedBytes: Long,
    thumbnail: @Composable BoxScope.() -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = AppTheme.extendedColors
    val percent = if (originalBytes > 0L) {
        ((originalBytes - compressedBytes).coerceAtLeast(0L) * PERCENT_SCALE / originalBytes.toFloat()).roundToInt()
    } else {
        0
    }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .tileCardSurface(CardShape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(96.dp)
                .clip(ThumbShape)
                .background(colorScheme.surfaceVariant),
        ) {
            thumbnail()
            Text(
                text = stringResource(R.string.compress_new_badge),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
                    .clip(PillShape)
                    .background(Color.Black.copy(alpha = BADGE_SCRIM_ALPHA))
                    .padding(horizontal = 10.dp, vertical = 3.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                ),
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            CompareLabel(text = stringResource(R.string.original))
            Text(
                text = originalBytes.formatStorageSize(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onSurfaceVariant,
                    textDecoration = TextDecoration.LineThrough,
                ),
            )
            Spacer(modifier = Modifier.height(8.dp))
            CompareLabel(text = stringResource(R.string.compressed))
            Text(
                text = compressedBytes.formatStorageSize(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    color = Green,
                ),
            )
        }
        Text(
            text = stringResource(R.string.compress_percent_off, percent),
            modifier = Modifier
                .align(Alignment.Top)
                .clip(PillShape)
                .background(extendedColors.softAccentGreen)
                .padding(horizontal = 12.dp, vertical = 5.dp),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Black,
                color = extendedColors.onSoftAccentGreen,
            ),
        )
    }
}

@Composable
private fun CompareLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}

@Composable
private fun DeleteOriginalAction(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
) {
    ActionRow(
        title = title,
        subtitle = subtitle,
        iconRes = R.drawable.ic_delete,
        iconTint = Color.White,
        iconBackground = Color.White.copy(alpha = WHITE_ICON_ALPHA),
        titleColor = Color.White,
        subtitleColor = Color.White.copy(alpha = SECONDARY_TEXT_ALPHA),
        chevronColor = Color.White,
        onClick = onClick,
        modifier = Modifier
            .shadow(
                elevation = 12.dp,
                shape = CardShape,
                spotColor = MaterialTheme.colorScheme.primary,
            )
            .clip(CardShape)
            .background(BrandGradient.brush),
    )
}

@Composable
private fun KeepBothAction(onClick: () -> Unit) {
    val colorScheme = MaterialTheme.colorScheme
    ActionRow(
        title = stringResource(R.string.keep_both),
        subtitle = stringResource(R.string.compress_keep_both_hint),
        iconRes = R.drawable.ic_compress_keep_both,
        iconTint = colorScheme.primary,
        iconBackground = colorScheme.primaryContainer,
        titleColor = colorScheme.onBackground,
        subtitleColor = colorScheme.onSurfaceVariant,
        chevronColor = colorScheme.onSurfaceVariant,
        onClick = onClick,
        modifier = Modifier.tileCardSurface(CardShape),
    )
}

@Composable
private fun ActionRow(
    title: String,
    subtitle: String,
    @DrawableRes iconRes: Int,
    iconTint: Color,
    iconBackground: Color,
    titleColor: Color,
    subtitleColor: Color,
    chevronColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .then(modifier)
            .bounceClick(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(ActionIconShape)
                .background(iconBackground),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(20.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = titleColor,
                ),
                maxLines = 1,
                modifier = Modifier.basicMarquee(),
            )
            Text(
                text = subtitle,
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = subtitleColor,
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Icon(
            painter = painterResource(R.drawable.ic_arrow_forward),
            contentDescription = null,
            tint = chevronColor,
            modifier = Modifier.size(18.dp),
        )
    }
}

