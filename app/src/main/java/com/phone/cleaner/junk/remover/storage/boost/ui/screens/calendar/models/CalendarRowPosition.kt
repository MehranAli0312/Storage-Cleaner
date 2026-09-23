package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

internal enum class CalendarRowPosition { Single, First, Middle, Last }

private val DefaultCardRadius = 22.dp

internal fun calendarRowPosition(index: Int, count: Int): CalendarRowPosition = when {
    count == 1 -> CalendarRowPosition.Single
    index == 0 -> CalendarRowPosition.First
    index == count - 1 -> CalendarRowPosition.Last
    else -> CalendarRowPosition.Middle
}

internal val CalendarRowPosition.hasTopEdge: Boolean
    get() = this == CalendarRowPosition.First || this == CalendarRowPosition.Single

internal val CalendarRowPosition.hasBottomEdge: Boolean
    get() = this == CalendarRowPosition.Last || this == CalendarRowPosition.Single

internal fun CalendarRowPosition.cardShape(radius: Dp = DefaultCardRadius): Shape = when (this) {
    CalendarRowPosition.Single -> RoundedCornerShape(radius)
    CalendarRowPosition.First -> RoundedCornerShape(topStart = radius, topEnd = radius)
    CalendarRowPosition.Middle -> RoundedCornerShape(0.dp)
    CalendarRowPosition.Last -> RoundedCornerShape(bottomStart = radius, bottomEnd = radius)
}
