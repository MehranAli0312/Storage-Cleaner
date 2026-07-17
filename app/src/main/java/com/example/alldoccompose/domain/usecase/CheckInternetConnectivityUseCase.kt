package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.NetworkConnectivityRepository
import kotlinx.coroutines.flow.Flow

class CheckInternetConnectivityUseCase(
    private val networkConnectivityRepository: NetworkConnectivityRepository,
) {
    suspend operator fun invoke(): Boolean = networkConnectivityRepository.hasActiveInternet()

    fun observe(): Flow<Boolean> = networkConnectivityRepository.observeActiveInternet()
}
