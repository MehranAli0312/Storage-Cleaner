package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Image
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.drawable.toBitmap
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanableItem
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryType
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ListCardPosition
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectionMark
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceCombinedClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.cardShape
import com.phone.cleaner.junk.remover.storage.boost.ui.common.hasBottomEdge
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

private val InnerShape = RoundedCornerShape(14.dp)
private val IconShape = RoundedCornerShape(10.dp)
private val IconSize = 36.dp
private const val ICON_PIXELS = 128
private const val GLYPH_BADGE_ALPHA = 0.14f
private const val SELECTED_ALPHA = 0.6f

@Composable
internal fun JunkItemRow(
    item: CleanableItem,
    type: JunkCategoryType,
    isSelected: Boolean,
    position: ListCardPosition,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background by animateColorAsState(
        targetValue = if (isSelected) {
            AppTheme.extendedColors.softAccent.copy(alpha = SELECTED_ALPHA)
        } else {
            MaterialTheme.colorScheme.background
        },
        label = "junkItemBackground",
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(position.cardShape())
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .padding(
                start = 12.dp,
                end = 12.dp,
                top = 3.dp,
                bottom = if (position.hasBottomEdge) 12.dp else 3.dp,
            ),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(InnerShape)
                .background(background)
                .bounceCombinedClick(onClick = onClick, onLongClick = onLongClick)
                .padding(horizontal = 10.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            JunkItemIcon(item = item, type = type)
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                val subtitle = junkItemSubtitle(item = item, showSize = type.showsSize)
                if (subtitle.isNotBlank()) {
                    Text(
                        text = subtitle,
                        modifier = Modifier.padding(top = 2.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Spacer(modifier = Modifier.width(8.dp))
            SelectionMark(isSelected = isSelected)
        }
    }
}

@Composable
internal fun JunkItemIcon(item: CleanableItem, type: JunkCategoryType, size: Dp = IconSize) {
    val appIcon = remember(item.icon) {
        item.icon?.toBitmap(width = ICON_PIXELS, height = ICON_PIXELS)?.asImageBitmap()
    }
    if (appIcon != null) {
        Image(
            bitmap = appIcon,
            contentDescription = item.title,
            modifier = Modifier
                .size(size)
                .clip(IconShape),
        )
        return
    }
    val accent = type.style.palette.end
    Box(
        modifier = Modifier
            .size(size)
            .clip(IconShape)
            .background(accent.copy(alpha = GLYPH_BADGE_ALPHA)),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(type.style.glyphRes),
            contentDescription = null,
            tint = accent,
            modifier = Modifier.size(size / 2),
        )
    }
}

@Composable
internal fun junkItemSubtitle(item: CleanableItem, showSize: Boolean): String {
    if (!showSize) return ""
    val size = item.sizeBytes.formatStorageSize()
    return when (item.isInstalledApk) {
        true -> stringResource(R.string.apk_file_status, stringResource(R.string.installed_apk), size)
        false -> stringResource(R.string.apk_file_status, stringResource(R.string.never_used), size)
        null -> size
    }
}
