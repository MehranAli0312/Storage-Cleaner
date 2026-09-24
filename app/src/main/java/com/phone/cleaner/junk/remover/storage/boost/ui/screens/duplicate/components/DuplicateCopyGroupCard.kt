package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCopy
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCopyGroupItem
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat

private val CardShape = RoundedCornerShape(22.dp)
private val TrayShape = RoundedCornerShape(16.dp)
private val RowShape = RoundedCornerShape(14.dp)
private val BadgeShape = RoundedCornerShape(12.dp)
private const val SELECTED_ROW_ALPHA = 0.08f
private const val FOLDER_BADGE_ALPHA = 0.14f

@Composable
internal fun DuplicateCopyGroupCard(
    item: DuplicateCopyGroupItem,
    selectedPaths: Set<String>,
    onToggle: (String) -> Unit,
    onSetSelection: (Collection<String>, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val selectedOthers = remember(item, selectedPaths) { item.others.count { it.path in selectedPaths } }
    val selectedBytes = remember(item, selectedPaths) {
        item.copies.filter { it.path in selectedPaths }.sumOf { it.sizeInBytes }
    }
    val allOthersSelected = item.others.isNotEmpty() && selectedOthers == item.others.size

    Column(
        modifier = modifier
            .fillMaxWidth()
            .pressTilt()
            .tileCardSurface(CardShape)
            .padding(16.dp),
    ) {
        CopyGroupHeader(item = item)
        Spacer(modifier = Modifier.height(12.dp))
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(TrayShape)
                .background(AppTheme.extendedColors.mutedBackground),
        ) {
            CopyRow(
                copy = item.best,
                isBest = true,
                isSelected = item.best.path in selectedPaths,
                onClick = { onToggle(item.best.path) },
            )
            item.others.forEach { copy ->
                CopyRow(
                    copy = copy,
                    isBest = false,
                    isSelected = copy.path in selectedPaths,
                    onClick = { onToggle(copy.path) },
                )
            }
        }
        Spacer(modifier = Modifier.height(14.dp))
        CopyGroupFooter(
            selectedBytes = selectedBytes,
            reclaimableBytes = item.reclaimableBytes,
            selectedOthers = selectedOthers,
            totalOthers = item.others.size,
            allOthersSelected = allOthersSelected,
            onPillClick = { onSetSelection(item.otherPaths, !allOthersSelected) },
        )
    }
}

@Composable
private fun CopyGroupHeader(item: DuplicateCopyGroupItem) {
    val numberFormat = NumberFormat.getIntegerInstance()
    val copyCount = item.others.size + 1
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon3D(iconRes = item.style.glyphRes, palette = item.style.palette, size = 44.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.best.name,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
                modifier = Modifier.basicMarquee(),
            )
            Text(
                text = stringResource(
                    R.string.media_group_summary,
                    pluralStringResource(R.plurals.dup_copy_count, copyCount, numberFormat.format(copyCount)),
                    item.totalBytes.formatStorageSize(),
                ),
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun CopyRow(
    copy: DuplicateCopy,
    isBest: Boolean,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colors = AppTheme.extendedColors
    val primary = MaterialTheme.colorScheme.primary
    val green = colors.accentGreen
    val rowBackground by animateColorAsState(
        targetValue = when {
            isSelected -> primary.copy(alpha = SELECTED_ROW_ALPHA)
            isBest -> MaterialTheme.colorScheme.secondaryContainer
            else -> Color.Transparent
        },
        label = "copyRowBg",
    )
    val folderTint = if (isBest && !isSelected) green else primary
    val rowModifier = if (isBest) {
        Modifier
            .shadow(elevation = 6.dp, shape = RowShape, ambientColor = colors.contactShadow, spotColor = colors.contactShadow)
            .clip(RowShape)
            .background(rowBackground)
            .border(1.5.dp, if (isSelected) primary else green, RowShape)
    } else {
        Modifier
            .clip(RowShape)
            .background(rowBackground)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .then(rowModifier)
            .bounceClick(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(folderTint.copy(alpha = FOLDER_BADGE_ALPHA)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_tool_glyph_file_cleaner),
                contentDescription = null,
                tint = folderTint,
                modifier = Modifier.size(15.dp),
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = copy.folderName ?: stringResource(R.string.dup_folder_root),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
                modifier = Modifier.basicMarquee(),
            )
            Text(
                text = stringResource(
                    R.string.media_group_file_meta,
                    copy.dateLabel,
                    copy.sizeInBytes.formatStorageSize(),
                ),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        when {
            isSelected -> SelectedMark()
            isBest -> KeepBadge()
            else -> Box(
                modifier = Modifier
                    .size(20.dp)
                    .border(1.8.dp, colors.checkboxUnchecked, CircleShape),
            )
        }
    }
}

@Composable
private fun SelectedMark() {
    Box(
        modifier = Modifier
            .size(20.dp)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_check_mark),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(14.dp),
        )
    }
}

@Composable
private fun KeepBadge() {
    Row(
        modifier = Modifier
            .clip(BadgeShape)
            .background(AppTheme.extendedColors.accentGreen)
            .padding(horizontal = 9.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_rate_star),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(10.dp),
        )
        Text(
            text = stringResource(R.string.dup_keep_badge),
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color.White,
            ),
        )
    }
}

@Composable
private fun CopyGroupFooter(
    selectedBytes: Long,
    reclaimableBytes: Long,
    selectedOthers: Int,
    totalOthers: Int,
    allOthersSelected: Boolean,
    onPillClick: () -> Unit,
) {
    val hasSelection = selectedBytes > 0L
    val amountColor by animateColorAsState(
        if (hasSelection) AppTheme.extendedColors.accentGreen else MaterialTheme.colorScheme.primary,
        label = "copyAmount",
    )
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(
                    if (hasSelection) R.string.media_group_selected_to_free else R.string.media_group_can_free,
                ),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
            )
            Text(
                text = (if (hasSelection) selectedBytes else reclaimableBytes).formatStorageSize(),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Black,
                    color = amountColor,
                ),
                maxLines = 1,
            )
        }
        if (totalOthers > 0) {
            SelectOthersPill(
                selectedOthers = selectedOthers,
                totalOthers = totalOthers,
                allSelected = allOthersSelected,
                onClick = onPillClick,
            )
        }
    }
}
