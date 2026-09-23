package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaDirection
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaSortOrder
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.style
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat

private val SummaryShape = RoundedCornerShape(24.dp)
private val TabShape = RoundedCornerShape(23.dp)
private val TabItemShape = RoundedCornerShape(19.dp)
private val ChipShape = RoundedCornerShape(16.dp)

@Composable
internal fun WaSeeAllSummaryCard(
    type: WhatsAppMediaType,
    items: List<WhatsAppMediaEntity>,
    modifier: Modifier = Modifier,
) {
    val style = type.style
    val colorScheme = MaterialTheme.colorScheme
    val numberFormat = NumberFormat.getIntegerInstance()
    val sentCount = items.count { it.isSent }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(SummaryShape)
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(iconRes = style.glyphRes, palette = style.palette, size = 46.dp)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = pluralStringResource(style.countRes, items.size, numberFormat.format(items.size)),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = stringResource(
                    R.string.wa_received_sent_count,
                    numberFormat.format(items.size - sentCount),
                    numberFormat.format(sentCount),
                ),
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = items.sumOf { it.sizeInBytes }.formatStorageSize(),
            style = MaterialTheme.typography.titleMedium.copy(
                fontSize = 18.sp,
                fontWeight = FontWeight.Black,
                color = colorScheme.onBackground,
            ),
            maxLines = 1,
        )
    }
}

@Composable
internal fun WaDirectionTabs(
    selected: WaDirection,
    receivedBytes: Long,
    sentBytes: Long,
    onSelect: (WaDirection) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(TabShape)
            .background(AppTheme.extendedColors.mutedBackground)
            .padding(4.dp),
    ) {
        WaDirection.entries.forEach { direction ->
            DirectionTab(
                label = stringResource(
                    R.string.wa_tab_label,
                    stringResource(if (direction == WaDirection.SENT) R.string.sent else R.string.received),
                    (if (direction == WaDirection.SENT) sentBytes else receivedBytes).formatStorageSize(),
                ),
                isSelected = direction == selected,
                onClick = { onSelect(direction) },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun DirectionTab(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val background by animateColorAsState(
        targetValue = if (isSelected) colorScheme.secondaryContainer else Color.Transparent,
        label = "waTabBackground",
    )
    val content by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary else colorScheme.onSurfaceVariant,
        label = "waTabContent",
    )
    Box(
        modifier = modifier
            .height(38.dp)
            .then(
                if (isSelected) {
                    Modifier.shadow(
                        elevation = 4.dp,
                        shape = TabItemShape,
                        ambientColor = AppTheme.extendedColors.contactShadow,
                        spotColor = AppTheme.extendedColors.contactShadow,
                    )
                } else {
                    Modifier
                },
            )
            .clip(TabItemShape)
            .background(background)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.5.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                color = content,
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@Composable
internal fun WaSortChips(
    selected: WaSortOrder,
    onSelect: (WaSortOrder) -> Unit,
    modifier: Modifier = Modifier,
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(WaSortOrder.entries, key = { it.name }) { order ->
            SortChip(
                label = stringResource(order.labelRes),
                isSelected = order == selected,
                onClick = { onSelect(order) },
            )
        }
    }
}

@Composable
internal fun SortChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    val colorScheme = MaterialTheme.colorScheme
    val background by animateColorAsState(
        targetValue = if (isSelected) colorScheme.primary else colorScheme.secondaryContainer,
        label = "waChipBackground",
    )
    Row(
        modifier = Modifier
            .height(32.dp)
            .clip(ChipShape)
            .background(background)
            .then(
                if (isSelected) Modifier else Modifier.border(1.dp, AppTheme.extendedColors.cardBorder, ChipShape),
            )
            .bounceClick(onClick = onClick)
            .padding(horizontal = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        if (isSelected) {
            Icon(
                painter = painterResource(R.drawable.ic_check_mark),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp),
            )
        }
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (isSelected) Color.White else colorScheme.onBackground,
            ),
            maxLines = 1,
        )
    }
}

@Composable
internal fun WaGroupHeader(
    label: String,
    type: WhatsAppMediaType,
    items: List<WhatsAppMediaEntity>,
    allSelected: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp, end = 4.dp, top = 10.dp, bottom = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onBackground,
                ),
                maxLines = 1,
            )
            Text(
                text = stringResource(
                    R.string.wa_group_meta,
                    pluralStringResource(
                        type.style.countRes,
                        items.size,
                        NumberFormat.getIntegerInstance().format(items.size),
                    ),
                    items.sumOf { it.sizeInBytes }.formatStorageSize(),
                ),
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
            )
        }
        Text(
            text = stringResource(if (allSelected) R.string.wa_deselect else R.string.wa_select),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = colorScheme.primary,
            ),
            modifier = Modifier
                .clip(ChipShape)
                .clickable(onClick = onToggle)
                .padding(horizontal = 8.dp, vertical = 6.dp),
        )
    }
}
