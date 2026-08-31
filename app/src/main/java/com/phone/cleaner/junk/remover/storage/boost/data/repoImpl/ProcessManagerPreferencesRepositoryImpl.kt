package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.AppDataStore
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.ProcessManagerPreferencesRepository
import kotlinx.coroutines.flow.Flow

class ProcessManagerPreferencesRepositoryImpl(
    private val dataStore: AppDataStore,
) : ProcessManagerPreferencesRepository {

    override fun skipStartIntro(): Flow<Boolean> = dataStore.skipProcessManagerStartIntro()

    override suspend fun setSkipStartIntro(skip: Boolean) {
        dataStore.setSkipProcessManagerStartIntro(skip)
    }
}
