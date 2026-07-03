package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.AppDataStore
import com.example.alldoccompose.domain.repo.SplashStatusRepository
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
