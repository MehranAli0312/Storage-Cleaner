package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models

import androidx.compose.ui.state.ToggleableState
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategory

val JunkCategory.selectionState: ToggleableState
    get() = when {
        items.isEmpty() || selectedIds.isEmpty() -> ToggleableState.Off
        isAllSelected -> ToggleableState.On
        else -> ToggleableState.Indeterminate
    }

fun List<JunkCategory>.selectionState(): ToggleableState {
    val selectable = filter { it.items.isNotEmpty() }
    return when {
        selectable.isEmpty() || selectable.all { it.selectedIds.isEmpty() } -> ToggleableState.Off
        selectable.all { it.isAllSelected } -> ToggleableState.On
        else -> ToggleableState.Indeterminate
    }
}
