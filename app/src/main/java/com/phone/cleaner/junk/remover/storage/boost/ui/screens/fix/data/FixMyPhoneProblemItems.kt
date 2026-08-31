package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneProblem

/** One entry on the problem picker: what the user would say, not what the app would call it. */
data class FixMyPhoneProblemItem(
    val problem: FixMyPhoneProblem,
    @param:DrawableRes @get:DrawableRes val icon: Int,
    @param:StringRes @get:StringRes val title: Int,
    @param:StringRes @get:StringRes val subtitle: Int,
)

/**
 * The picker, in the order the complaints are most often made.
 *
 * "Something else" stays last on purpose: it is the catch-all, and a broad sweep of the
 * device is a worse answer than a named problem whenever one of them fits.
 */
val fixMyPhoneProblemItems: List<FixMyPhoneProblemItem> = listOf(
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.FEELS_SLOW,
        icon = R.drawable.ic_rocket,
        title = R.string.fix_problem_slow,
        subtitle = R.string.fix_problem_slow_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.BATTERY_DRAINS,
        icon = R.drawable.battery_manager,
        title = R.string.fix_problem_battery,
        subtitle = R.string.fix_problem_battery_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.GETTING_HOT,
        icon = R.drawable.ic_battery_temp,
        title = R.string.fix_problem_hot,
        subtitle = R.string.fix_problem_hot_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.SLOW_INTERNET,
        icon = R.drawable.internet_speed_test_icon,
        title = R.string.fix_problem_internet,
        subtitle = R.string.fix_problem_internet_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.APP_KEEPS_CRASHING,
        icon = R.drawable.app_cleaner_feature,
        title = R.string.fix_problem_crash,
        subtitle = R.string.fix_problem_crash_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.APPS_OPEN_SLOWLY,
        icon = R.drawable.process_manager_feature,
        title = R.string.fix_problem_launch,
        subtitle = R.string.fix_problem_launch_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.TOO_MUCH_MOBILE_DATA,
        icon = R.drawable.data_usage,
        title = R.string.fix_problem_data,
        subtitle = R.string.fix_problem_data_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.TOO_MANY_NOTIFICATIONS,
        icon = R.drawable.ic_permission_bell,
        title = R.string.fix_problem_notifications,
        subtitle = R.string.fix_problem_notifications_desc,
    ),
    FixMyPhoneProblemItem(
        problem = FixMyPhoneProblem.SOMETHING_ELSE,
        icon = R.drawable.phone_cleaner,
        title = R.string.fix_problem_other,
        subtitle = R.string.fix_problem_other_desc,
    ),
)

/** The picker entry for [problem], used to title the result screen with the user's own words. */
fun problemItemOf(problem: FixMyPhoneProblem): FixMyPhoneProblemItem =
    fixMyPhoneProblemItems.first { it.problem == problem }
