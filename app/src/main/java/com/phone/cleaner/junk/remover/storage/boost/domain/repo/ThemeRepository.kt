package com.phone.cleaner.junk.remover.storage.boost.domain.repo

import kotlinx.coroutines.flow.Flow

interface ThemeRepository {
    fun getDarkMode(): Flow<Boolean>
    suspend fun setDarkMode(isDarkMode: Boolean)
}
