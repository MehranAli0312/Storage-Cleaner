package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models

import androidx.annotation.DrawableRes
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType

@Immutable
data class WaMediaTypeStyle(
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:DrawableRes @get:DrawableRes val glyphRes: Int,
    @param:PluralsRes @get:PluralsRes val countRes: Int,
    val palette: Icon3DPalette,
)

val WhatsAppMediaType.style: WaMediaTypeStyle
    get() = when (this) {
        WhatsAppMediaType.IMAGE -> WaMediaTypeStyle(
            titleRes = R.string.images,
            glyphRes = R.drawable.ic_wa_glyph_image,
            countRes = R.plurals.wa_image_count,
            palette = Icon3DPalette.Sky,
        )

        WhatsAppMediaType.VIDEO -> WaMediaTypeStyle(
            titleRes = R.string.video,
            glyphRes = R.drawable.ic_wa_glyph_video,
            countRes = R.plurals.wa_video_count,
            palette = Icon3DPalette.Rose,
        )

        WhatsAppMediaType.AUDIO -> WaMediaTypeStyle(
            titleRes = R.string.audio,
            glyphRes = R.drawable.ic_wa_glyph_audio,
            countRes = R.plurals.wa_audio_count,
            palette = Icon3DPalette.Amber,
        )
    }
