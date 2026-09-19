package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo

data class ProcessManagerUiState(
    val apps: List<AppInfo> = emptyList(),
    val isLoading: Boolean = true,
    val isComplete: Boolean = false,
) {
    val isEmpty: Boolean
        get() = !isLoading && apps.isEmpty()
}
