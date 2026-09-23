package com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Green
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DIndigoEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DRoseEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DSkyEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletEnd
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Orange
import com.phone.cleaner.junk.remover.storage.boost.util.DocumentType

@Immutable
data class FileTypeStyle(
    @param:StringRes @get:StringRes val titleRes: Int,
    @param:DrawableRes @get:DrawableRes val glyphRes: Int,
    val palette: Icon3DPalette,
    val accent: Color,
)

val DocumentType.style: FileTypeStyle
    get() = when (this) {
        DocumentType.PDF -> FileTypeStyle(
            titleRes = R.string.filter_pdf,
            glyphRes = R.drawable.ic_file_glyph_pdf,
            palette = Icon3DPalette.Rose,
            accent = Icon3DRoseEnd,
        )

        DocumentType.WORD -> FileTypeStyle(
            titleRes = R.string.filter_word,
            glyphRes = R.drawable.ic_file_glyph_word,
            palette = Icon3DPalette.Sky,
            accent = Icon3DSkyEnd,
        )

        DocumentType.EXCEL -> FileTypeStyle(
            titleRes = R.string.filter_excel,
            glyphRes = R.drawable.ic_file_glyph_excel,
            palette = Icon3DPalette.Mint,
            accent = Green,
        )

        DocumentType.POWERPOINT -> FileTypeStyle(
            titleRes = R.string.filter_ppt,
            glyphRes = R.drawable.ic_file_glyph_slides,
            palette = Icon3DPalette.Coral,
            accent = Orange,
        )

        DocumentType.TEXT -> FileTypeStyle(
            titleRes = R.string.filter_text,
            glyphRes = R.drawable.ic_file_glyph_text,
            palette = Icon3DPalette.Indigo,
            accent = Icon3DIndigoEnd,
        )

        DocumentType.HTML -> FileTypeStyle(
            titleRes = R.string.filter_html,
            glyphRes = R.drawable.ic_file_glyph_web,
            palette = Icon3DPalette.Violet,
            accent = Icon3DVioletEnd,
        )
    }

val FileManagerSection.style: FileTypeStyle
    get() = documentType?.style ?: when (this) {
        FileManagerSection.OLD -> FileTypeStyle(
            titleRes = R.string.fm_old_files,
            glyphRes = R.drawable.ic_tool_glyph_file_cleaner,
            palette = Icon3DPalette.Amber,
            accent = Orange,
        )

        else -> FileTypeStyle(
            titleRes = R.string.filter_all_files,
            glyphRes = R.drawable.ic_tool_glyph_file_cleaner,
            palette = Icon3DPalette.Sky,
            accent = Icon3DSkyEnd,
        )
    }
