package com.phone.cleaner.junk.remover.storage.boost.ui.screens.dataUsage.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.NetworkType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.UsagePeriod
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor

private val FilterBackground = Color(0x1A0075FD)
private val FilterTextColor = Color(0xFF222B45)

/**
 * The transport and month pickers. Both are the same control with different options, so
 * they are one composable driven by a label and a menu rather than two near-copies.
 */
@Composable
internal fun DataUsageFilterBar(
    networkType: NetworkType,
    period: UsagePeriod,
    onNetworkTypeSelected: (NetworkType) -> Unit,
    onPeriodSelected: (UsagePeriod) -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FilterDropdown(
            labelRes = networkType.labelRes(),
            width = 97.dp,
            options = NetworkType.entries,
            selected = networkType,
            optionLabel = { it.labelRes() },
            onSelect = onNetworkTypeSelected,
        )

        FilterDropdown(
            labelRes = period.labelRes(),
            width = 111.dp,
            options = UsagePeriod.entries,
            selected = period,
            optionLabel = { it.labelRes() },
            onSelect = onPeriodSelected,
        )
    }
}

@Composable
private fun <T> FilterDropdown(
    @StringRes labelRes: Int,
    width: androidx.compose.ui.unit.Dp,
    options: List<T>,
    selected: T,
    optionLabel: (T) -> Int,
    onSelect: (T) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        Row(
            modifier = Modifier
                .width(width)
                .height(34.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(FilterBackground)
                .clickable { expanded = true }
                .padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = FilterTextColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            Icon(
                painter = painterResource(R.drawable.ic_arrow_down),
                contentDescription = null,
                tint = FilterTextColor,
                modifier = Modifier.size(24.dp),
            )
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            shape = RoundedCornerShape(10.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            shadowElevation = 5.dp,
            tonalElevation = 0.dp,
        ) {
            options.forEach { option ->
                FilterOptionRow(
                    labelRes = optionLabel(option),
                    isSelected = option == selected,
                    onClick = {
                        expanded = false
                        onSelect(option)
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
            .width(130.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (isSelected) AppMainColor else MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
            ),
        )
        if (isSelected) {
            Icon(
                painter = painterResource(R.drawable.ic_tick),
                contentDescription = null,
                tint = AppMainColor,
                modifier = Modifier.size(14.dp),
            )
        }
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
