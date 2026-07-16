package com.example.alldoccompose.ui.vm

import androidx.lifecycle.ViewModel
import com.example.alldoccompose.domain.models.JunkCategoryType
import com.example.alldoccompose.domain.repo.JunkCleanerRepository
import com.example.alldoccompose.ui.screens.states.JunkCleanerUiState
import kotlinx.coroutines.flow.StateFlow

class JunkCleanerViewModel(
    private val junkCleanerRepository: JunkCleanerRepository,
) : ViewModel() {

    val uiState: StateFlow<JunkCleanerUiState> = junkCleanerRepository.uiState

    fun scanAll() = junkCleanerRepository.scanAll()

    suspend fun cleanSelected(): Long = junkCleanerRepository.cleanSelected()

    fun toggleCategoryExpand(type: JunkCategoryType) =
        junkCleanerRepository.toggleCategoryExpand(type)

    fun toggleCategorySelectAll(type: JunkCategoryType) =
        junkCleanerRepository.toggleCategorySelectAll(type)

    fun toggleItemSelection(type: JunkCategoryType, itemId: String, isSelected: Boolean) =
        junkCleanerRepository.toggleItemSelection(type, itemId, isSelected)
}
