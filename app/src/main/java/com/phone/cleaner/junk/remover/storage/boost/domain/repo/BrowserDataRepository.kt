package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AutomationCleanResult
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BrowserApp

interface BrowserDataRepository {
    fun canScan(): Boolean
    fun canClean(): Boolean
    fun scanBrowsers(): List<BrowserApp>
    suspend fun clearData(
        packageNames: List<String>,
        onProgress: (current: Int, total: Int) -> Unit,
    ): AutomationCleanResult
}
