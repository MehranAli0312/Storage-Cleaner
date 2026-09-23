package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.JunkCleaningStep
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.JunkProgressStatus
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.JunkStepStatus
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private val BannerShape = RoundedCornerShape(18.dp)
private val TrackShape = RoundedCornerShape(3.dp)
private const val TRACK_ALPHA = 0.14f
private const val BADGE_ALPHA = 0.16f

@Composable
internal fun JunkCleaningStepsCard(
    steps: List<Pair<JunkCleaningStep, JunkStepStatus>>,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(RoundedCornerShape(22.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        steps.forEachIndexed { index, (step, status) ->
            StepRow(step = step, status = status)
            if (index < steps.lastIndex) {
                HorizontalDivider(modifier = Modifier.padding(start = 50.dp), color = AppTheme.extendedColors.stroke)
            }
        }
    }
}

@Composable
private fun StepRow(step: JunkCleaningStep, status: JunkStepStatus) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(iconRes = step.glyphRes, palette = step.palette, size = 38.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(step.titleRes),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (status is JunkStepStatus.Waiting) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onBackground
                    },
                ),
                maxLines = 1,
            )
            Text(
                text = when (status) {
                    JunkStepStatus.Waiting -> stringResource(R.string.junk_stage_waiting)
                    JunkStepStatus.Done -> stringResource(R.string.junk_step_done)
                    is JunkStepStatus.Running -> if (status.total > 0) {
                        stringResource(R.string.junk_step_progress, status.current, status.total)
                    } else {
                        stringResource(R.string.junk_step_running)
                    }
                },
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
            )
            if (status is JunkStepStatus.Running && status.total > 0) {
                val fraction by animateFloatAsState(targetValue = status.fraction, label = "stepProgress")
                LinearProgressIndicator(
                    progress = { fraction },
                    modifier = Modifier
                        .padding(top = 6.dp)
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(TrackShape),
                    color = MaterialTheme.colorScheme.primary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = TRACK_ALPHA),
                    gapSize = 0.dp,
                    drawStopIndicator = {},
                )
            }
        }
        Spacer(modifier = Modifier.width(10.dp))
        JunkStatusMark(
            status = when (status) {
                JunkStepStatus.Waiting -> JunkProgressStatus.Waiting
                is JunkStepStatus.Running -> JunkProgressStatus.Running
                JunkStepStatus.Done -> JunkProgressStatus.Done
            },
        )
    }
}

@Composable
internal fun JunkHandsOffBanner(modifier: Modifier = Modifier) {
    val colors = AppTheme.extendedColors
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(BannerShape)
            .background(colors.softAccentOrange)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(colors.accentOrange.copy(alpha = BADGE_ALPHA)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_hero_lock_small),
                contentDescription = null,
                tint = colors.accentOrange,
                modifier = Modifier.size(14.dp),
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = stringResource(R.string.junk_hands_off_title),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = colors.onSoftAccentOrange,
                ),
            )
            Text(
                text = stringResource(R.string.automation_keep_hands_off),
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.sp,
                    color = colors.onSoftAccentOrange,
                ),
            )
        }
    }
}
