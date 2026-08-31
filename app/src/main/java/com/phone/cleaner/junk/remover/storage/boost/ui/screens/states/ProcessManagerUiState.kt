package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo

/**
 * The running apps the user can act on, as one list.
 *
 * User and system apps are no longer kept apart: both can be stopped, the rows look the same,
 * and splitting them only asked the user to understand a distinction that changed nothing they
 * could do. Apps the system refuses to stop are left out entirely rather than listed as
 * something to look at but not touch.
 */
data class ProcessManagerUiState(
    val apps: List<AppInfo> = emptyList(),
    val isLoading: Boolean = true,
) {
    val isEmpty: Boolean
        get() = !isLoading && apps.isEmpty()
}
