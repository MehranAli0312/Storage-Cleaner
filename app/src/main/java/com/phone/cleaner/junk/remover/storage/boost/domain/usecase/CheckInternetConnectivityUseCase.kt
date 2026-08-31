package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.NetworkConnectivityRepository
import kotlinx.coroutines.flow.Flow

class CheckInternetConnectivityUseCase(
    private val networkConnectivityRepository: NetworkConnectivityRepository,
) {
    suspend operator fun invoke(): Boolean = networkConnectivityRepository.hasActiveInternet()

    fun observe(): Flow<Boolean> = networkConnectivityRepository.observeActiveInternet()
}
