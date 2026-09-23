package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryGroup
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryType
import com.phone.cleaner.junk.remover.storage.boost.domain.models.StorageSpecs
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.JunkCleanerRepository
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.GetDeviceInfoUseCase
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleanerUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class JunkCleanerViewModel(
    private val junkCleanerRepository: JunkCleanerRepository,
    private val getDeviceInfoUseCase: GetDeviceInfoUseCase,
) : ViewModel() {

    val uiState: StateFlow<JunkCleanerUiState> = junkCleanerRepository.uiState

    private val _storageSpecs = MutableStateFlow<StorageSpecs?>(null)
    val storageSpecs = _storageSpecs.asStateFlow()

    fun refreshStorageSpecs() {
        viewModelScope.launch {
            _storageSpecs.value = getDeviceInfoUseCase.storageSpecs()
        }
    }

    fun scanAll() = junkCleanerRepository.scanAll()

    fun syncStorageAccess() = junkCleanerRepository.syncStorageAccess()

    fun syncAutomationAccess() = junkCleanerRepository.syncAutomationAccess()

    suspend fun cleanSelected(): Long = junkCleanerRepository.cleanSelected()

    fun toggleCategoryExpand(type: JunkCategoryType) =
        junkCleanerRepository.toggleCategoryExpand(type)

    fun toggleCategorySelectAll(type: JunkCategoryType) =
        junkCleanerRepository.toggleCategorySelectAll(type)

    fun toggleGroupSelection(group: JunkCategoryGroup) {
        val state = uiState.value
        val categories = state.categories.filter { category ->
            category.type.group == group &&
                category.items.isNotEmpty() &&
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
