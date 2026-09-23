package com.phone.cleaner.junk.remover.storage.boost.ui.models

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class AppPeekAction(
    @param:DrawableRes @get:DrawableRes val iconRes: Int,
    val tint: Color,
    val label: String,
    val onClick: () -> Unit,
    val labelColor: Color? = null,
    val trailing: String? = null,
)
