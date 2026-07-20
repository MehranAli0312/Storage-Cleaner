package com.example.alldoccompose.ui.models

import androidx.annotation.DrawableRes
import com.example.alldoccompose.R
import java.util.Locale

data class Language(
    val code: String,
    val name: String,
    @param:DrawableRes @get:DrawableRes val flag: Int,
    val selection: Boolean = false
)

private const val DEFAULT_LANGUAGE_CODE = "en"

val allLanguages = listOf(
    Language("en", "English", R.drawable.flag_uk),
    Language("es", "Spanish", R.drawable.flag_spain),
    Language("fr", "French", R.drawable.flag_france),
    Language("ja", "Japanese", R.drawable.flag_japan),
    Language("ko", "Korean", R.drawable.flag_korea),
    Language("zh", "Chinese", R.drawable.flag_korea),
    Language("hi", "Hindi", R.drawable.flag_india),
    Language("de", "German", R.drawable.flag_germany),
    Language("ar", "Arabic", R.drawable.flag_saudi),
    Language("it", "Italian", R.drawable.flag_italy),
    Language("ru", "Russian", R.drawable.flag_russia),
    Language("vi", "Vietnamese", R.drawable.flag_vietname),
    Language("tr", "Turkish", R.drawable.flag_turkey),
)

/** System language if supported, otherwise English. */
fun resolveDefaultLanguageCode(locale: Locale = Locale.getDefault()): String {
    val languageCode = locale.language.lowercase(Locale.ROOT)
    return allLanguages.find { it.code.equals(languageCode, ignoreCase = true) }?.code
        ?: DEFAULT_LANGUAGE_CODE
}

fun languagesWithSelectedFirst(selectedCode: String): List<Language> {
    return allLanguages.sortedBy { language ->
        if (language.code.equals(selectedCode, ignoreCase = true)) 0 else 1
    }
}