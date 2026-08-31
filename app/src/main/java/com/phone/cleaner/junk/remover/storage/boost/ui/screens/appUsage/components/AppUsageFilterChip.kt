package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appUsage.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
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
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor

private val ChipBackground = Color(0x1A0075FD)
private val ChipTextColor = Color(0xFF222B45)

/**
 * The tinted chip that opens a filter menu.
 *
 * With [enabled] false it still renders, because on a single app's screen the metric is
 * inherited from the list the user tapped through and is shown as a reminder of what the
 * numbers mean, not as something to change there.
 */
@Composable
internal fun <T> AppUsageFilterChip(
    @StringRes labelRes: Int,
    width: Dp,
    menuWidth: Dp,
    options: List<T>,
    selected: T,
    optionLabel: (T) -> Int,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Row(
            modifier = Modifier
                .width(width)
                .height(34.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(ChipBackground)
                .then(if (enabled) Modifier.clickable { expanded = true } else Modifier)
                .padding(start = 12.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = ChipTextColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                ),
            )
            Icon(
                painter = painterResource(R.drawable.ic_arrow_down),
                contentDescription = null,
                tint = ChipTextColor,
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
                    width = menuWidth,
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
    width: Dp,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .width(width)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (isSelected) AppMainColor else MaterialTheme.colorScheme.onBackground,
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
