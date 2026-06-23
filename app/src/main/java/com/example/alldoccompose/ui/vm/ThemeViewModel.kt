package com.example.alldoccompose.ui.vm

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.usecase.ThemeUseCase
import kotlinx.coroutines.launch

class ThemeViewModel(private val themeUseCase: ThemeUseCase) : ViewModel() {

    var isDarkTheme by mutableStateOf(false)
        private set

    fun loadTheme() {
        viewModelScope.launch {
            themeUseCase.getDarkMode().collect { isDark ->
                isDarkTheme = isDark
            }
        }
    }

    fun updateDarkTheme(isDark: Boolean) {
        isDarkTheme = isDark
        viewModelScope.launch {
            themeUseCase.setDarkMode(isDark)
        }
    }
}
