package com.phone.cleaner.junk.remover.storage.boost.ui.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes

data class AccessHeroChip(
    @param:DrawableRes @get:DrawableRes val iconRes: Int,
    val palette: Icon3DPalette,
    @param:StringRes @get:StringRes val labelRes: Int,
)
