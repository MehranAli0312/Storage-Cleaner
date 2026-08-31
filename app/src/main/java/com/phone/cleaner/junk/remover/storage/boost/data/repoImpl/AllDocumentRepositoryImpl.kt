package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.data.local.AllDocumentsSource
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.AllDocumentRepository
import kotlinx.coroutines.flow.Flow

class AllDocumentRepositoryImpl(private val allDocumentsSource: AllDocumentsSource) :
    AllDocumentRepository {
    override suspend fun getAllDocuments(context: Context): Flow<AllDocumentEntity?> {
        return allDocumentsSource.getAllDocuments(context)
    }
}