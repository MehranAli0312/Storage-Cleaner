package com.example.alldoccompose.ui.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.graph.NavRoute

data class FeatureCardModel(
    @param:DrawableRes @get:DrawableRes val icon: Int,
    @param:StringRes @get:StringRes val title: Int,
    @param:StringRes @get:StringRes val subtitle: Int = R.string.storage_of_percentage,
    val route: String = "",
)

val featureCardList = listOf(
    FeatureCardModel(
        icon = R.drawable.ai_cleaner_feature,
        title = R.string.ai_cleaner,
        route = NavRoute.AiCleanerScreenRoute.route
    ),
    FeatureCardModel(
        icon = R.drawable.wa_cleaner_feature,
        title = R.string.wa_cleaner,
        route = NavRoute.WACleanerScreenRoute.route
    ),
    FeatureCardModel(
        icon = R.drawable.file_cleaner_feature,
        title = R.string.file_cleaner,
        route = NavRoute.FileCleanerScreenRoute.route
    ),
    FeatureCardModel(
        icon = R.drawable.app_cleaner_feature,
        title = R.string.app_cleaner,
        route = NavRoute.AppCleanerScreenRoute.route
    ),
    FeatureCardModel(
        icon = R.drawable.remove_duplicate,
        title = R.string.tool_remove_duplicate,
        route = NavRoute.RemoveDuplicateScreenRoute.route
    ),
    FeatureCardModel(
        icon = R.drawable.battery_manager,
        title = R.string.tool_battery_manager,
        route = NavRoute.BatteryManagerScreenRoute.route
    ),
    FeatureCardModel(
        icon = R.drawable.internet_speed_test_icon,
        title = R.string.tool_internet_speed,
        route = NavRoute.InternetSpeedGoScreenRoute.route
    ),
    FeatureCardModel(
        icon = R.drawable.media_compressor,
        title = R.string.tool_photo_compressor,
        route = NavRoute.PhotoCompressScreenRoute.route
    ),
)

