package com.example.alldoccompose.ui.models

import androidx.annotation.DrawableRes
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.graph.NavRoute

data class CleanerSuccessItem(
    @param:DrawableRes @get:DrawableRes val iconRes: Int,
    val titleRes: Int,
    val descriptionRes: Int,
    val actionRes: Int,
    val route: String = "",
)

val successItems = listOf(
    CleanerSuccessItem(
        iconRes = R.drawable.ai_cleaner_feature,
        titleRes = R.string.ai_cleaner,
        descriptionRes = R.string.ai_cleaner_desc,
        actionRes = R.string.clean,
        route = NavRoute.AiCleanerScreenRoute.route

    ),
    CleanerSuccessItem(
        iconRes = R.drawable.wa_cleaner_feature,
        titleRes = R.string.wa_cleaner,
        descriptionRes = R.string.wa_cleaner_desc,
        actionRes = R.string.clean,
        route = NavRoute.WACleanerScreenRoute.route
    ),
    CleanerSuccessItem(
        iconRes = R.drawable.file_cleaner_feature,
        titleRes = R.string.file_cleaner,
        descriptionRes = R.string.file_cleaner_desc,
        actionRes = R.string.clean,
        route = NavRoute.FileCleanerScreenRoute.route
    ),
    CleanerSuccessItem(
        iconRes = R.drawable.app_cleaner_feature,
        titleRes = R.string.app_cleaner,
        descriptionRes = R.string.app_cleaner_desc,
        actionRes = R.string.go,
        route = NavRoute.AppCleanerScreenRoute.route
    ),
)
