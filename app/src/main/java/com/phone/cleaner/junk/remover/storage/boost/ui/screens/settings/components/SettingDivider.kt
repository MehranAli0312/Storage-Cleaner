package com.phone.cleaner.junk.remover.storage.boost.ui.screens.settings.components

import androidx.compose.foundation.layout.width
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

@Composable
internal fun SettingDivider() {
    HorizontalDivider(
        color = AppTheme.extendedColors.cardBorder,
        thickness = 1.dp,
    )
}
@Composable
internal fun SettingDividerVertical() {
    VerticalDivider(
        color = AppTheme.extendedColors.cardBorder,
        thickness = 1.dp,
    )
}
