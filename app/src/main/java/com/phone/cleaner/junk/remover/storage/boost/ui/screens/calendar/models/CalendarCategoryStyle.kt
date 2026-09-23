package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

internal val CalendarJunkCategory.palette: Icon3DPalette
    get() = when (this) {
        CalendarJunkCategory.PAST -> Icon3DPalette.Sky
        CalendarJunkCategory.REPEATING -> Icon3DPalette.Violet
        CalendarJunkCategory.UNTITLED -> Icon3DPalette.Amber
    }

@get:DrawableRes
internal val CalendarJunkCategory.glyphRes: Int
    get() = when (this) {
        CalendarJunkCategory.PAST -> R.drawable.ic_file_old_clock
        CalendarJunkCategory.REPEATING -> R.drawable.ic_calendar_glyph_repeat
        CalendarJunkCategory.UNTITLED -> R.drawable.ic_calendar_glyph_untitled
    }

@get:StringRes
internal val CalendarJunkCategory.titleRes: Int
    get() = when (this) {
        CalendarJunkCategory.PAST -> R.string.calendar_category_past
        CalendarJunkCategory.REPEATING -> R.string.calendar_category_repeating
        CalendarJunkCategory.UNTITLED -> R.string.calendar_category_untitled
    }

@get:StringRes
internal val CalendarJunkCategory.descriptionRes: Int
    get() = when (this) {
        CalendarJunkCategory.PAST -> R.string.calendar_category_past_desc
        CalendarJunkCategory.REPEATING -> R.string.calendar_category_repeating_desc
        CalendarJunkCategory.UNTITLED -> R.string.calendar_category_untitled_desc
    }

@get:StringRes
internal val CalendarJunkCategory.legendRes: Int
    get() = when (this) {
        CalendarJunkCategory.PAST -> R.string.calendar_legend_past
        CalendarJunkCategory.REPEATING -> R.string.calendar_legend_repeating
        CalendarJunkCategory.UNTITLED -> R.string.calendar_legend_untitled
    }

@get:StringRes
internal val CalendarJunkCategory.reasonRes: Int
    get() = when (this) {
        CalendarJunkCategory.PAST -> R.string.calendar_reason_past
        CalendarJunkCategory.REPEATING -> R.string.calendar_reason_repeating
        CalendarJunkCategory.UNTITLED -> R.string.calendar_reason_untitled
    }
