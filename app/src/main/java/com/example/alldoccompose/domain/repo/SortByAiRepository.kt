package com.example.alldoccompose.domain.repo

import android.content.Context
import com.example.alldoccompose.domain.models.SortByAiCategory
import com.example.alldoccompose.util.DeleteResult
import com.example.alldoccompose.util.states.SortByAiUiState
import kotlinx.coroutines.flow.StateFlow

interface SortByAiRepository {
    fun uiState(): StateFlow<SortByAiUiState>
    fun ensureScan(context: Context, force: Boolean = false)
    fun getCategory(categoryId: String): SortByAiCategory?
    suspend fun deleteFiles(paths: List<String>): DeleteResult
}
