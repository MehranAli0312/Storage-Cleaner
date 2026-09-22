package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity

interface AllDocumentRepository {
    suspend fun getAllDocuments(): List<AllDocumentEntity>
}
