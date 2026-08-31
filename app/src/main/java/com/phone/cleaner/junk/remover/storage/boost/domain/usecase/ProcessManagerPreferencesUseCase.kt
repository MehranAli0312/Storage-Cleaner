package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.ProcessManagerPreferencesRepository
import kotlinx.coroutines.flow.Flow

class ProcessManagerPreferencesUseCase(
    private val repository: ProcessManagerPreferencesRepository,
) {
    fun skipStartIntro(): Flow<Boolean> = repository.skipStartIntro()

    suspend fun setSkipStartIntro(skip: Boolean) {
        repository.setSkipStartIntro(skip)
    }
}
