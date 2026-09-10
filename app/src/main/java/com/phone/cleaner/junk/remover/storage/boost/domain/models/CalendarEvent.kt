package com.phone.cleaner.junk.remover.storage.boost.domain.models

data class CalendarEvent(
    val id: Long,
    val title: String,
    val startMs: Long,
    val isAllDay: Boolean,
    val accountName: String,
    val recurrence: EventRecurrence? = null,
)
