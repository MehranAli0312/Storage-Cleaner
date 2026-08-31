package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import kotlinx.coroutines.flow.Flow

interface SplashStatusRepository {

    suspend fun getSplashStatus(): Flow<Boolean>
    suspend fun writeSplashStatus()

}