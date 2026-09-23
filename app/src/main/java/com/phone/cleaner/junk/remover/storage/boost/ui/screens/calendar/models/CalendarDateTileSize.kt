package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models

import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal enum class CalendarDateTileSize(
    val width: Dp,
    val height: Dp,
    val corner: Dp,
    val band: Dp,
    val depth: Dp,
    val monthSize: TextUnit,
    val daySize: TextUnit,
) {
    Small(40.dp, 44.dp, 11.dp, 14.dp, 3.dp, 8.sp, 16.sp),
    Large(72.dp, 80.dp, 18.dp, 22.dp, 6.dp, 11.sp, 30.sp),
}
