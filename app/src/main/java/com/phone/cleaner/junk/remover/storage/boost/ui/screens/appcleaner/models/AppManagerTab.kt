package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models

import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R

enum class AppManagerTab(@param:StringRes @get:StringRes val labelRes: Int) {
    LARGEST(R.string.am_tab_largest),
    UNUSED(R.string.am_tab_unused),
    RECENT(R.string.am_tab_recent),
    NAME(R.string.am_tab_name),
}
