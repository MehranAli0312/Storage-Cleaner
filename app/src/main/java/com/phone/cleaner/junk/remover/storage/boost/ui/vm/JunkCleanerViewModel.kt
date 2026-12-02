package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CleanerOperationKind
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryType
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.JunkCleanerRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.session.CleanerSession
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.JunkCleaningPlan
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.cleaningPlan
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleanerUiState
import kotlinx.coroutines.flow.StateFlow

class JunkCleanerViewModel(
    private val junkCleanerRepository: JunkCleanerRepository,
    private val cleanerSession: CleanerSession,
) : ViewModel() {

    val uiState: StateFlow<JunkCleanerUiState> = junkCleanerRepository.uiState

    val cleaningPlan: JunkCleaningPlan = uiState.value.cleaningPlan()


    fun scanAll() = junkCleanerRepository.scanAll()

    fun syncStorageAccess() = junkCleanerRepository.syncStorageAccess()


    fun startCleaning(): Boolean {
        val state = uiState.value
        if (!state.hasSelectedItems || state.isCleaning) return false
        return cleanerSession.start(CleanerOperationKind.JUNK, state.totalSelectedCount) {
            junkCleanerRepository.cleanSelected()
        }
    }

    fun toggleCategoryExpand(type: JunkCategoryType) =
        junkCleanerRepository.toggleCategoryExpand(type)

    fun toggleCategorySelectAll(type: JunkCategoryType) =
        junkCleanerRepository.toggleCategorySelectAll(type)

    fun toggleGroupSelection(group: JunkCategoryGroup, isPro: Boolean) {
        val state = uiState.value
        val categories = state.categories.filter { category ->
            category.type.group == group &&
                category.items.isNotEmpty() &&
                (isPro || !category.type.requiresPro) &&
                if (category.type.requiresAutomationAccess) state.hasAutomationAccess else state.hasStorageAccess
        }
        val selectAll = !categories.all { it.isAllSelected }
        categories
            .filter { it.isAllSelected != selectAll }
            .forEach { junkCleanerRepository.toggleCategorySelectAll(it.type) }
    }

    fun toggleItemSelection(type: JunkCategoryType, itemId: String, isSelected: Boolean) =
        junkCleanerRepository.toggleItemSelection(type, itemId, isSelected)
}
