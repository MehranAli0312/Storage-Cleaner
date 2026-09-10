package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo

data class ProcessStopState(
    val apps: List<AppInfo> = emptyList(),
    val processedCount: Int = 0,
    val stoppedCount: Int = 0,
    val isFinished: Boolean = false,
) {
    val currentApp: AppInfo? get() = apps.getOrNull(processedCount)
}
