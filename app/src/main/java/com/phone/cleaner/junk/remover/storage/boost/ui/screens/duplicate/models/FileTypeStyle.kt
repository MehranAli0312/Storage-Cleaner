package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

@Immutable
data class FileTypeStyle(
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:DrawableRes @get:DrawableRes val glyphRes: Int,
    val palette: Icon3DPalette,
    val accent: Color,
)
