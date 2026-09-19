package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo

data class ProcessStopState(
    val apps: List<AppInfo> = emptyList(),
    val processedCount: Int = 0,
    val stoppedCount: Int = 0,
    val isActive: Boolean = false,
    val isFinished: Boolean = false,
    val isStoppedByUser: Boolean = false,
) {
    val currentApp: AppInfo? get() = apps.getOrNull(processedCount)

    val totalCount: Int get() = apps.size

    val currentPosition: Int get() = (processedCount + 1).coerceAtMost(totalCount)
}
