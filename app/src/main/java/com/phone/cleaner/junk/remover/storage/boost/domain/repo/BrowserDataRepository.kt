package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AutomationCleanResult
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BrowserApp

interface BrowserDataRepository {
    fun canScan(): Boolean
    fun canClean(): Boolean
    suspend fun scanBrowsers(): List<BrowserApp>
    fun invalidate()
    suspend fun clearData(
        packageNames: List<String>,
        onProgress: (current: Int, total: Int) -> Unit,
    ): AutomationCleanResult
}
