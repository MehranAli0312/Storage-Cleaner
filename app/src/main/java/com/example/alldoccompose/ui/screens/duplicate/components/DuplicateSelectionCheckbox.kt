package com.example.alldoccompose.ui.screens.duplicate.components

import androidx.compose.runtime.Composable
import com.example.alldoccompose.ui.common.AppCheckbox

@Composable
internal fun DuplicateSelectionCheckbox(
    checked: Boolean,
    onCheckedChange: () -> Unit,
) {
    AppCheckbox(
        checked = checked,
        onCheckedChange = onCheckedChange,
    )
}
