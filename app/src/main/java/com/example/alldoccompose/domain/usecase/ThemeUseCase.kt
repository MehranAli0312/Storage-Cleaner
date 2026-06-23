package com.example.alldoccompose.domain.usecase

import com.example.alldoccompose.domain.repo.ThemeRepository
import kotlinx.coroutines.flow.Flow

class ThemeUseCase(private val themeRepository: ThemeRepository) {

    fun getDarkMode(): Flow<Boolean> = themeRepository.getDarkMode()

    suspend fun setDarkMode(isDarkMode: Boolean) {
        themeRepository.setDarkMode(isDarkMode)
    }
}
