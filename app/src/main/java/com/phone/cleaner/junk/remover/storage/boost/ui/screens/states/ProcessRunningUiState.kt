package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo

data class ProcessRunningUiState(
    val remainingApps: List<AppInfo> = emptyList(),
    val totalCount: Int = 0,
    val processedCount: Int = 0,
    val stoppedCount: Int = 0,
    val isCompleted: Boolean = false,
    val isAborted: Boolean = false,
    val awaitingPackage: String? = null,
) {
    val currentApp: AppInfo? get() = remainingApps.firstOrNull()

    val currentIndex: Int get() = processedCount

    val progress: Float
        get() = if (totalCount <= 0) 0f else processedCount.toFloat() / totalCount.toFloat()
}
