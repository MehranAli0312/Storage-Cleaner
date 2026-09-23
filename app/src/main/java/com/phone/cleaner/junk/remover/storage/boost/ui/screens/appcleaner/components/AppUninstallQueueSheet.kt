package com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.common.appicon.AppIcon
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models.AppQueueItemState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.appcleaner.models.sizeBytes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.AppUninstallQueue
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.BlueLight
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import java.text.NumberFormat

private val SheetShape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
private val RowShape = RoundedCornerShape(18.dp)
private val IconShape = RoundedCornerShape(12.dp)
private val ButtonShape = RoundedCornerShape(25.dp)
private val QueueMaxHeight = 280.dp
private const val SCRIM_ALPHA = 0.58f
private const val DONE_ICON_ALPHA = 0.5f
private const val DISABLED_ALPHA = 0.5f

@Composable
internal fun AppUninstallQueueSheet(
    queue: AppUninstallQueue,
    onStopAfterCurrent: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val numberFormat = NumberFormat.getIntegerInstance()
    val total = queue.apps.size
    val position = (queue.currentIndex + 1).coerceAtMost(total)
    val progress by animateFloatAsState(
        targetValue = if (total == 0) 0f else queue.currentIndex.toFloat() / total,
        animationSpec = tween(durationMillis = 500),
        label = "amQueueProgress",
    )
    val listState = rememberLazyListState()
    LaunchedEffect(queue.currentIndex) {
        if (queue.currentIndex < total) listState.animateScrollToItem(queue.currentIndex)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = SCRIM_ALPHA))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            ),
        contentAlignment = Alignment.BottomCenter,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(SheetShape)
                .background(colorScheme.secondaryContainer)
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, top = 12.dp, bottom = 24.dp),
        ) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .size(width = 40.dp, height = 4.dp)
                    .clip(CircleShape)
                    .background(AppTheme.extendedColors.cardBorder),
            )
            Spacer(modifier = Modifier.height(18.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = stringResource(R.string.am_uninstalling_title),
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colorScheme.onBackground,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = stringResource(
                        R.string.am_queue_position,
                        numberFormat.format(position),
                        numberFormat.format(total),
                    ),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = colorScheme.primary,
                    ),
                    maxLines = 1,
                )
            }
            Text(
                text = stringResource(R.string.am_confirm_each_hint),
                modifier = Modifier.padding(top = 4.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = colorScheme.onSurfaceVariant,
                ),
            )
            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(CircleShape)
                    .background(AppTheme.extendedColors.pedestalShade),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(progress)
                        .height(8.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(BlueLight, colorScheme.primary))),
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = QueueMaxHeight),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                itemsIndexed(queue.apps, key = { _, app -> app.packageName }) { index, app ->
                    QueueRow(app = app, state = queue.stateOf(index, app))
                }
            }
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = stringResource(
                    if (queue.stopRequested) R.string.am_stopping_after_current else R.string.am_stop_after_current,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(if (queue.stopRequested) DISABLED_ALPHA else 1f)
                    .clip(ButtonShape)
                    .border(1.5.dp, AppTheme.extendedColors.cardBorder, ButtonShape)
                    .then(if (queue.stopRequested) Modifier else Modifier.bounceClick(onClick = onStopAfterCurrent))
                    .padding(vertical = 15.dp),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = colorScheme.onBackground,
                    textAlign = TextAlign.Center,
                ),
                maxLines = 1,
            )
        }
    }
}

private fun AppUninstallQueue.stateOf(index: Int, app: AppInfo): AppQueueItemState = when {
    index < currentIndex && app.packageName in removedPackages -> AppQueueItemState.REMOVED
    index < currentIndex -> AppQueueItemState.KEPT
    index == currentIndex -> AppQueueItemState.CURRENT
    else -> AppQueueItemState.PENDING
}

@Composable
private fun QueueRow(
    app: AppInfo,
    state: AppQueueItemState,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = AppTheme.extendedColors
    val isDone = state == AppQueueItemState.REMOVED || state == AppQueueItemState.KEPT
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RowShape)
            .background(if (state == AppQueueItemState.CURRENT) extendedColors.softAccent else Color.Transparent)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIcon(
            packageName = app.packageName,
            contentDescription = app.appName,
            fallbackRes = R.drawable.ic_apk_cache,
            modifier = Modifier
                .size(42.dp)
                .clip(IconShape)
                .alpha(if (isDone) DONE_ICON_ALPHA else 1f),
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = app.displayName(),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDone) colorScheme.onSurfaceVariant else colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = when (state) {
                    AppQueueItemState.REMOVED -> stringResource(
                        R.string.am_queue_removed,
                        app.sizeBytes.formatStorageSize(),
                    )
                    AppQueueItemState.KEPT -> stringResource(R.string.am_queue_kept)
                    AppQueueItemState.CURRENT -> stringResource(R.string.am_queue_waiting)
                    AppQueueItemState.PENDING -> stringResource(
                        R.string.am_queue_up_next,
                        app.sizeBytes.formatStorageSize(),
                    )
                },
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = when (state) {
                        AppQueueItemState.REMOVED -> extendedColors.accentGreen
                        AppQueueItemState.CURRENT -> colorScheme.primary
                        AppQueueItemState.KEPT, AppQueueItemState.PENDING -> colorScheme.onSurfaceVariant
                    },
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        QueueStateIndicator(state = state)
    }
}

@Composable
private fun QueueStateIndicator(state: AppQueueItemState) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = AppTheme.extendedColors
    when (state) {
        AppQueueItemState.REMOVED -> Box(
            modifier = Modifier
                .size(24.dp)
                .clip(CircleShape)
                .background(extendedColors.accentGreen),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_check_mark),
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp),
            )
        }

        AppQueueItemState.CURRENT -> CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            color = colorScheme.primary,
            trackColor = extendedColors.softAccent,
            strokeWidth = 2.5.dp,
        )

        AppQueueItemState.KEPT, AppQueueItemState.PENDING -> Box(
            modifier = Modifier
                .size(20.dp)
                .border(2.dp, extendedColors.cardBorder, CircleShape),
        )
    }
}
