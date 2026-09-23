package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ListCardPosition
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectionMark
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.cardShape
import com.phone.cleaner.junk.remover.storage.boost.ui.common.hasBottomEdge
import com.phone.cleaner.junk.remover.storage.boost.ui.common.hasTopEdge
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.selectionState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.valentinilk.shimmer.shimmer
import java.text.NumberFormat

private val AllowShape = RoundedCornerShape(13.dp)
private const val ALLOW_ALPHA = 0.12f
private const val MUTED_ALPHA = 0.6f

@Composable
internal fun JunkCategoryRow(
    category: JunkCategory,
    position: ListCardPosition,
    isLocked: Boolean,
    isScanning: Boolean,
    onExpandClick: () -> Unit,
    onSelectAllClick: () -> Unit,
    onLockedClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasItems = category.items.isNotEmpty()
    val canExpand = !isLocked && hasItems && category.type.isExpandable
    val arrowRotation by animateFloatAsState(
        targetValue = if (category.isExpanded) 180f else 0f,
        label = "junkCategoryArrow",
    )
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(position.cardShape())
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .bounceClick(enabled = canExpand || isLocked, pressedScale = 0.99f) {
                if (isLocked) onLockedClick() else onExpandClick()
            }
            .padding(
                start = 14.dp,
                end = 14.dp,
                top = if (position.hasTopEdge) 16.dp else 10.dp,
                bottom = if (position.hasBottomEdge && !category.isExpanded) 16.dp else 10.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(
            iconRes = category.type.style.glyphRes,
            palette = category.type.style.palette,
            size = 38.dp,
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(category.type.titleRes),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (hasItems || isLocked) {
                        MaterialTheme.colorScheme.onBackground
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            CategorySubtitle(category = category, isLocked = isLocked, isScanning = isScanning)
        }
        Spacer(modifier = Modifier.width(8.dp))
        when {
            isLocked -> AllowPill(onClick = onLockedClick)
            category.isLoading || (isScanning && !hasItems) -> Unit
            hasItems -> CategoryTrailing(
                category = category,
                canExpand = canExpand,
                arrowRotation = arrowRotation,
                onSelectAllClick = onSelectAllClick,
            )
        }
    }
}

@Composable
private fun CategorySubtitle(category: JunkCategory, isLocked: Boolean, isScanning: Boolean) {
    val style = MaterialTheme.typography.labelSmall.copy(
        fontSize = 11.5.sp,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
    if (category.isLoading || (isScanning && category.items.isEmpty() && !isLocked)) {
        ShimmerBlock(
            modifier = Modifier
                .padding(top = 5.dp)
                .size(width = 90.dp, height = 10.dp)
                .shimmer(rememberAppShimmer()),
            corner = 5.dp,
        )
        return
    }
    val text = when {
        isLocked -> category.type.subtitleRes?.let { stringResource(it) } ?: stringResource(R.string.junk_locked_storage)
        category.items.isEmpty() -> stringResource(R.string.junk_nothing_found)
        else -> pluralStringResource(
            R.plurals.junk_item_count,
            category.items.size,
            NumberFormat.getIntegerInstance().format(category.items.size),
        )
    }
    Text(
        text = text,
        modifier = Modifier.padding(top = 2.dp),
        style = style,
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
    )
}

@Composable
private fun CategoryTrailing(
    category: JunkCategory,
    canExpand: Boolean,
    arrowRotation: Float,
    onSelectAllClick: () -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (category.type.showsSize && category.totalSizeBytes > 0L) {
            Text(
                text = category.totalSizeBytes.formatStorageSize(),
                modifier = Modifier.padding(end = 10.dp),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
            )
        }
        if (canExpand) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_down),
                contentDescription = stringResource(category.type.titleRes),
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = MUTED_ALPHA),
                modifier = Modifier
                    .padding(end = 8.dp)
                    .size(20.dp)
                    .graphicsLayer { rotationZ = arrowRotation },
            )
        }
        SelectionMark(
            state = category.selectionState,
            modifier = Modifier.bounceClick(onClick = onSelectAllClick),
        )
    }
}

@Composable
private fun AllowPill(onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(AllowShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = ALLOW_ALPHA))
            .bounceClick(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 5.dp),
    ) {
        Text(
            text = stringResource(R.string.junk_allow),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.primary,
            ),
        )
    }
}
