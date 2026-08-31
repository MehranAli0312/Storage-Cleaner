package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.NetworkConnectivityChecker
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.NetworkConnectivityRepository
import kotlinx.coroutines.flow.Flow

class NetworkConnectivityRepositoryImpl(
    private val networkConnectivityChecker: NetworkConnectivityChecker,
) : NetworkConnectivityRepository {

    override suspend fun hasActiveInternet(): Boolean =
        networkConnectivityChecker.hasActiveInternet()

    override fun observeActiveInternet(): Flow<Boolean> =
        networkConnectivityChecker.observeActiveInternet()
}
