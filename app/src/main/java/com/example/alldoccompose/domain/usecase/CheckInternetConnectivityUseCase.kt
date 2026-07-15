package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.NetworkConnectivityRepository

class CheckInternetConnectivityUseCase(
    private val networkConnectivityRepository: NetworkConnectivityRepository,
) {
    suspend operator fun invoke(): Boolean = networkConnectivityRepository.hasActiveInternet()
}
