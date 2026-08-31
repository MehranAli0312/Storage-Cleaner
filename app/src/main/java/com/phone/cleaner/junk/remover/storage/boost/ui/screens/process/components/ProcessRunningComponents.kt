package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import androidx.core.graphics.drawable.toBitmap
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo

/** Fanned-out icons of what is still queued; the app being handled sits in front. */
@Composable
internal fun ProcessRunningAppIconStack(
    apps: List<AppInfo>,
    modifier: Modifier = Modifier,
) {
    val visible = apps.take(MAX_STACKED_ICONS)
    val lastIndex = visible.lastIndex
    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        visible.reversed().forEachIndexed { index, app ->
            val depthFromFront = lastIndex - index
            val imageBitmap = remember(app.icon) {
                app.icon?.toBitmap(width = 128, height = 128)?.asImageBitmap()
            }
            val size = if (depthFromFront == 0) 72.dp else 64.dp
            val xOffset = (depthFromFront * 18) - (lastIndex * 18) / 2
            Box(
                modifier = Modifier
                    .zIndex(index.toFloat())
                    .offset(x = xOffset.dp)
                    .size(size)
                    .clip(CircleShape)
                    .border(2.dp, MaterialTheme.colorScheme.background, CircleShape),
                contentAlignment = Alignment.Center,
            ) {
                if (imageBitmap != null) {
                    Image(
                        bitmap = imageBitmap,
                        contentDescription = app.appName,
                        modifier = Modifier.size(size),
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_junk_installed_apk),
                        contentDescription = app.appName,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(size),
                    )
                }
            }
        }
    }
}

@Composable
internal fun ProcessRunningCurrentAppRow(
    app: AppInfo,
    currentIndex: Int,
    totalCount: Int,
    progress: Float,
    modifier: Modifier = Modifier,
) {
    val imageBitmap = remember(app.icon) {
        app.icon?.toBitmap(width = 128, height = 128)?.asImageBitmap()
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (imageBitmap != null) {
                Image(
                    bitmap = imageBitmap,
                    contentDescription = app.appName,
                    modifier = Modifier
                        .size(28.dp)
                        .clip(RoundedCornerShape(6.dp)),
                )
            } else {
                Icon(
                    painter = painterResource(R.drawable.ic_junk_installed_apk),
                    contentDescription = app.appName,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = app.appName.ifBlank { app.packageName },
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Text(
                text = stringResource(R.string.process_progress_count, currentIndex, totalCount),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
        }
        Spacer(modifier = Modifier.height(10.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(50)),
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.surfaceVariant,
            strokeCap = StrokeCap.Round,
        )
    }
}

private const val MAX_STACKED_ICONS = 5
