package com.example.alldoccompose.ui.models

import androidx.annotation.DrawableRes
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.graph.NavRoute

data class CleanerSuccessItem(
    val id: String,
    @param:DrawableRes @get:DrawableRes val iconRes: Int,
    val titleRes: Int,
    val descriptionRes: Int,
    val actionRes: Int,
    val route: String = "",
)

val cleanerSuccessItems = listOf(
    CleanerSuccessItem(
        id = "phone_cleaner",
        iconRes = R.drawable.ai_cleaner_feature,
        titleRes = R.string.ai_cleaner,
        descriptionRes = R.string.ai_cleaner_desc,
        actionRes = R.string.clean,
        route = NavRoute.AiCleanerScreenRoute.route

    ),
    CleanerSuccessItem(
        id = "remove_duplicate",
        iconRes = R.drawable.app_cleaner_feature,
        titleRes = R.string.app_cleaner,
        descriptionRes = R.string.app_cleaner_desc,
        actionRes = R.string.go,
        route = NavRoute.AppCleanerScreenRoute.route
    ),
)
