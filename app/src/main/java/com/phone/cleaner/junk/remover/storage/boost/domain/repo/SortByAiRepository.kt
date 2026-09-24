package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.domain.models.SortByAiCategory
import com.phone.cleaner.junk.remover.storage.boost.util.DeleteResult
import com.phone.cleaner.junk.remover.storage.boost.util.states.SortByAiUiState
import kotlinx.coroutines.flow.StateFlow

interface SortByAiRepository {
    fun uiState(): StateFlow<SortByAiUiState>
    fun ensureScan(context: Context, force: Boolean = false)
    fun getCategory(categoryId: String): SortByAiCategory?
    suspend fun deleteFiles(paths: List<String>, onProgress: (processed: Int) -> Unit): DeleteResult
}
