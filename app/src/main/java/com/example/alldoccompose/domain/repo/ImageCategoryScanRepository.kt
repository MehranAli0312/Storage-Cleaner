package com.example.alldoccompose.domain.repo

import android.content.Context
import com.example.alldoccompose.domain.models.ImageCategory
import com.example.alldoccompose.util.DeleteResult
import com.example.alldoccompose.util.states.ImageCategoryUiState
import kotlinx.coroutines.flow.StateFlow

interface ImageCategoryScanRepository {
    fun uiState(): StateFlow<ImageCategoryUiState>
    fun ensureScan(context: Context, force: Boolean = false)
    fun getCategory(categoryId: String): ImageCategory?
    suspend fun deleteFiles(paths: List<String>): DeleteResult
}
