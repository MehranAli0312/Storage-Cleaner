package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

internal enum class DuplicateCategory(
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:StringRes @get:StringRes val legendRes: Int,
    @param:DrawableRes @get:DrawableRes val glyphRes: Int,
    val palette: Icon3DPalette,
    val route: String,
) {
    PHOTOS(R.string.dup_photos, R.string.images, R.drawable.ic_wa_glyph_image, Icon3DPalette.Sky, NavRoute.DuplicatePhotoScreenRoute.route),
    VIDEOS(R.string.dup_videos, R.string.video, R.drawable.ic_wa_glyph_video, Icon3DPalette.Violet, NavRoute.DuplicateVideoScreenRoute.route),
    AUDIO(R.string.dup_audios, R.string.audio, R.drawable.ic_wa_glyph_audio, Icon3DPalette.Amber, NavRoute.DuplicateAudioScreenRoute.route),
    FILES(R.string.dup_files, R.string.files, R.drawable.ic_wa_glyph_document, Icon3DPalette.Teal, NavRoute.DuplicateFileScreenRoute.route),
}
