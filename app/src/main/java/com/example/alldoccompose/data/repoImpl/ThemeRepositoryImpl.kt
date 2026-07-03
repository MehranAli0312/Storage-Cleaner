package com.example.alldoccompose.data.repoImpl

import com.example.alldoccompose.data.local.AppDataStore
import com.example.alldoccompose.domain.repo.ThemeRepository
import kotlinx.coroutines.flow.Flow

class ThemeRepositoryImpl(
    private val dataStore: AppDataStore
) : ThemeRepository {

    override fun getDarkMode(): Flow<Boolean> = dataStore.getDarkMode()

    override suspend fun setDarkMode(isDarkMode: Boolean) {
        dataStore.setDarkMode(isDarkMode)
    }
}
