package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models

import androidx.annotation.DrawableRes
import com.phone.cleaner.junk.remover.storage.boost.R

sealed interface HomeFeatureCardState {
    data class Loading(
        val type: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
    ) : HomeFeatureCardState

    data class Locked(
        val type: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
    ) : HomeFeatureCardState

    data class Retry(
        val type: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
    ) : HomeFeatureCardState

    data class Empty(
        val type: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
    ) : HomeFeatureCardState

    data class Ready(
        val sizeLabel: String,
        val itemCount: Int = 0,
        val thumbnailPath: String? = null,
        val iconRes: Int? = null,
    ) : HomeFeatureCardState
}

enum class HomeFeatureEmptyType(
    @param:DrawableRes val placeholderRes: Int,
    @param:DrawableRes val readyIconRes: Int? = null,
) {
    Photo(placeholderRes = R.drawable.place_image),
    Video(placeholderRes = R.drawable.place_video),
    Audio(placeholderRes = R.drawable.place_audio, readyIconRes = R.drawable.ic_audio),
    File(placeholderRes = R.drawable.place_file, readyIconRes = R.drawable.ic_files_sample),
    ;

    val usesThumbnail: Boolean get() = readyIconRes == null
}
