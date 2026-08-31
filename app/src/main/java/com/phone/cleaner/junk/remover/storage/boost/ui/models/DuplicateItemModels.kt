package com.phone.cleaner.junk.remover.storage.boost.ui.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryOptimizeStep
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute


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