package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsagePeriod
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.brandGradientBackground

private val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private val NetworkCardShape = RoundedCornerShape(20.dp)
private val SegmentTrackShape = RoundedCornerShape(16.dp)
private val SegmentThumbShape = RoundedCornerShape(12.dp)
private val SegmentTrackPadding = 4.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DataUsageFilterSheet(
    visible: Boolean,
    networkType: NetworkType,
    period: UsagePeriod,
    onApply: (NetworkType, UsagePeriod) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var pendingNetworkType by remember(networkType) { mutableStateOf(networkType) }
    var pendingPeriod by remember(period) { mutableStateOf(period) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = SheetShape,
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 24.dp)
                .padding(top = 4.dp, bottom = 16.dp),
        ) {
            FilterSheetHeader(onClose = onDismiss)

            Spacer(Modifier.height(20.dp))
            FilterSectionLabel(R.string.data_usage_filter_network)
            Spacer(Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .selectableGroup(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                NetworkType.entries.forEach { option ->
                    NetworkOptionCard(
                        networkType = option,
                        isSelected = option == pendingNetworkType,
                        onClick = { pendingNetworkType = option },
                        modifier = Modifier.weight(1f),
                    )
                }
            }

            Spacer(Modifier.height(20.dp))
            FilterSectionLabel(R.string.data_usage_filter_period)
            Spacer(Modifier.height(10.dp))

            PeriodSegmentedControl(
                selected = pendingPeriod,
                onSelected = { pendingPeriod = it },
            )

            Spacer(Modifier.height(12.dp))

            AnimatedButton(
                horizontal = 0.dp,
                onClick = {
                    onDismiss()
                    onApply(pendingNetworkType, pendingPeriod)
                },
            ) {
                Text(
                    text = stringResource(R.string.data_usage_filter_apply),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }
    }
}

@Composable
private fun FilterSheetHeader(onClose: () -> Unit) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.data_usage_filter_sheet_title),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
            Spacer(Modifier.height(4.dp))
            Text(
                text = stringResource(R.string.data_usage_filter_sheet_subtitle),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(CircleShape)
                .background(AppTheme.extendedColors.mutedBackground)
                .bounceClick(onClick = onClose),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_close),
                contentDescription = stringResource(R.string.close),
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

@Composable
private fun FilterSectionLabel(labelRes: Int) {
    Text(
        text = stringResource(labelRes),
        style = MaterialTheme.typography.labelLarge.copy(
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}

@Composable
private fun NetworkOptionCard(
    networkType: NetworkType,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val primary = MaterialTheme.colorScheme.primary
    val containerColor by animateColorAsState(
        targetValue = if (isSelected) primary.copy(alpha = 0.10f) else MaterialTheme.colorScheme.secondaryContainer,
        label = "networkCardContainer",
    )
    val borderColor by animateColorAsState(
        targetValue = if (isSelected) primary else AppTheme.extendedColors.cardBorder,
        label = "networkCardBorder",
    )
    val labelColor by animateColorAsState(
        targetValue = if (isSelected) primary else MaterialTheme.colorScheme.onBackground,
        label = "networkCardLabel",
    )

    Column(
        modifier = modifier
            .clip(NetworkCardShape)
            .background(containerColor)
            .border(if (isSelected) 1.5.dp else 1.dp, borderColor, NetworkCardShape)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.Top) {
            NetworkIconBadge(
                iconRes = networkType.iconRes(),
                isSelected = isSelected,
            )
            Spacer(Modifier.weight(1f))
            SelectionIndicator(isSelected = isSelected)
        }
        Spacer(Modifier.height(14.dp))
        Text(
            text = stringResource(networkType.labelRes()),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = labelColor,
            ),
        )
    }
}

@Composable
private fun NetworkIconBadge(
    @DrawableRes iconRes: Int,
    isSelected: Boolean,
) {
    Box(
        modifier = Modifier
            .size(40.dp)
            .then(
                if (isSelected) {
                    Modifier.brandGradientBackground(CircleShape)
                } else {
                    Modifier.background(AppTheme.extendedColors.mutedBackground, CircleShape)
                },
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(iconRes),
            contentDescription = null,
            tint = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(width = 26.dp, height = 24.dp),
        )
    }
}

@Composable
private fun SelectionIndicator(isSelected: Boolean) {
    if (isSelected) {
        Box(
            modifier = Modifier
                .size(20.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_tick),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.size(width = 9.dp, height = 8.dp),
            )
        }
    } else {
        Box(
            modifier = Modifier
                .size(20.dp)
                .border(
                    width = 1.5.dp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                    shape = CircleShape,
                ),
        )
    }
}

@Composable
private fun PeriodSegmentedControl(
    selected: UsagePeriod,
    onSelected: (UsagePeriod) -> Unit,
) {
    val options = UsagePeriod.entries

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(SegmentTrackShape)
            .background(AppTheme.extendedColors.mutedBackground)
            .padding(SegmentTrackPadding),
    ) {
        val segmentWidth = maxWidth / options.size
        val thumbOffset by animateDpAsState(
            targetValue = segmentWidth * options.indexOf(selected),
            label = "periodThumbOffset",
        )

        Box(
            modifier = Modifier
                .offset(x = thumbOffset)
                .width(segmentWidth)
                .fillMaxHeight()
                .shadow(elevation = 2.dp, shape = SegmentThumbShape)
                .background(MaterialTheme.colorScheme.secondaryContainer, SegmentThumbShape),
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .selectableGroup(),
        ) {
            options.forEach { option ->
                PeriodSegment(
                    period = option,
                    isSelected = option == selected,
                    onClick = { onSelected(option) },
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

@Composable
private fun PeriodSegment(
    period: UsagePeriod,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val textColor by animateColorAsState(
        targetValue = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
        label = "periodSegmentText",
    )

    Box(
        modifier = modifier
            .fillMaxHeight()
            .clip(SegmentThumbShape)
            .selectable(selected = isSelected, role = Role.RadioButton, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = stringResource(period.labelRes()),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 14.sp,
                fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Medium,
                color = textColor,
            ),
            modifier = Modifier.padding(horizontal = 8.dp),
        )
    }
}

@DrawableRes
private fun NetworkType.iconRes(): Int = when (this) {
    NetworkType.WIFI -> R.drawable.ic_fix_glyph_wifi
    NetworkType.MOBILE -> R.drawable.ic_tool_glyph_data_usage
}
