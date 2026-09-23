package com.phone.cleaner.junk.remover.storage.boost.ui.screens.states

import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models.sizeBytes

@Immutable
data class AppUninstallQueue(
    val apps: List<AppInfo>,
    val currentIndex: Int = 0,
    val isAwaitingResult: Boolean = false,
    val removedPackages: Set<String> = emptySet(),
    val stopRequested: Boolean = false,
) {
    val current: AppInfo?
        get() = apps.getOrNull(currentIndex)

    val isFinished: Boolean
        get() = stopRequested || current == null

    val removedCount: Int
        get() = removedPackages.size

    val freedBytes: Long
        get() = apps.filter { it.packageName in removedPackages }.sumOf { it.sizeBytes }
}
