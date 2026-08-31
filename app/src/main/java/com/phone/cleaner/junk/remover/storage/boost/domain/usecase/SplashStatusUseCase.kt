package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.SplashStatusRepository
import kotlinx.coroutines.flow.Flow

class SplashStatusUseCase(private val splashStatusRepository: SplashStatusRepository) {

    suspend fun getSplashStatus(): Flow<Boolean> {
        return splashStatusRepository.getSplashStatus()
    }

    suspend fun writeSplashStatus() {
        splashStatusRepository.writeSplashStatus()
    }

}