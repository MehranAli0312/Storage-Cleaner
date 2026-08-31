package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.ThemeUseCase
import kotlinx.coroutines.launch

class ThemeViewModel(private val themeUseCase: ThemeUseCase) : ViewModel() {

    var isDarkTheme by mutableStateOf(true)
        private set

    private var isLoaded = false

    fun loadTheme() {
        if (isLoaded) return
        isLoaded = true
        viewModelScope.launch {
            themeUseCase.getDarkMode().collect { isDark ->
                isDarkTheme = isDark
            }
        }
    }

    fun updateDarkTheme(isDark: Boolean) {
        if (isDarkTheme == isDark) return
        isDarkTheme = isDark
        viewModelScope.launch {
            themeUseCase.setDarkMode(isDark)
        }
    }
}
