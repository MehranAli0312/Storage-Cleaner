package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneProblem
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette

data class FixMyPhoneProblemItem(
    val problem: FixMyPhoneProblem,
    @param:DrawableRes @get:DrawableRes val glyph: Int,
    val palette: Icon3DPalette,
    @param:StringRes @get:StringRes val title: Int,
    @param:StringRes @get:StringRes val subtitle: Int,
)

val fixMyPhoneProblemItems: List<FixMyPhoneProblemItem> = listOf(
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.FEELS_SLOW,
        glyph = R.drawable.ic_fix_glyph_slow,
        palette = Icon3DPalette.Sky,
        title = R.string.fix_problem_slow,
        subtitle = R.string.fix_problem_slow_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.BATTERY_DRAINS,
        glyph = R.drawable.ic_tool_glyph_battery_drain,
        palette = Icon3DPalette.Rose,
        title = R.string.fix_problem_battery,
        subtitle = R.string.fix_problem_battery_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.GETTING_HOT,
        glyph = R.drawable.ic_fix_glyph_hot,
        palette = Icon3DPalette.Coral,
        title = R.string.fix_problem_hot,
        subtitle = R.string.fix_problem_hot_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.SLOW_INTERNET,
        glyph = R.drawable.ic_fix_glyph_wifi,
        palette = Icon3DPalette.Ocean,
        title = R.string.fix_problem_internet,
        subtitle = R.string.fix_problem_internet_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.APP_KEEPS_CRASHING,
        glyph = R.drawable.ic_fix_glyph_crash,
        palette = Icon3DPalette.Violet,
        title = R.string.fix_problem_crash,
        subtitle = R.string.fix_problem_crash_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.APPS_OPEN_SLOWLY,
        glyph = R.drawable.ic_fix_glyph_launch,
        palette = Icon3DPalette.Indigo,
        title = R.string.fix_problem_launch,
        subtitle = R.string.fix_problem_launch_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.TOO_MUCH_MOBILE_DATA,
        glyph = R.drawable.ic_tool_glyph_data_usage,
        palette = Icon3DPalette.Teal,
        title = R.string.fix_problem_data,
        subtitle = R.string.fix_problem_data_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.TOO_MANY_NOTIFICATIONS,
        glyph = R.drawable.ic_tool_glyph_notification_stats,
        palette = Icon3DPalette.Amber,
        title = R.string.fix_problem_notifications,
        subtitle = R.string.fix_problem_notifications_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.SOMETHING_ELSE,
        glyph = R.drawable.ic_fix_glyph_other,
        palette = Icon3DPalette.Mint,
        title = R.string.fix_problem_other,
        subtitle = R.string.fix_problem_other_desc,
    ),
)

fun problemItemOf(problem: FixMyPhoneProblem): FixMyPhoneProblemItem =
    fixMyPhoneProblemItems.first { it.problem == problem }
