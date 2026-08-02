package com.example.alldoccompose.ui.vm

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.alldoccompose.domain.usecase.LanguageUseCase
import kotlinx.coroutines.launch
import java.util.Locale

class LanguageViewModel(private val languageUseCase: LanguageUseCase) : ViewModel() {

    var currentLanguageCode by mutableStateOf("")
    var isLanguageLoaded by mutableStateOf(false)

    init {
        getLanguageCode()
    }

    // Change the language and save to DataStore
    fun changeLanguage(languageCode: String) {
        currentLanguageCode = languageCode

        viewModelScope.launch {
            languageUseCase.setLanguageCode(languageCode)
        }
    }

    // Apply the language configuration to the app
    fun applyLanguage(context: Context, languageCode: String) {
        val locale = Locale(languageCode)
        Locale.setDefault(locale)

        val config = context.resources.configuration
        config.setLocale(locale)

        context.resources.updateConfiguration(config, context.resources.displayMetrics)
    }

    fun getLanguageCode() {
        viewModelScope.launch {
            languageUseCase.getLanguageCode().collect { savedLanguageCode ->
                currentLanguageCode = savedLanguageCode
                isLanguageLoaded = true
            }
        }
    }
}