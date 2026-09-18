package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.accessibility.AccessibilityNodeActions
import com.phone.cleaner.junk.remover.storage.boost.accessibility.CleanerAutomationSession
import com.phone.cleaner.junk.remover.storage.boost.accessibility.CleanerAutomationTask
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.withTimeoutOrNull

class CleanerAutomationRunner(private val context: Context) {

    suspend fun run(
        task: CleanerAutomationTask,
        packageNames: List<String>,
        perAppTimeoutMs: Long,
        onProgress: (current: Int, total: Int) -> Unit,
    ): Boolean {
        val first = CleanerAutomationSession.start(task, packageNames) ?: return false

        try {
            if (!AccessibilityNodeActions.openAppInfo(context, first)) return false
            val finalState = withTimeoutOrNull(packageNames.size * perAppTimeoutMs) {
                CleanerAutomationSession.state
                    .onEach { onProgress(it.currentPosition, it.totalCount) }
                    .first { it.isFinished }
            }
            return finalState?.isStoppedByUser == true
        } finally {
            if (CleanerAutomationSession.isFlowActive) CleanerAutomationSession.abort()
            AccessibilityNodeActions.bringAppToFront(context)
        }
    }
}
