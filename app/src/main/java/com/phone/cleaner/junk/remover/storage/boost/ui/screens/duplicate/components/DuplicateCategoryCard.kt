package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.TileArrowBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCategoryItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCategoryStatus
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.valentinilk.shimmer.shimmer
import java.text.NumberFormat

private val CategoryCardShape = RoundedCornerShape(22.dp)
private val ShareTrackShape = RoundedCornerShape(3.dp)

@Composable
internal fun DuplicateCategoryCard(
    item: DuplicateCategoryItem,
    totalReclaimableBytes: Long,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val accent = item.category.palette.end
    Column(
        modifier = modifier
            .fillMaxWidth()
            .pressTilt()
            .tileCardSurface(CategoryCardShape)
            .bounceClick(onClick = onClick)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            Icon3D(iconRes = item.category.glyphRes, palette = item.category.palette, size = 44.dp)
            Spacer(modifier = Modifier.weight(1f))
            TileArrowBadge(tint = accent)
        }
        Text(
            text = stringResource(item.category.titleRes),
            modifier = Modifier.padding(top = 10.dp),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 13.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
        AnimatedContent(
            targetState = item.status,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            contentKey = { it::class },
            label = "categoryStatus",
        ) { status ->
            CategoryStatusBlock(status = status, accent = accent)
        }
        Spacer(modifier = Modifier.height(12.dp))
        ShareBar(
            fraction = if (totalReclaimableBytes > 0L) item.reclaimableBytes.toFloat() / totalReclaimableBytes else 0f,
            accent = accent,
        )
    }
}

@Composable
private fun CategoryStatusBlock(status: DuplicateCategoryStatus, accent: Color) {
    val numberFormat = NumberFormat.getIntegerInstance()
    val colors = AppTheme.extendedColors
    Column(modifier = Modifier.padding(top = 6.dp)) {
        when (status) {
            is DuplicateCategoryStatus.Found -> {
                StatusHeadline(text = status.reclaimableBytes.formatStorageSize(), color = accent, large = true)
                StatusCaption(
                    text = stringResource(
                        R.string.media_group_summary,
                        pluralStringResource(R.plurals.media_group_count, status.groupCount, numberFormat.format(status.groupCount)),
                        pluralStringResource(R.plurals.dup_extra_copy_count, status.extraCopies, numberFormat.format(status.extraCopies)),
                    ),
                )
            }

            DuplicateCategoryStatus.Clean -> {
                StatusHeadline(text = stringResource(R.string.dup_hub_all_clean), color = colors.accentGreen)
                StatusCaption(text = stringResource(R.string.dup_hub_no_duplicates))
            }

            DuplicateCategoryStatus.Scanning -> {
                val shimmer = rememberAppShimmer()
                ShimmerBlock(
                    modifier = Modifier
                        .padding(vertical = 5.dp)
                        .size(width = 90.dp, height = 20.dp)
                        .shimmer(shimmer),
                    corner = 8.dp,
                )
                StatusCaption(text = stringResource(R.string.dup_hub_scanning_short))
            }

            DuplicateCategoryStatus.Locked -> {
                StatusHeadline(text = stringResource(R.string.dup_hub_permission), color = colors.accentOrange)
                StatusCaption(text = stringResource(R.string.dup_hub_permission_hint))
            }

            DuplicateCategoryStatus.Failed -> {
                StatusHeadline(text = stringResource(R.string.dup_hub_retry), color = MaterialTheme.colorScheme.error)
                StatusCaption(text = stringResource(R.string.dup_hub_retry_hint))
            }
        }
    }
}

@Composable
private fun StatusHeadline(text: String, color: Color, large: Boolean = false) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge.copy(
            fontSize = if (large) 22.sp else 15.sp,
            fontWeight = if (large) FontWeight.Black else FontWeight.ExtraBold,
            color = color,
        ),
        modifier = Modifier.padding(vertical = if (large) 0.dp else 4.dp),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun StatusCaption(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            fontSize = 11.5.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun ShareBar(fraction: Float, accent: Color) {
    val animated by animateFloatAsState(fraction.coerceIn(0f, 1f), label = "categoryShare")
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(6.dp)
            .clip(ShareTrackShape)
            .background(AppTheme.extendedColors.mutedBackground),
    ) {
        Box(
            modifier = Modifier
                .fillMaxHeight()
                .fillMaxWidth(animated)
                .clip(ShareTrackShape)
                .background(accent),
        )
    }
}
