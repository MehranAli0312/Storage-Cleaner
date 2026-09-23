package com.phone.cleaner.junk.remover.storage.boost.ui.models

import androidx.compose.runtime.Immutable

@Immutable
data class AppPeekStat(
    val label: String,
    val value: String,
    val caption: String? = null,
)
