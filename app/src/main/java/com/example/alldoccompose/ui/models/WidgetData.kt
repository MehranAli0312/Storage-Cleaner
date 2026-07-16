package com.example.alldoccompose.ui.models

import androidx.annotation.DrawableRes
import com.example.alldoccompose.R

data class WidgetItem(
    val id: String,
    @param:DrawableRes @get:DrawableRes val iconRes: Int,
    val titleRes: Int,
    val descriptionRes: Int,
    val actionRes: Int
)

val widgetItems = listOf(
    WidgetItem(
        id = "phone_cleaner",
        iconRes = R.drawable.phone_cleaner,
        titleRes = R.string.widget_phone_cleaner,
        descriptionRes = R.string.widget_phone_cleaner_desc,
        actionRes = R.string.clean,
    )
)
