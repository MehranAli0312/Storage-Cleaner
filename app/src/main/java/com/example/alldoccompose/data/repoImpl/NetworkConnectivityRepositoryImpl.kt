package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.NetworkConnectivityChecker
import com.example.alldoccompose.domain.repo.NetworkConnectivityRepository

class NetworkConnectivityRepositoryImpl(
    private val networkConnectivityChecker: NetworkConnectivityChecker,
) : NetworkConnectivityRepository {

    override suspend fun hasActiveInternet(): Boolean =
        networkConnectivityChecker.hasActiveInternet()
}
