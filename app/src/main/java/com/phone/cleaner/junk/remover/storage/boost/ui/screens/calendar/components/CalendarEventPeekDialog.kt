package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarEvent
import com.phone.cleaner.junk.remover.storage.boost.domain.models.CalendarJunkCategory
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.click
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.CalendarDateTileSize
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.palette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.models.reasonRes
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DRoseStart
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Icon3DVioletEnd
import com.phone.cleaner.junk.remover.storage.boost.util.bidiIsolate
import kotlinx.coroutines.launch

private val PeekCardShape = RoundedCornerShape(30.dp)
private val PeekHeaderHeight = 116.dp
private val ButtonShape = RoundedCornerShape(22.dp)
private val PeekMaxWidth = 340.dp
private const val PEEK_START_SCALE = 0.82f
private const val PEEK_START_TILT = 14f
private const val TILE_REST_ROTATION = -6f
private const val TILE_START_ROTATION = -24f
private const val GHOST_ROTATION = 4f
private const val GHOST_ALPHA = 0.3f
private const val HEADER_BUBBLE_ALPHA = 0.1f
private const val HINT_ALPHA = 0.85f
private const val CAMERA_DISTANCE_FACTOR = 12f
private val PeekSpring = spring<Float>(
    dampingRatio = Spring.DampingRatioMediumBouncy,
    stiffness = Spring.StiffnessLow,
)

@Composable
internal fun CalendarEventPeekDialog(
    event: CalendarEvent,
    category: CalendarJunkCategory,
    isSelected: Boolean,
    onDismiss: () -> Unit,
    onToggle: () -> Unit,
) {
    val scale = remember { Animatable(PEEK_START_SCALE) }
    val tilt = remember { Animatable(PEEK_START_TILT) }
    val tileRotation = remember { Animatable(TILE_START_ROTATION) }
    LaunchedEffect(event.id) {
        launch { scale.animateTo(1f, PeekSpring) }
        launch { tilt.animateTo(0f, PeekSpring) }
        launch { tileRotation.animateTo(TILE_REST_ROTATION, PeekSpring) }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .click(onClick = onDismiss),
            contentAlignment = Alignment.Center,
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = PeekMaxWidth)
                    .padding(horizontal = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .graphicsLayer { rotationZ = GHOST_ROTATION }
                            .clip(PeekCardShape)
                            .background(Color.White.copy(alpha = GHOST_ALPHA)),
                    )
                    PeekCard(
                        event = event,
                        category = category,
                        isSelected = isSelected,
                        tileRotation = tileRotation.value,
                        onDismiss = onDismiss,
                        onToggle = onToggle,
                        modifier = Modifier
                            .graphicsLayer {
                                scaleX = scale.value
                                scaleY = scale.value
                                rotationX = tilt.value
                                cameraDistance = CAMERA_DISTANCE_FACTOR * density
                            }
                            .click { },
                    )
                }
                Text(
                    text = stringResource(R.string.calendar_peek_dismiss_hint),
                    modifier = Modifier.padding(top = 16.dp),
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White.copy(alpha = HINT_ALPHA),
                    ),
                )
            }
        }
    }
}

@Composable
private fun PeekCard(
    event: CalendarEvent,
    category: CalendarJunkCategory,
    isSelected: Boolean,
    tileRotation: Float,
    onDismiss: () -> Unit,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.extendedColors
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shadow(elevation = 24.dp, shape = PeekCardShape, ambientColor = colors.contactShadow, spotColor = colors.contactShadow)
            .clip(PeekCardShape)
            .background(MaterialTheme.colorScheme.secondaryContainer),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        PeekHeader(event = event, category = category, tileRotation = tileRotation)
        Text(
            text = event.title.ifBlank { stringResource(R.string.calendar_event_untitled) },
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 22.dp),
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center,
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        Text(
            text = rememberFullDateLabel(event),
            modifier = Modifier.padding(start = 20.dp, end = 20.dp, top = 4.dp),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            ),
            maxLines = 1,
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 24.dp, end = 20.dp, top = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            PeekInfoRow(
                iconRes = R.drawable.ic_calendar_glyph_account,
                tint = AppMainColor,
                label = stringResource(R.string.calendar_peek_account),
                value = event.accountName.ifBlank { stringResource(R.string.calendar_device_account) }.bidiIsolate(),
            )
            PeekInfoRow(
                iconRes = R.drawable.ic_calendar_glyph_repeat,
                tint = Icon3DVioletEnd,
                label = stringResource(R.string.calendar_peek_repeats),
                value = rememberRecurrenceLabel(event.recurrence) ?: stringResource(R.string.calendar_peek_no_repeat),
            )
            PeekInfoRow(
                iconRes = R.drawable.ic_file_old_clock,
                tint = category.palette.end,
                label = stringResource(R.string.calendar_peek_reason),
                value = if (category == CalendarJunkCategory.PAST) {
                    stringResource(category.reasonRes, rememberRelativeLabel(event.startMs))
                } else {
                    stringResource(category.reasonRes)
                },
            )
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            PeekButton(
                label = stringResource(R.string.calendar_peek_keep),
                filled = false,
                onClick = onDismiss,
                modifier = Modifier.weight(1f),
            )
            PeekButton(
                label = stringResource(if (isSelected) R.string.calendar_peek_deselect else R.string.calendar_peek_select),
                filled = true,
                onClick = onToggle,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun PeekHeader(
    event: CalendarEvent,
    category: CalendarJunkCategory,
    tileRotation: Float,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(PeekHeaderHeight)
            .background(Brush.linearGradient(listOf(category.palette.start, category.palette.end))),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Canvas(
            modifier = Modifier
                .matchParentSize()
                .clipToBounds(),
        ) {
            drawCircle(
                color = Color.White.copy(alpha = HEADER_BUBBLE_ALPHA),
                radius = 60.dp.toPx(),
                center = Offset(size.width - 22.dp.toPx(), 8.dp.toPx()),
            )
            drawCircle(
                color = Color.White.copy(alpha = HEADER_BUBBLE_ALPHA),
                radius = 36.dp.toPx(),
                center = Offset(22.dp.toPx(), size.height),
            )
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 10.dp)
                .size(width = 28.dp, height = 4.dp)
                .clip(CircleShape)
                .background(Color.White.copy(alpha = HINT_ALPHA)),
        )
        CalendarDateTile(
            timeMs = event.startMs,
            bandColor = Icon3DRoseStart,
            size = CalendarDateTileSize.Large,
            footer = rememberWeekdayLabel(event.startMs),
            modifier = Modifier
                .padding(bottom = 4.dp)
                .graphicsLayer {
                    rotationZ = tileRotation
                    translationY = 24.dp.toPx()
                },
        )
    }
}

@Composable
private fun PeekInfoRow(
    @DrawableRes iconRes: Int,
    tint: Color,
    label: String,
    value: String,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.background),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(iconRes),
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(16.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
                modifier = Modifier.basicMarquee(),
            )
        }
    }
}

@Composable
private fun PeekButton(
    label: String,
    filled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = AppTheme.extendedColors
    Box(
        modifier = modifier
            .height(46.dp)
            .clip(ButtonShape)
            .then(
                if (filled) {
                    Modifier.background(Brush.linearGradient(listOf(AppMainColor, Icon3DVioletEnd)))
                } else {
                    Modifier.border(1.2.dp, colors.stroke, ButtonShape)
                },
            )
            .bounceClick(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = if (filled) Color.White else MaterialTheme.colorScheme.onBackground,
            ),
            maxLines = 1,
        )
    }
}
