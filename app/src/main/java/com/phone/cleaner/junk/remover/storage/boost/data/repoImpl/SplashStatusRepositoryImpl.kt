package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.AppDataStore
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.SplashStatusRepository
import kotlinx.coroutines.flow.Flow

class SplashStatusRepositoryImpl(
    private val dataStore: AppDataStore
) : SplashStatusRepository {
    override suspend fun getSplashStatus(): Flow<Boolean> {
        return dataStore.readOnBoardStatus()
    }

    override suspend fun writeSplashStatus() {
        dataStore.writeOnBoardStatus()
    }
}
