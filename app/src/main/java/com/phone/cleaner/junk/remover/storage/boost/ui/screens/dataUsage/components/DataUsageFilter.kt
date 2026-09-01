package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsagePeriod
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.topRound

/**
 * What the screen is currently reporting on, as one line: "This Month · Mobile".
 *
 * The two filters are a single control rather than two dropdowns because they are read as
 * one sentence — a month on a transport — and because a screen about which apps eat data
 * should open on that list, not on two pickers.
 *
 * With [onClick] null it is the same line without the affordance: one app's screen inherits
 * the list's filters and cannot change them, so a chip that looked tappable there would be
 * offering something it does not do.
 */
@Composable
internal fun DataUsageFilterChip(
    networkType: NetworkType,
    period: UsagePeriod,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.10f))
            .then(if (onClick != null) Modifier.bounceClick(onClick = onClick) else Modifier)
            .padding(
                start = 12.dp,
                end = if (onClick != null) 8.dp else 12.dp,
                top = 8.dp,
                bottom = 8.dp,
            ),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Text(
            text = stringResource(
                R.string.data_usage_filter_label,
                stringResource(period.labelRes()),
                stringResource(networkType.labelRes()),
            ),
            style = MaterialTheme.typography.labelMedium.copy(
                color = MaterialTheme.colorScheme.primary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
        if (onClick != null) {
            Icon(
                painter = painterResource(R.drawable.ic_arrow_down),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp),
            )
        }
    }
}

/** Both filters in one sheet, since the chip that opens it reads as one selection. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DataUsageFilterSheet(
    visible: Boolean,
    networkType: NetworkType,
    period: UsagePeriod,
    onNetworkTypeSelected: (NetworkType) -> Unit,
    onPeriodSelected: (UsagePeriod) -> Unit,
    onDismiss: () -> Unit,
) {
    if (!visible) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = topRound,
        containerColor = MaterialTheme.colorScheme.secondaryContainer,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
                .padding(bottom = 16.dp),
        ) {
            Text(
                text = stringResource(R.string.data_usage_filter_sheet_title),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )

            Spacer(Modifier.height(12.dp))

            NetworkType.entries.forEach { option ->
                FilterOptionRow(
                    labelRes = option.labelRes(),
                    isSelected = option == networkType,
                    onClick = {
                        onDismiss()
                        onNetworkTypeSelected(option)
                    },
                )
            }

            Spacer(Modifier.height(8.dp))

            UsagePeriod.entries.forEach { option ->
                FilterOptionRow(
                    labelRes = option.labelRes(),
                    isSelected = option == period,
                    onClick = {
                        onDismiss()
                        onPeriodSelected(option)
                    },
                )
            }
        }
    }
}

@Composable
private fun FilterOptionRow(
    @StringRes labelRes: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .bounceClick(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelLarge.copy(
                color = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onBackground
                },
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
        if (isSelected) {
            Icon(
                painter = painterResource(R.drawable.ic_tick),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(14.dp),
            )
        }
    }
}

/**
 * The header of the collapsed daily chart. It sits under the list because the month's shape
 * is context for the ranking, not the answer the screen opens with.
 */
@Composable
internal fun DataUsageBreakdownHeader(
    expanded: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .bounceClick(onClick = onToggle)
            .padding(horizontal = 6.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.data_usage_daily_breakdown),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
        )
        Icon(
            painter = painterResource(R.drawable.ic_arrow_down),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .size(20.dp)
                .rotate(if (expanded) 180f else 0f),
        )
    }
}

@StringRes
private fun NetworkType.labelRes(): Int = when (this) {
    NetworkType.WIFI -> R.string.data_usage_wifi
    NetworkType.MOBILE -> R.string.data_usage_mobile
}

@StringRes
private fun UsagePeriod.labelRes(): Int = when (this) {
    UsagePeriod.THIS_MONTH -> R.string.data_usage_this_month
    UsagePeriod.LAST_MONTH -> R.string.data_usage_last_month
}

