package com.example.alldoccompose.ui.models

import androidx.annotation.DrawableRes
import com.example.alldoccompose.R

data class WidgetItem(
    val id: String,
    @param:DrawableRes @get:DrawableRes val iconRes: Int,
    val titleRes: Int,
    val descriptionRes: Int,
    val actionRes: Int,
    val actionSize: String,
    val iconBackgroundColor: Long? = null,
)

val widgetItems = listOf(
    WidgetItem(
        id = "phone_cleaner",
        iconRes = R.drawable.phone_cleaner,
        titleRes = R.string.widget_phone_cleaner,
        descriptionRes = R.string.widget_phone_cleaner_desc,
        actionRes = R.string.widget_clean_size,
        actionSize = "1.8 GB",
    ),
    WidgetItem(
        id = "remove_duplicate",
        iconRes = R.drawable.remove_duplicate,
        titleRes = R.string.widget_remove_duplicate,
        descriptionRes = R.string.widget_remove_duplicate_desc,
        actionRes = R.string.widget_remove_size,
        actionSize = "2.3 GB",
    ),
    WidgetItem(
        id = "media_compressor",
        iconRes = R.drawable.media_compressor,
        titleRes = R.string.widget_media_compressor,
        descriptionRes = R.string.widget_media_compressor_desc,
        actionRes = R.string.widget_save_size,
        actionSize = "1.2 GB",
    ),
)
