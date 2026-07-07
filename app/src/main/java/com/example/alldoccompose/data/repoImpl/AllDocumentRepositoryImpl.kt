package com.example.alldoccompose.data.repoImpl

import android.content.Context
import com.example.alldoccompose.data.local.AllDocumentsSource
import com.example.alldoccompose.domain.models.AllDocumentEntity
import com.example.alldoccompose.domain.repo.AllDocumentRepository
import kotlinx.coroutines.flow.Flow

class AllDocumentRepositoryImpl(private val allDocumentsSource: AllDocumentsSource) :
    AllDocumentRepository {
    override suspend fun getAllDocuments(context: Context): Flow<AllDocumentEntity?> {
        return allDocumentsSource.getAllDocuments(context)
    }
}