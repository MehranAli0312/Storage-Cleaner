package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import com.phone.cleaner.junk.remover.storage.boost.domain.models.LargeFileEntity
import kotlinx.coroutines.flow.Flow

interface LargeFilesRepository {
    fun getLargeFiles(): Flow<LargeFileEntity>
}
