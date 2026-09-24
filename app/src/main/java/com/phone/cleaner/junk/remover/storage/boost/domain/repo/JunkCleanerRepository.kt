package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanResult
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryType
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleanerUiState
import kotlinx.coroutines.flow.StateFlow

interface JunkCleanerRepository {
    val uiState: StateFlow<JunkCleanerUiState>

    fun scanAll()
    fun syncStorageAccess()

    fun syncAutomationAccess()
    suspend fun cleanSelected(): CleanResult
    fun toggleCategoryExpand(type: JunkCategoryType)
    fun toggleCategorySelectAll(type: JunkCategoryType)
    fun toggleItemSelection(type: JunkCategoryType, itemId: String, isSelected: Boolean)
}
