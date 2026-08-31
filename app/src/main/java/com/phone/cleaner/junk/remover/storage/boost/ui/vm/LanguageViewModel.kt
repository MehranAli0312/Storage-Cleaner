package com.phone.cleaner.junk.remover.storage.boost.ui.vm

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.phone.cleaner.junk.remover.storage.boost.domain.usecase.LanguageUseCase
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
        // forLanguageTag handles region tags such as "zh-CN"; Locale(String) would treat the
        // whole tag as a language code and fail to match values-zh-rCN.
        val locale = Locale.forLanguageTag(languageCode)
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