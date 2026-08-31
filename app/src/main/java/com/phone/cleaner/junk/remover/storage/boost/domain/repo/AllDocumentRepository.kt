package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import android.content.Context
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity
import kotlinx.coroutines.flow.Flow

interface AllDocumentRepository {
    suspend fun getAllDocuments(context: Context): Flow<AllDocumentEntity?>
}