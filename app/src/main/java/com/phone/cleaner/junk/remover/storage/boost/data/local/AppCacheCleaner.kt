package com.phone.cleaner.junk.remover.storage.boost.data.local

import com.phone.cleaner.junk.remover.storage.boost.accessibility.CleanerAutomationTask
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AutomationCleanResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AppCacheCleaner(
    private val appCacheScanner: AppCacheScanner,
    private val automationRunner: CleanerAutomationRunner,
) {

    suspend fun clearCaches(
        packageNames: List<String>,
        onProgress: (current: Int, total: Int) -> Unit,
    ): AutomationCleanResult {
        if (packageNames.isEmpty() || !appCacheScanner.canClean()) return AutomationCleanResult()

        val beforeBytes = withContext(Dispatchers.IO) { appCacheScanner.totalCacheBytes(packageNames) }
        val automationState = automationRunner.run(
            task = CleanerAutomationTask.AppCache,
            packageNames = packageNames,
            perAppTimeoutMs = PER_APP_TIMEOUT_MS,
            onProgress = onProgress,
        )
        val afterBytes = withContext(Dispatchers.IO) { appCacheScanner.totalCacheBytes(packageNames) }

        return AutomationCleanResult(
            freedBytes = (beforeBytes - afterBytes).coerceAtLeast(0L),
            processedCount = automationState.processedCount,
            isStoppedByUser = automationState.isStoppedByUser,
        )
    }

    private companion object {
        const val PER_APP_TIMEOUT_MS = 15_000L
    }
}
