package com.phone.cleaner.junk.remover.storage.boost.ui.models

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class AppPeekBadge(
    val text: String,
    val background: Color,
    val content: Color,
)
