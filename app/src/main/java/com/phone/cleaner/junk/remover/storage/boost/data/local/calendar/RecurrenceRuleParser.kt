package com.phone.cleaner.junk.remover.storage.boost.data.local.calendar

import com.phone.cleaner.junk.remover.storage.boost.domain.models.EventRecurrence
import com.phone.cleaner.junk.remover.storage.boost.domain.models.RecurrenceDay
import com.phone.cleaner.junk.remover.storage.boost.domain.models.RecurrenceFrequency

internal object RecurrenceRuleParser {

    private const val FREQ_KEY = "FREQ"
    private const val BY_DAY_KEY = "BYDAY"

    fun parse(rrule: String?): EventRecurrence? {
        if (rrule.isNullOrBlank()) return null

        val parts = rrule.split(';')
            .mapNotNull { part ->
                val separator = part.indexOf('=')
                if (separator <= 0) return@mapNotNull null
                part.substring(0, separator).trim().uppercase() to
                    part.substring(separator + 1).trim().uppercase()
            }
            .toMap()

        val frequency = when (parts[FREQ_KEY]) {
            "DAILY" -> RecurrenceFrequency.DAILY
            "WEEKLY" -> RecurrenceFrequency.WEEKLY
            "MONTHLY" -> RecurrenceFrequency.MONTHLY
            "YEARLY" -> RecurrenceFrequency.YEARLY
            else -> return null
        }

        return EventRecurrence(
            frequency = frequency,
            daysOfWeek = parseDays(parts[BY_DAY_KEY]),
        )
    }

    private fun parseDays(byDay: String?): List<RecurrenceDay> {
        if (byDay.isNullOrBlank()) return emptyList()

        return byDay.split(',')
            .mapNotNull { entry ->
                val code = entry.trim().takeLast(2)
                RecurrenceDay.entries.firstOrNull { it.code == code }
            }
            .distinct()
    }
}
