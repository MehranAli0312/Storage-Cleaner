package com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models

import androidx.annotation.DrawableRes
import com.phone.cleaner.junk.remover.storage.boost.R

sealed interface HomeFeatureCardState {
    data class Loading(
        val type: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
    ) : HomeFeatureCardState

    data class Empty(
        val type: HomeFeatureEmptyType = HomeFeatureEmptyType.Photo,
    ) : HomeFeatureCardState

    data class Ready(
        val sizeLabel: String,
        val thumbnailPath: String? = null,
        val iconRes: Int? = null,
    ) : HomeFeatureCardState
}

/**
 * The media kind a feature card represents. Each kind carries its own art so callers never have to
 * pass icons by hand:
 *  - [placeholderRes] is shown while scanning and when the section turns out to be empty.
 *  - [readyIconRes] is shown once data exists but the kind has no meaningful thumbnail
 *    (audio and files); photo and video use the first real file's thumbnail instead.
 */
enum class HomeFeatureEmptyType(
    @param:DrawableRes val placeholderRes: Int,
    @param:DrawableRes val readyIconRes: Int? = null,
) {
    Photo(placeholderRes = R.drawable.place_image),
    Video(placeholderRes = R.drawable.place_video),
    Audio(placeholderRes = R.drawable.place_audio, readyIconRes = R.drawable.ic_audio),
    File(placeholderRes = R.drawable.place_file, readyIconRes = R.drawable.ic_files_sample),
    ;

    /** Photo and video show the actual file; the other kinds show [readyIconRes]. */
    val usesThumbnail: Boolean get() = readyIconRes == null
}
