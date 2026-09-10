package com.phone.cleaner.junk.remover.storage.boost.domain.models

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

enum class RecurrenceDay(val code: String) {
    SUNDAY("SU"),
    MONDAY("MO"),
    TUESDAY("TU"),
    WEDNESDAY("WE"),
    THURSDAY("TH"),
    FRIDAY("FR"),
    SATURDAY("SA"),
}
