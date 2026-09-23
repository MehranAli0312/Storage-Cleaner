package com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models

import android.text.format.DateFormat
import android.text.format.DateUtils
import androidx.annotation.StringRes
import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.WhatsAppMediaEntity
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

private const val MILLIS_PER_SECOND = 1000L
private const val MONTHS_PER_YEAR = 12
private const val MONTH_YEAR_SKELETON = "MMMMyyyy"
private const val DAY_MONTH_SKELETON = "dMMM"
private const val DAY_MONTH_YEAR_SKELETON = "dMMMyyyy"

enum class WaSortOrder(@param:StringRes @get:StringRes val labelRes: Int) {
    LARGEST(R.string.wa_sort_largest),
    NEWEST(R.string.wa_sort_newest),
    OLDEST(R.string.wa_sort_oldest),
}

enum class WaDirection { RECEIVED, SENT }

enum class WaListPosition { SINGLE, FIRST, MIDDLE, LAST }

@Immutable
data class WaMonthSection(
    val key: Int,
    val label: String,
    val items: List<WhatsAppMediaEntity>,
) {
    val totalBytes: Long = items.sumOf { it.sizeInBytes }
}

fun List<WhatsAppMediaEntity>.sortedFor(order: WaSortOrder): List<WhatsAppMediaEntity> =
    when (order) {
        WaSortOrder.LARGEST -> sortedByDescending { it.sizeInBytes }
        WaSortOrder.NEWEST -> sortedByDescending { it.dateModified }
        WaSortOrder.OLDEST -> sortedBy { it.dateModified }
    }

fun List<WhatsAppMediaEntity>.filterDirection(direction: WaDirection): List<WhatsAppMediaEntity> =
    filter { it.isSent == (direction == WaDirection.SENT) }

fun List<WhatsAppMediaEntity>.monthSections(
    order: WaSortOrder,
    locale: Locale,
): List<WaMonthSection> {
    val calendar = Calendar.getInstance()
    val formatter = SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, MONTH_YEAR_SKELETON), locale)
    val grouped = groupBy { entity ->
        calendar.timeInMillis = entity.dateModified * MILLIS_PER_SECOND
        calendar.get(Calendar.YEAR) * MONTHS_PER_YEAR + calendar.get(Calendar.MONTH)
    }
    val keys = if (order == WaSortOrder.OLDEST) grouped.keys.sorted() else grouped.keys.sortedDescending()
    return keys.map { key ->
        val items = grouped.getValue(key)
        WaMonthSection(
            key = key,
            label = formatter.format(Date(items.first().dateModified * MILLIS_PER_SECOND)),
            items = items.sortedFor(order),
        )
    }
}

fun WhatsAppMediaEntity.shortDate(locale: Locale): String = shortDateLabel(dateModified, locale)

fun shortDateLabel(epochSeconds: Long, locale: Locale): String {
    val date = Date(epochSeconds * MILLIS_PER_SECOND)
    val calendar = Calendar.getInstance()
    val currentYear = calendar.get(Calendar.YEAR)
    calendar.time = date
    val skeleton = if (calendar.get(Calendar.YEAR) == currentYear) DAY_MONTH_SKELETON else DAY_MONTH_YEAR_SKELETON
    return SimpleDateFormat(DateFormat.getBestDateTimePattern(locale, skeleton), locale).format(date)
}

val WhatsAppMediaEntity.durationLabel: String?
    get() = duration?.takeIf { it > 0 }?.let { DateUtils.formatElapsedTime(it / MILLIS_PER_SECOND) }

fun listPosition(index: Int, size: Int): WaListPosition = when {
    size == 1 -> WaListPosition.SINGLE
    index == 0 -> WaListPosition.FIRST
    index == size - 1 -> WaListPosition.LAST
    else -> WaListPosition.MIDDLE
}
