package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkScanStage
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.homeStyle
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.JunkProgressStatus
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.JunkCleanerUiState
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

@Composable
internal fun JunkScanStagesCard(
    uiState: JunkCleanerUiState,
    modifier: Modifier = Modifier,
) {
    val stages = uiState.scanStages
    val runningStage = stages.firstOrNull { it !in uiState.completedScanStages }
    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(RoundedCornerShape(22.dp))
            .padding(horizontal = 14.dp, vertical = 6.dp),
    ) {
        stages.forEachIndexed { index, stage ->
            val status = when {
                stage in uiState.completedScanStages -> JunkProgressStatus.Done
                stage == runningStage -> JunkProgressStatus.Running
                else -> JunkProgressStatus.Waiting
            }
            StageRow(stage = stage, status = status, uiState = uiState)
            if (index < stages.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 50.dp),
                    color = AppTheme.extendedColors.stroke,
                )
            }
        }
    }
}

@Composable
private fun StageRow(
    stage: JunkScanStage,
    status: JunkProgressStatus,
    uiState: JunkCleanerUiState,
) {
    val style = stage.homeStyle
    val stageBytes = uiState.categories.filter { it.type.scanStage == stage }.sumOf { it.totalSizeBytes }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(iconRes = style.glyphRes, palette = style.palette, size = 38.dp)
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(style.titleRes),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (status == JunkProgressStatus.Waiting) {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    } else {
                        MaterialTheme.colorScheme.onBackground
                    },
                ),
                maxLines = 1,
            )
            Text(
                text = if (status == JunkProgressStatus.Waiting) {
                    stringResource(R.string.junk_stage_waiting)
                } else {
                    stringResource(style.descriptionRes)
                },
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (status == JunkProgressStatus.Done && stageBytes > 0L) {
            Text(
                text = stageBytes.formatStorageSize(),
                modifier = Modifier.padding(end = 10.dp),
                style = MaterialTheme.typography.labelLarge.copy(
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
        }
        JunkStatusMark(status = status)
    }
}
