package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneConfidence
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneFinding
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneFindingId
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

@Composable
fun FixMyPhoneFinding.titleText(): String = when (id) {
    FixMyPhoneFindingId.LOW_STORAGE -> stringResource(R.string.fix_finding_low_storage)
    FixMyPhoneFindingId.STORAGE_FILLING_UP -> stringResource(R.string.fix_finding_storage_tight)
    FixMyPhoneFindingId.MANY_RUNNING_APPS -> stringResource(R.string.fix_finding_running_apps)
    FixMyPhoneFindingId.HIGH_CPU_LOAD -> stringResource(R.string.fix_finding_cpu_busy)
    FixMyPhoneFindingId.CPU_LOAD_UNAVAILABLE -> stringResource(R.string.fix_finding_cpu_unknown)
    FixMyPhoneFindingId.HIGH_BRIGHTNESS -> stringResource(R.string.fix_finding_brightness)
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

@Composable
fun FixMyPhoneFinding.whyText(): String = when (id) {
    FixMyPhoneFindingId.LOW_STORAGE -> stringResource(R.string.fix_why_low_storage)
    FixMyPhoneFindingId.STORAGE_FILLING_UP -> stringResource(R.string.fix_why_storage_tight)
    FixMyPhoneFindingId.MANY_RUNNING_APPS -> stringResource(R.string.fix_why_running_apps)
    FixMyPhoneFindingId.HIGH_CPU_LOAD -> stringResource(R.string.fix_why_cpu_busy)
    FixMyPhoneFindingId.CPU_LOAD_UNAVAILABLE -> stringResource(R.string.fix_why_cpu_unknown)
    FixMyPhoneFindingId.HIGH_BRIGHTNESS -> stringResource(R.string.fix_why_brightness)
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

    FixMyPhoneFindingId.MANY_RUNNING_APPS ->
        count?.let { stringResource(R.string.fix_detail_running_apps, it) }

    FixMyPhoneFindingId.HIGH_CPU_LOAD ->
        percent?.let { stringResource(R.string.fix_detail_cpu, it) }

    FixMyPhoneFindingId.HIGH_BRIGHTNESS ->
        percent?.let { stringResource(R.string.fix_detail_brightness, it) }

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

@Composable
fun FixMyPhoneConfidence.label(): String = when (this) {
    FixMyPhoneConfidence.HIGH -> stringResource(R.string.fix_confidence_high)
    FixMyPhoneConfidence.POSSIBLE -> stringResource(R.string.fix_confidence_possible)
    FixMyPhoneConfidence.INFO -> stringResource(R.string.fix_confidence_info)
}

private fun FixMyPhoneFinding.appName(): String =
    app?.appName?.takeIf { it.isNotBlank() } ?: app?.packageName.orEmpty()
