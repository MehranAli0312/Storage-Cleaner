package com.phone.cleaner.junk.remover.storage.boost.domain.models

/**
 * How often a calendar event repeats, as far as the row needs to say it.
 *
 * A recurrence rule can carry far more than this (counts, end dates, positions); the list
 * only ever shows "Repeat weekly. Fri", so nothing beyond frequency and weekdays is kept.
 */
data class EventRecurrence(
    val frequency: RecurrenceFrequency,
    val daysOfWeek: List<RecurrenceDay> = emptyList(),
)

enum class RecurrenceFrequency {
    DAILY,
    WEEKLY,
    MONTHLY,
    YEARLY,
}

/** Weekday codes as they appear in a rule's BYDAY part. */
enum class RecurrenceDay(val code: String) {
    SUNDAY("SU"),
    MONDAY("MO"),
    TUESDAY("TU"),
    WEDNESDAY("WE"),
    THURSDAY("TH"),
    FRIDAY("FR"),
    SATURDAY("SA"),
}
