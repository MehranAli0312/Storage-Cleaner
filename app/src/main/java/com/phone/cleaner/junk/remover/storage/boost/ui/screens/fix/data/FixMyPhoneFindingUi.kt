package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneConfidence
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneFinding
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneFindingId
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.formatUsageDuration
import java.util.concurrent.TimeUnit

/**
 * How each finding is put into words.
 *
 * The rules produce an id and the numbers behind it; the phrasing lives here, so a rule can
 * never accidentally state more than it measured. Wording follows the confidence: a
 * [FixMyPhoneConfidence.HIGH] finding says what is wrong, a [FixMyPhoneConfidence.POSSIBLE]
 * one says what it could be, and an [FixMyPhoneConfidence.INFO] one says what we cannot know.
 */
@Composable
fun FixMyPhoneFinding.titleText(): String = when (id) {
    FixMyPhoneFindingId.LOW_STORAGE -> stringResource(R.string.fix_finding_low_storage)
    FixMyPhoneFindingId.STORAGE_FILLING_UP -> stringResource(R.string.fix_finding_storage_tight)
    FixMyPhoneFindingId.HIGH_BATTERY_TEMPERATURE -> stringResource(R.string.fix_finding_hot)
    FixMyPhoneFindingId.WARM_WHILE_CHARGING -> stringResource(R.string.fix_finding_warm_charging)
    FixMyPhoneFindingId.MANY_RUNNING_APPS -> stringResource(R.string.fix_finding_running_apps)
    FixMyPhoneFindingId.HIGH_CPU_LOAD -> stringResource(R.string.fix_finding_cpu_busy)
    FixMyPhoneFindingId.CPU_LOAD_UNAVAILABLE -> stringResource(R.string.fix_finding_cpu_unknown)
    FixMyPhoneFindingId.HIGH_BRIGHTNESS -> stringResource(R.string.fix_finding_brightness)
    FixMyPhoneFindingId.LONG_SCREEN_TIMEOUT -> stringResource(R.string.fix_finding_timeout)
    FixMyPhoneFindingId.HEAVY_SCREEN_TIME_APP ->
        stringResource(R.string.fix_finding_screen_time_app, appName())

    FixMyPhoneFindingId.UNUSED_APPS -> stringResource(R.string.fix_finding_unused_apps)
    FixMyPhoneFindingId.NO_INTERNET -> stringResource(R.string.fix_finding_no_internet)
    FixMyPhoneFindingId.SLOW_WIFI_LINK -> stringResource(R.string.fix_finding_slow_wifi)
    FixMyPhoneFindingId.ON_MOBILE_DATA -> stringResource(R.string.fix_finding_on_mobile)
    FixMyPhoneFindingId.HIGH_MOBILE_DATA -> stringResource(R.string.fix_finding_mobile_total)
    FixMyPhoneFindingId.DATA_HEAVY_APP ->
        stringResource(R.string.fix_finding_data_app, appName())

    FixMyPhoneFindingId.MANY_NOTIFICATIONS -> stringResource(R.string.fix_finding_notifications)
    FixMyPhoneFindingId.NOISY_APP -> stringResource(R.string.fix_finding_noisy_app, appName())
    FixMyPhoneFindingId.CRASHES_NOT_MEASURABLE -> stringResource(R.string.fix_finding_crash)
    FixMyPhoneFindingId.LAUNCH_TIME_NOT_MEASURABLE -> stringResource(R.string.fix_finding_launch)
    FixMyPhoneFindingId.USAGE_ACCESS_MISSING -> stringResource(R.string.fix_finding_usage_access)
    FixMyPhoneFindingId.NOTIFICATION_ACCESS_MISSING ->
        stringResource(R.string.fix_finding_notification_access)

    FixMyPhoneFindingId.NOTHING_MEASURED -> stringResource(R.string.fix_finding_nothing)
}

/** The answer to "why am I seeing this?" — what was read, and how far it can be trusted. */
@Composable
fun FixMyPhoneFinding.whyText(): String = when (id) {
    FixMyPhoneFindingId.LOW_STORAGE -> stringResource(R.string.fix_why_low_storage)
    FixMyPhoneFindingId.STORAGE_FILLING_UP -> stringResource(R.string.fix_why_storage_tight)
    FixMyPhoneFindingId.HIGH_BATTERY_TEMPERATURE -> stringResource(R.string.fix_why_hot)
    FixMyPhoneFindingId.WARM_WHILE_CHARGING -> stringResource(R.string.fix_why_warm_charging)
    FixMyPhoneFindingId.MANY_RUNNING_APPS -> stringResource(R.string.fix_why_running_apps)
    FixMyPhoneFindingId.HIGH_CPU_LOAD -> stringResource(R.string.fix_why_cpu_busy)
    FixMyPhoneFindingId.CPU_LOAD_UNAVAILABLE -> stringResource(R.string.fix_why_cpu_unknown)
    FixMyPhoneFindingId.HIGH_BRIGHTNESS -> stringResource(R.string.fix_why_brightness)
    FixMyPhoneFindingId.LONG_SCREEN_TIMEOUT -> stringResource(R.string.fix_why_timeout)
    FixMyPhoneFindingId.HEAVY_SCREEN_TIME_APP -> stringResource(R.string.fix_why_screen_time_app)
    FixMyPhoneFindingId.UNUSED_APPS -> stringResource(R.string.fix_why_unused_apps)
    FixMyPhoneFindingId.NO_INTERNET -> stringResource(R.string.fix_why_no_internet)
    FixMyPhoneFindingId.SLOW_WIFI_LINK -> stringResource(R.string.fix_why_slow_wifi)
    FixMyPhoneFindingId.ON_MOBILE_DATA -> stringResource(R.string.fix_why_on_mobile)
    FixMyPhoneFindingId.HIGH_MOBILE_DATA -> stringResource(R.string.fix_why_mobile_total)
    FixMyPhoneFindingId.DATA_HEAVY_APP -> stringResource(R.string.fix_why_data_app)
    FixMyPhoneFindingId.MANY_NOTIFICATIONS -> stringResource(R.string.fix_why_notifications)
    FixMyPhoneFindingId.NOISY_APP -> stringResource(R.string.fix_why_noisy_app)
    FixMyPhoneFindingId.CRASHES_NOT_MEASURABLE -> stringResource(R.string.fix_why_crash)
    FixMyPhoneFindingId.LAUNCH_TIME_NOT_MEASURABLE -> stringResource(R.string.fix_why_launch)
    FixMyPhoneFindingId.USAGE_ACCESS_MISSING -> stringResource(R.string.fix_why_usage_access)
    FixMyPhoneFindingId.NOTIFICATION_ACCESS_MISSING ->
        stringResource(R.string.fix_why_notification_access)

    FixMyPhoneFindingId.NOTHING_MEASURED -> stringResource(R.string.fix_why_nothing)
}

/**
 * The measurement itself, shown beside the finding.
 *
 * Null whenever the rule fired without a figure to show — an explanation or a missing
 * permission — so the card simply carries no number rather than a dash pretending to be one.
 */
@Composable
fun FixMyPhoneFinding.detailText(): String? = when (id) {
    FixMyPhoneFindingId.LOW_STORAGE,
    FixMyPhoneFindingId.STORAGE_FILLING_UP,
    -> {
        val free = bytes?.formatStorageSize()
        val share = percent
        when {
            free != null && share != null ->
                stringResource(R.string.fix_detail_storage, free, share)

            free != null -> stringResource(R.string.fix_detail_storage_only, free)
            else -> null
        }
    }

    FixMyPhoneFindingId.HIGH_BATTERY_TEMPERATURE,
    FixMyPhoneFindingId.WARM_WHILE_CHARGING,
    -> celsius?.let { stringResource(R.string.fix_detail_temperature, String.format("%.1f", it)) }

    FixMyPhoneFindingId.MANY_RUNNING_APPS ->
        count?.let { stringResource(R.string.fix_detail_running_apps, it) }

    FixMyPhoneFindingId.HIGH_CPU_LOAD ->
        percent?.let { stringResource(R.string.fix_detail_cpu, it) }

    FixMyPhoneFindingId.HIGH_BRIGHTNESS ->
        percent?.let { stringResource(R.string.fix_detail_brightness, it) }

    FixMyPhoneFindingId.LONG_SCREEN_TIMEOUT -> durationMs?.let {
        stringResource(R.string.fix_detail_timeout, TimeUnit.MILLISECONDS.toMinutes(it).toInt())
    }

    FixMyPhoneFindingId.HEAVY_SCREEN_TIME_APP ->
        durationMs?.let { stringResource(R.string.fix_detail_screen_time, it.formatUsageDuration()) }

    FixMyPhoneFindingId.UNUSED_APPS ->
        count?.let { stringResource(R.string.fix_detail_unused_apps, it) }

    FixMyPhoneFindingId.SLOW_WIFI_LINK ->
        count?.let { stringResource(R.string.fix_detail_link_speed, it) }

    FixMyPhoneFindingId.HIGH_MOBILE_DATA ->
        bytes?.let { stringResource(R.string.fix_detail_mobile_total, it.formatStorageSize()) }

    FixMyPhoneFindingId.DATA_HEAVY_APP -> {
        val used = bytes?.formatStorageSize()
        val share = percent
        if (used != null && share != null) {
            stringResource(R.string.fix_detail_data_app, used, share)
        } else {
            used
        }
    }

    FixMyPhoneFindingId.MANY_NOTIFICATIONS ->
        count?.let { stringResource(R.string.fix_detail_notifications, it) }

    FixMyPhoneFindingId.NOISY_APP -> {
        val appCount = count
        val share = percent
        if (appCount != null && share != null) {
            stringResource(R.string.fix_detail_noisy_app, appCount, share)
        } else {
            null
        }
    }

    else -> null
}

/** Label for how far the finding goes beyond what was measured. */
@Composable
fun FixMyPhoneConfidence.label(): String = when (this) {
    FixMyPhoneConfidence.HIGH -> stringResource(R.string.fix_confidence_high)
    FixMyPhoneConfidence.POSSIBLE -> stringResource(R.string.fix_confidence_possible)
    FixMyPhoneConfidence.INFO -> stringResource(R.string.fix_confidence_info)
}

/** Falls back to the package when the launcher label could not be resolved. */
private fun FixMyPhoneFinding.appName(): String =
    app?.appName?.takeIf { it.isNotBlank() } ?: app?.packageName.orEmpty()
