package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models

import androidx.annotation.DrawableRes
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DAmberEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DRoseEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DSkyStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletEnd
import com.phone.cleaner.junk.remover.storage.boost.util.WhatsAppMediaType

@Immutable
data class WaMediaTypeStyle(
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:DrawableRes @get:DrawableRes val glyphRes: Int,
    @param:PluralsRes @get:PluralsRes val countRes: Int,
    val palette: Icon3DPalette,
    val accent: Color,
)

val WhatsAppMediaType.style: WaMediaTypeStyle
    get() = when (this) {
        WhatsAppMediaType.IMAGE -> WaMediaTypeStyle(
            titleRes = R.string.images,
            glyphRes = R.drawable.ic_wa_glyph_image,
            countRes = R.plurals.wa_image_count,
            palette = Icon3DPalette.Sky,
            accent = Icon3DSkyStart,
        )

        WhatsAppMediaType.VIDEO -> WaMediaTypeStyle(
            titleRes = R.string.video,
            glyphRes = R.drawable.ic_wa_glyph_video,
            countRes = R.plurals.wa_video_count,
            palette = Icon3DPalette.Rose,
            accent = Icon3DRoseEnd,
        )

        WhatsAppMediaType.AUDIO -> WaMediaTypeStyle(
            titleRes = R.string.audio,
            glyphRes = R.drawable.ic_wa_glyph_audio,
            countRes = R.plurals.wa_audio_count,
            palette = Icon3DPalette.Amber,
            accent = Icon3DAmberEnd,
        )

        WhatsAppMediaType.DOCUMENT -> WaMediaTypeStyle(
            titleRes = R.string.files,
            glyphRes = R.drawable.ic_wa_glyph_document,
            countRes = R.plurals.wa_document_count,
            palette = Icon3DPalette.Violet,
            accent = Icon3DVioletEnd,
        )
    }
