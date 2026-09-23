package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.CalendarDateTileSize
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

@Composable
internal fun CalendarDateTile(
    timeMs: Long,
    bandColor: Color,
    modifier: Modifier = Modifier,
    size: CalendarDateTileSize = CalendarDateTileSize.Small,
    footer: String? = null,
) {
    val shape = RoundedCornerShape(size.corner)
    val colors = AppTheme.extendedColors
    Box(modifier = modifier.size(width = size.width, height = size.height + size.depth)) {
        Box(
            modifier = Modifier
                .offset(y = size.depth)
                .size(width = size.width, height = size.height)
                .clip(shape)
                .background(colors.stroke),
        )
        Column(
            modifier = Modifier
                .size(width = size.width, height = size.height)
                .clip(shape)
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .border(1.dp, colors.cardBorder, shape),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(size.band)
                    .background(bandColor),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = rememberShortMonthLabel(timeMs),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = size.monthSize,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 0.6.sp,
                    ),
                    maxLines = 1,
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    modifier = Modifier.wrapContentHeight(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Text(
                        text = rememberDayOfMonthLabel(timeMs),
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = size.daySize,
                            fontWeight = FontWeight.Black,
                            color = MaterialTheme.colorScheme.onBackground,
                        ),
                        maxLines = 1,
                    )
                    if (footer != null) {
                        Text(
                            text = footer,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 8.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                letterSpacing = 0.6.sp,
                            ),
                            maxLines = 1,
                        )
                    }
                }
            }
        }
    }
}
