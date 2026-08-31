package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import kotlinx.coroutines.flow.Flow

interface NetworkConnectivityRepository {
    suspend fun hasActiveInternet(): Boolean
    fun observeActiveInternet(): Flow<Boolean>
}
