package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppCache
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AutomationCleanResult

interface AppCacheRepository {
    fun hasAccess(): Boolean
    fun scanAppCaches(): List<AppCache>
    suspend fun clearCaches(
        packageNames: List<String>,
        onProgress: (current: Int, total: Int) -> Unit,
    ): AutomationCleanResult
}
