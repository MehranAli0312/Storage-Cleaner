package com.phone.cleaner.junk.remover.storage.boost.ui.models

import androidx.annotation.DrawableRes
import com.phone.cleaner.junk.remover.storage.boost.R
import java.util.Locale

data class LanguageItem(
    val name: String,
    val searchLabel: String,
    val code: String,
    @param:DrawableRes @get:DrawableRes val flag: Int,
    val selection: Boolean = false
)

private const val DEFAULT_LANGUAGE_CODE = "en"

val allLanguageItems = listOf(
    LanguageItem("English", "English", "en", R.drawable.ic_lang_english),
    LanguageItem("العربية", "Alearabia / Arabic", "ar", R.drawable.ic_lang_arabic),
    LanguageItem(
        "中国人",
        "Zhōngguó rén / Zhōngguórén / Zhongguo ren / Zhongguoren / chongguo ren / chongguoren / Jiǎntǐ zhōngwén / Jiǎntǐzhōngwén / Jianti zhongwen / Jiantizhongwen / Jianti chongwen / Jiantichongwen / Jianti chongwan / Jiantichongwan / Chinese Simplified",
        "zh-CN",
        R.drawable.ic_lang_chinese_s
    ),
    LanguageItem(
        "Français",
        "Français / Hucais / Huceiz / Huce / Huce / French",
        "fr",
        R.drawable.ic_lang_french
    ),
    LanguageItem(
        "Dansk",
        "Danish / ˈdāniSH / dāniSH / ˈdaniSH / daniSH",
        "da",
        R.drawable.ic_lang_danish
    ),
    LanguageItem("Deutsch", "German", "de", R.drawable.ic_lang_german),
    LanguageItem("हिंदी", "Hindi", "hi", R.drawable.ic_lang_hindi),
    LanguageItem(
        "Indonesia",
        "Bahasa Indonesia / Bahasaindonesia / Indonesian",
        "in",
        R.drawable.ic_lang_indonesian
    ),
    LanguageItem("Italiana", "Italian", "it", R.drawable.ic_lang_italian),
    LanguageItem("日本語", "Nihongo / Japanese", "ja", R.drawable.ic_lang_japanese),
    LanguageItem(
        "한국인",
        "hangug-in / hangug in / hangugin / Korean",
        "ko",
        R.drawable.ic_lang_korean
    ),
    LanguageItem("Nederlands", "Dutch", "nl", R.drawable.ic_lang_dutch),
    LanguageItem("ελληνικά", "elliniká / ellinika / Greek", "el", R.drawable.ic_lang_greek),
    LanguageItem("Polski", "Polish", "pl", R.drawable.ic_lang_polish),
    LanguageItem(
        "Português",
        "Portugesh / Portuguese",
        "pt",
        R.drawable.ic_lang_portuguese
    ),
    LanguageItem("Русский", "Russkiy / Russian", "ru", R.drawable.ic_lang_russian),
    LanguageItem(
        "Española",
        "Espaniol / Espaniola / Spanish",
        "es",
        R.drawable.ic_lang_spanish
    ),
    LanguageItem("Svenska", "Swedish", "sv", R.drawable.ic_lang_swedish),
    LanguageItem("ไทย", "Thịy / Thiy / Thai", "th", R.drawable.ic_lang_thai),
    LanguageItem("Türkçe", "Turkce / Turkche / Turkish", "tr", R.drawable.ic_lang_turkish),
    LanguageItem(
        "українська",
        "Ukrainianska / Ukraininska / Ukrainian",
        "uk",
        R.drawable.ic_lang_ukrainian
    ),
    LanguageItem(
        "Tiếng Việt",
        "Tieng Viet / Tiengviet / Vietnamese",
        "vi",
        R.drawable.ic_lang_vietnamese
    )
)

/** System language if supported, otherwise English. */
fun resolveDefaultLanguageCode(locale: Locale = Locale.getDefault()): String {
    val languageCode = locale.language.lowercase(Locale.ROOT)
    return allLanguageItems.find { it.code.equals(languageCode, ignoreCase = true) }?.code
        ?: DEFAULT_LANGUAGE_CODE
}

fun languagesWithSelectedFirst(selectedCode: String): List<LanguageItem> {
    return allLanguageItems.sortedBy { language ->
        if (language.code.equals(selectedCode, ignoreCase = true)) 0 else 1
    }
}