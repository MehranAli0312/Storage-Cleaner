package com.phone.cleaner.junk.remover.storage.boost.domain.usecase

import com.phone.cleaner.junk.remover.storage.boost.domain.repo.ThemeRepository
import kotlinx.coroutines.flow.Flow

class ThemeUseCase(private val themeRepository: ThemeRepository) {

    fun getDarkMode(): Flow<Boolean> = themeRepository.getDarkMode()

    suspend fun setDarkMode(isDarkMode: Boolean) {
        themeRepository.setDarkMode(isDarkMode)
    }
}
