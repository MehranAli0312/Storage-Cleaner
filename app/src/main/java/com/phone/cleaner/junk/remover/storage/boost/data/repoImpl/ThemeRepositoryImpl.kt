package com.phone.cleaner.junk.remover.storage.boost.data.repoImpl

import com.phone.cleaner.junk.remover.storage.boost.data.local.AppDataStore
import com.phone.cleaner.junk.remover.storage.boost.domain.repo.ThemeRepository
import kotlinx.coroutines.flow.Flow

class ThemeRepositoryImpl(
    private val dataStore: AppDataStore
) : ThemeRepository {

    override fun getDarkMode(): Flow<Boolean> = dataStore.getDarkMode()

    override suspend fun setDarkMode(isDarkMode: Boolean) {
        dataStore.setDarkMode(isDarkMode)
    }
}
