package com.phone.cleaner.junk.remover.storage.boost.data.local

import com.phone.cleaner.junk.remover.storage.boost.accessibility.CleanerAutomationTask
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AutomationCleanResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BrowserDataCleaner(
    private val browserAppsScanner: BrowserAppsScanner,
    private val automationRunner: CleanerAutomationRunner,
) {

    suspend fun clearData(
        packageNames: List<String>,
        onProgress: (current: Int, total: Int) -> Unit,
    ): AutomationCleanResult {
        if (packageNames.isEmpty() || !browserAppsScanner.canClean()) return AutomationCleanResult()

        val beforeBytes = withContext(Dispatchers.IO) { browserAppsScanner.totalDataBytes(packageNames) }
        val automationState = automationRunner.run(
            task = CleanerAutomationTask.BrowserData,
            packageNames = packageNames,
            perAppTimeoutMs = PER_APP_TIMEOUT_MS,
            onProgress = onProgress,
        )
        val afterBytes = withContext(Dispatchers.IO) { browserAppsScanner.totalDataBytes(packageNames) }

        return AutomationCleanResult(
            freedBytes = (beforeBytes - afterBytes).coerceAtLeast(0L),
            processedCount = automationState.processedCount,
            isStoppedByUser = automationState.isStoppedByUser,
        )
    }

    private companion object {
        const val PER_APP_TIMEOUT_MS = 24_000L
    }
}
