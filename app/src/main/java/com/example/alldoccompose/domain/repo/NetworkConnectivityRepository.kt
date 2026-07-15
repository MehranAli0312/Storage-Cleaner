package com.example.alldoccompose.domain.repo

interface NetworkConnectivityRepository {
    suspend fun hasActiveInternet(): Boolean
}
