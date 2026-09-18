package com.phone.cleaner.junk.remover.storage.boost.accessibility

data class CleanerAutomationState(
    val task: CleanerAutomationTask = CleanerAutomationTask.AppCache,
    val packageNames: List<String> = emptyList(),
    val processedCount: Int = 0,
    val isActive: Boolean = false,
    val isFinished: Boolean = false,
    val isStoppedByUser: Boolean = false,
) {
    val totalCount: Int get() = packageNames.size

    val currentPosition: Int get() = (processedCount + 1).coerceAtMost(totalCount)
}
