package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressDashboardCardState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.CompressDashboardKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.estimatedCompressionSavings
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.io.File
import java.text.NumberFormat

private val CardShape = RoundedCornerShape(26.dp)
private val ThumbShape = RoundedCornerShape(14.dp)
private val PillShape = RoundedCornerShape(13.dp)
private val ThumbWidth = 58.dp
private val ThumbHeight = 76.dp
private const val BACK_THUMB_ROTATION = -8f
private const val BACK_THUMB_ALPHA = 0.55f
private const val PLAY_SCRIM_ALPHA = 0.35f

@Composable
internal fun CompressFeatureCard(
    kind: CompressDashboardKind,
    state: CompressDashboardCardState,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = kind.style
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = AppTheme.extendedColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(CardShape)
            .bounceClick(onClick = onClick)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(iconRes = style.glyphRes, palette = style.palette, size = 48.dp, modifier = Modifier.align(Alignment.Top))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(style.titleRes),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = featureSubtitle(state),
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (state is CompressDashboardCardState.Ready) {
                Text(
                    text = stringResource(
                        R.string.compress_save_up_to,
                        state.totalSizeBytes.estimatedCompressionSavings().formatStorageSize(),
                    ),
                    modifier = Modifier
                        .padding(top = 10.dp)
                        .clip(PillShape)
                        .background(extendedColors.softAccentGreen)
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = extendedColors.onSoftAccentGreen,
                    ),
                    maxLines = 1,
                )
            }
            Row(
                modifier = Modifier.padding(top = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(style.pickRes),
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = colorScheme.primary,
                    ),
                    maxLines = 1,
                )
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    painter = painterResource(R.drawable.ic_arrow_forward),
                    contentDescription = null,
                    tint = colorScheme.primary,
                    modifier = Modifier.size(14.dp),
                )
            }
        }
        Spacer(modifier = Modifier.width(8.dp))
        ThumbnailStack(
            kind = kind,
            path = (state as? CompressDashboardCardState.Ready)?.thumbnailPath,
        )
    }
}

@Composable
private fun featureSubtitle(state: CompressDashboardCardState): String {
    val style = state.kind.style
    return when (state) {
        is CompressDashboardCardState.Ready -> stringResource(
            R.string.wa_group_meta,
            pluralStringResource(style.countRes, state.itemCount, NumberFormat.getIntegerInstance().format(state.itemCount)),
            state.totalSizeBytes.formatStorageSize(),
        )

        is CompressDashboardCardState.Loading -> stringResource(R.string.scanning)
        is CompressDashboardCardState.Retry -> stringResource(R.string.speed_test_try_again)
        is CompressDashboardCardState.Empty -> stringResource(style.emptyRes)
        is CompressDashboardCardState.Locked -> stringResource(R.string.storage_permission_required)
    }
}

@Composable
private fun ThumbnailStack(
    kind: CompressDashboardKind,
    path: String?,
) {
    val palette = kind.style.palette
    val isRtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val rotation = if (isRtl) -BACK_THUMB_ROTATION else BACK_THUMB_ROTATION
    Box(modifier = Modifier.size(width = 88.dp, height = 92.dp)) {
        Box(
            modifier = Modifier
                .padding(top = 4.dp)
                .size(width = ThumbWidth, height = ThumbHeight)
                .rotate(rotation)
                .clip(ThumbShape)
                .background(
                    Brush.linearGradient(
                        listOf(
                            palette.start.copy(alpha = BACK_THUMB_ALPHA),
                            palette.end.copy(alpha = BACK_THUMB_ALPHA),
                        ),
                    ),
                ),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset(y = (-4).dp)
                .size(width = ThumbWidth + 3.dp, height = ThumbHeight + 3.dp)
                .clip(RoundedCornerShape(15.dp))
                .background(Color.White)
                .padding(1.5.dp)
                .clip(ThumbShape)
                .background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) {
            if (path != null) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(File(path))
                        .crossfade(true)
                        .build(),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                Image(
                    painter = painterResource(kind.style.placeholderRes),
                    contentDescription = null,
                    modifier = Modifier.size(32.dp),
                )
            }
            if (kind == CompressDashboardKind.Videos) {
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = PLAY_SCRIM_ALPHA))
                        .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_play_triangle),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp),
                    )
                }
            }
        }
    }
}
