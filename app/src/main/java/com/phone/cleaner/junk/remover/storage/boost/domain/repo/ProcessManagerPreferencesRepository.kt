package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import kotlinx.coroutines.flow.Flow

interface ProcessManagerPreferencesRepository {
    fun skipStartIntro(): Flow<Boolean>
    suspend fun setSkipStartIntro(skip: Boolean)
}
