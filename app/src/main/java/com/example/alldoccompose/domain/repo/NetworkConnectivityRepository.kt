package com.example.alldoccompose.domain.repo

import kotlinx.coroutines.flow.Flow

interface NetworkConnectivityRepository {
    suspend fun hasActiveInternet(): Boolean
    fun observeActiveInternet(): Flow<Boolean>
}
