package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCategoryItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCategoryStatus
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletEnd
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat

private val HubHeroHeight = 190.dp
private val HubGradient = listOf(AppMainColor, Icon3DVioletEnd)
private val SegmentShape = RoundedCornerShape(5.dp)
private const val GHOST_ALPHA = 0.35f
private const val LEGEND_TEXT_ALPHA = 0.9f

@Composable
internal fun DuplicateHubHero(
    items: List<DuplicateCategoryItem>,
    modifier: Modifier = Modifier,
) {
    val numberFormat = NumberFormat.getIntegerInstance()
    val totalBytes = items.sumOf { it.reclaimableBytes }
    val checkedCount = items.count { !it.isScanning }
    val isScanning = checkedCount < items.size
    val foundCategories = items.count { it.status is DuplicateCategoryStatus.Found }
    val extraCopies = items.sumOf { it.extraCopies }
    val progress by animateFloatAsState(
        targetValue = if (items.isEmpty()) 0f else checkedCount.toFloat() / items.size,
        label = "hubProgress",
    )

    DuplicateHeroSurface(gradient = HubGradient, height = HubHeroHeight, modifier = modifier) {
        Column(modifier = Modifier.weight(1f)) {
            HeroCaption(
                text = stringResource(if (isScanning) R.string.dup_hub_scanning else R.string.dup_hub_caption),
            )
            HeroAmount(text = totalBytes.formatStorageSize())
            Text(
                text = if (isScanning) {
                    stringResource(
                        R.string.dup_hub_found_so_far,
                        numberFormat.format(checkedCount),
                        numberFormat.format(items.size),
                    )
                } else {
                    stringResource(
                        R.string.media_group_summary,
                        pluralStringResource(R.plurals.dup_extra_copy_count, extraCopies, numberFormat.format(extraCopies)),
                        pluralStringResource(R.plurals.dup_category_count, foundCategories, numberFormat.format(foundCategories)),
                    )
                },
                style = heroSecondaryStyle(),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (isScanning) {
                HeroProgressTrack(
                    progress = progress,
                    modifier = Modifier
                        .padding(top = 14.dp)
                        .fillMaxWidth()
                        .height(10.dp),
                )
            } else {
                CategoryShareBar(
                    items = items,
                    totalBytes = totalBytes,
                    modifier = Modifier.padding(top = 14.dp),
                )
                CategoryLegend(items = items, modifier = Modifier.padding(top = 10.dp))
            }
        }
        Box(
            modifier = Modifier
                .width(92.dp)
                .fillMaxHeight(),
            contentAlignment = Alignment.Center,
        ) {
            if (isScanning) {
                CircularProgressIndicator(
                    color = Color.White,
                    trackColor = Color.White.copy(alpha = HERO_TRACK_ALPHA),
                    strokeWidth = 5.dp,
                    modifier = Modifier.size(52.dp),
                )
            } else {
                HubIconStack()
            }
        }
    }
}

@Composable
private fun CategoryShareBar(
    items: List<DuplicateCategoryItem>,
    totalBytes: Long,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(SegmentShape)
            .background(Color.White.copy(alpha = HERO_TRACK_ALPHA)),
    ) {
        if (totalBytes > 0L) {
            items.filter { it.reclaimableBytes > 0L }.forEach { item ->
                Box(
                    modifier = Modifier
                        .weight(item.reclaimableBytes.toFloat() / totalBytes)
                        .fillMaxHeight()
                        .background(item.category.palette.start),
                )
            }
        }
    }
}

@Composable
private fun CategoryLegend(
    items: List<DuplicateCategoryItem>,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items.filter { it.reclaimableBytes > 0L }.forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(item.category.palette.start),
                )
                Text(
                    text = stringResource(item.category.legendRes),
                    modifier = Modifier.padding(start = 4.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = LEGEND_TEXT_ALPHA),
                    ),
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun HubIconStack() {
    Box(
        modifier = Modifier
            .size(84.dp)
            .floatingSway(),
        contentAlignment = Alignment.Center,
    ) {
        GhostCard(modifier = Modifier.offset(x = (-12).dp, y = (-8).dp), rotation = -12f)
        GhostCard(modifier = Modifier.offset(x = 14.dp, y = (-12).dp), rotation = 10f)
        Icon3D(
            iconRes = R.drawable.ic_tool_glyph_remove_duplicate,
            palette = Icon3DPalette.Indigo,
            size = 56.dp,
        )
    }
}

@Composable
private fun GhostCard(modifier: Modifier, rotation: Float) {
    Box(
        modifier = modifier
            .size(width = 46.dp, height = 56.dp)
            .graphicsLayer { rotationZ = rotation }
            .clip(RoundedCornerShape(10.dp))
            .background(Color.White.copy(alpha = GHOST_ALPHA)),
    )
}
