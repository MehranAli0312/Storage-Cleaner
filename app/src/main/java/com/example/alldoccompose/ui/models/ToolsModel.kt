package com.example.alldoccompose.ui.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.BatteryOptimizeStep
import com.example.alldoccompose.ui.graph.NavRoute

data class ToolItem(
    @param:DrawableRes @get:DrawableRes val icon: Int,
    @param:StringRes @get:StringRes val label: Int,
    val route: String = "",
)

val toolItems = listOf(
    ToolItem(
        R.drawable.remove_duplicate,
        R.string.tool_remove_duplicate,
        NavRoute.RemoveDuplicateScreenRoute.route
    ),
    ToolItem(
        R.drawable.battery_manager,
        R.string.tool_battery_manager,
        NavRoute.BatteryManagerScreenRoute.route
    ),
    ToolItem(
        R.drawable.internet_speed_test_icon,
        R.string.tool_internet_speed,
        NavRoute.InternetSpeedGoScreenRoute.route
    ),
    ToolItem(R.drawable.media_compressor, R.string.tool_photo_compressor),
    ToolItem(R.drawable.duplicate_contact, R.string.tool_duplicate_contact),
    ToolItem(R.drawable.calendar_cleaner, R.string.tool_calendar_cleaner),
)


data class DuplicateItem(
    @param:DrawableRes @get:DrawableRes val icon: Int,
    @param:StringRes @get:StringRes val title: Int,
    @param:StringRes @get:StringRes val subtitle: Int,
    val route: String = "",
)

val duplicateItems = listOf(
    DuplicateItem(
        icon = R.drawable.ic_duplicate_photos,
        title = R.string.dup_photos,
        subtitle = R.string.dup_photos_desc,
        route = NavRoute.DuplicatePhotoScreenRoute.route,
    ),
    DuplicateItem(
        icon = R.drawable.ic_duplicate_videos,
        title = R.string.dup_videos,
        subtitle = R.string.dup_videos_desc,
        route = NavRoute.DuplicateVideoScreenRoute.route,
    ),
    DuplicateItem(
        icon = R.drawable.ic_duplicate_audios,
        title = R.string.dup_audios,
        subtitle = R.string.dup_audios_desc,
        route = NavRoute.DuplicateAudioScreenRoute.route,
    ),
    DuplicateItem(
        icon = R.drawable.ic_duplicate_files,
        title = R.string.dup_files,
        subtitle = R.string.dup_files_desc,
        route = NavRoute.DuplicateFileScreenRoute.route,
    ),
)

val batteryManagerItems = BatteryOptimizeStep.ordered.map { step ->
    DuplicateItem(
        icon = step.iconRes,
        title = step.titleRes,
        subtitle = step.subtitleRes,
    )
}