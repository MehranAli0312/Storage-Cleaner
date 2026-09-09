package com.phone.cleaner.junk.remover.storage.boost.ui.models

import androidx.annotation.DrawableRes
import com.phone.cleaner.junk.remover.storage.boost.R

data class WidgetItem(
    val id: String,
    @param:DrawableRes @get:DrawableRes val iconRes: Int,
    val titleRes: Int,
    val descriptionRes: Int,
    val actionRes: Int
)

val widgetItems = listOf(
    WidgetItem(
        id = "fix_phone",
        iconRes = R.drawable.fix_phone,
        titleRes = R.string.widget_phone_cleaner,
        descriptionRes = R.string.widget_phone_cleaner_desc,
        actionRes = R.string.clean,
    )
)
