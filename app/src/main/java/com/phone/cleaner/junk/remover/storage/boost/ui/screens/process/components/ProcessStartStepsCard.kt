package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.models.ProcessStartStep

private val StepIconSize = 40.dp
private val ConnectorStart = 19.dp
private const val DASH_ON = 2f
private const val DASH_OFF = 4f
private const val CONNECTOR_ALPHA = 0.3f

@Composable
internal fun ProcessStartStepsCard(modifier: Modifier = Modifier) {
    val steps = ProcessStartStep.entries
    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(RoundedCornerShape(20.dp))
            .padding(16.dp),
    ) {
        steps.forEachIndexed { index, step ->
            StepRow(step = step)
            if (index < steps.lastIndex) {
                StepConnector(modifier = Modifier.padding(start = ConnectorStart))
            }
        }
    }
}

@Composable
private fun StepRow(step: ProcessStartStep) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon3D(iconRes = step.glyphRes, palette = step.palette, size = StepIconSize)
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(step.titleRes),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
            Text(
                text = stringResource(step.bodyRes),
                modifier = Modifier.padding(top = 2.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }
    }
}

@Composable
internal fun StepConnector(modifier: Modifier = Modifier) {
    val color = MaterialTheme.colorScheme.primary.copy(alpha = CONNECTOR_ALPHA)
    Canvas(modifier = modifier.size(width = 2.dp, height = 12.dp)) {
        val dash = DASH_ON.dp.toPx()
        val gap = DASH_OFF.dp.toPx()
        drawLine(
            color = color,
            start = Offset(size.width / 2f, 0f),
            end = Offset(size.width / 2f, size.height),
            strokeWidth = size.width,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(dash, gap)),
        )
    }
}
