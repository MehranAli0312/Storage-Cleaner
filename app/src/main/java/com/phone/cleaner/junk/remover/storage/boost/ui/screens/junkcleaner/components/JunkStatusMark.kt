package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.JunkProgressStatus
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private const val TRACK_ALPHA = 0.14f

@Composable
internal fun JunkStatusMark(status: JunkProgressStatus, modifier: Modifier = Modifier) {
    AnimatedContent(
        targetState = status,
        modifier = modifier,
        transitionSpec = { (fadeIn() + scaleIn()) togetherWith fadeOut() },
        label = "junkStatusMark",
    ) { target ->
        when (target) {
            JunkProgressStatus.Done -> Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(CircleShape)
                    .background(AppTheme.extendedColors.accentGreen),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.ic_check_mark),
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(14.dp),
                )
            }

            JunkProgressStatus.Running -> CircularProgressIndicator(
                color = MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = TRACK_ALPHA),
                strokeWidth = 3.dp,
                modifier = Modifier.size(22.dp),
            )

            JunkProgressStatus.Waiting -> Box(
                modifier = Modifier
                    .size(22.dp)
                    .border(1.6.dp, AppTheme.extendedColors.checkboxUnchecked, CircleShape),
            )
        }
    }
}
