package com.example.alldoccompose.ui.screens.duplicate.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.alldoccompose.ui.common.AppCheckbox
import com.example.alldoccompose.ui.theme.AppTheme

@Composable
internal fun DuplicateSelectionCheckbox(
    checked: Boolean,
    onCheckedChange: () -> Unit,
) {
    AppCheckbox(
        checked = checked,
        onCheckedChange = onCheckedChange,
        size = 20.dp,
        uncheckedColor = AppTheme.extendedColors.checkboxUnchecked,
    )
}
