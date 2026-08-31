package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.runtime.Composable
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppCheckbox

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
