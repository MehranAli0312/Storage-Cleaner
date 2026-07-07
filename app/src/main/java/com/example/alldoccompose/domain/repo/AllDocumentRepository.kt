package com.example.alldoccompose.domain.repo

import android.content.Context
import com.example.alldoccompose.domain.models.AllDocumentEntity
import kotlinx.coroutines.flow.Flow

interface AllDocumentRepository {
    suspend fun getAllDocuments(context: Context): Flow<AllDocumentEntity?>
}