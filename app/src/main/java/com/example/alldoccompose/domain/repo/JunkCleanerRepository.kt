package com.example.alldoccompose.domain.repo

import com.example.alldoccompose.domain.models.JunkCategoryType
import com.example.alldoccompose.ui.screens.states.JunkCleanerUiState
import kotlinx.coroutines.flow.StateFlow

interface JunkCleanerRepository {
    val uiState: StateFlow<JunkCleanerUiState>

    fun scanAll()
    suspend fun cleanSelected(): Long
    fun toggleCategoryExpand(type: JunkCategoryType)
    fun toggleCategorySelectAll(type: JunkCategoryType)
    fun toggleItemSelection(type: JunkCategoryType, itemId: String, isSelected: Boolean)
}
