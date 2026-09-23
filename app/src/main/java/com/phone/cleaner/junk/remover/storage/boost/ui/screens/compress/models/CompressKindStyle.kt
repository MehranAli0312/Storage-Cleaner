package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.models

import androidx.annotation.DrawableRes
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

@Immutable
data class CompressKindStyle(
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:DrawableRes @get:DrawableRes val glyphRes: Int,
    @param:PluralsRes @get:PluralsRes val countRes: Int,
    @param:StringRes @get:StringRes val pickRes: Int,
    @param:StringRes @get:StringRes val pickHintRes: Int,
    @param:StringRes @get:StringRes val savingsChipRes: Int,
    @param:StringRes @get:StringRes val emptyRes: Int,
    @param:DrawableRes @get:DrawableRes val placeholderRes: Int,
    val palette: Icon3DPalette,
)

val CompressDashboardKind.style: CompressKindStyle
    get() = when (this) {
        CompressDashboardKind.Videos -> CompressKindStyle(
            titleRes = R.string.video_compressor,
            glyphRes = R.drawable.ic_wa_glyph_video,
            countRes = R.plurals.wa_video_count,
            pickRes = R.string.compress_pick_video,
            pickHintRes = R.string.compress_pick_video_hint,
            savingsChipRes = R.string.compress_chip_videos,
            emptyRes = R.string.no_videos_found,
            placeholderRes = R.drawable.place_video,
            palette = Icon3DPalette.Rose,
        )

        CompressDashboardKind.Photos -> CompressKindStyle(
            titleRes = R.string.photo_compressor,
            glyphRes = R.drawable.ic_wa_glyph_image,
            countRes = R.plurals.wa_image_count,
            pickRes = R.string.compress_pick_photo,
            pickHintRes = R.string.compress_pick_photo_hint,
            savingsChipRes = R.string.compress_chip_photos,
            emptyRes = R.string.compress_empty_photos,
            placeholderRes = R.drawable.place_image,
            palette = Icon3DPalette.Sky,
        )
    }
