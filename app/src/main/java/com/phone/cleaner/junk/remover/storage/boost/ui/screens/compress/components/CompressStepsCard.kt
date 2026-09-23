package com.phone.cleaner.junk.remover.storage.boost.ui.screens.compress.components

import androidx.annotation.StringRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.BrandGradient
import java.text.NumberFormat

private val CardShape = RoundedCornerShape(24.dp)
private val StepBadgeSize = 36.dp
private const val CONNECTOR_ALPHA = 0.35f

private val CompressSteps = listOf(
    R.string.compress_step_pick,
    R.string.compress_step_quality,
    R.string.compress_step_keep,
)

@Composable
internal fun CompressStepsCard(modifier: Modifier = Modifier) {
    val connectorColor = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = CONNECTOR_ALPHA)
    val numberFormat = NumberFormat.getIntegerInstance()
    Row(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(CardShape)
            .padding(vertical = 18.dp, horizontal = 8.dp),
    ) {
        CompressSteps.forEachIndexed { index, labelRes ->
            StepItem(
                number = numberFormat.format(index + 1),
                labelRes = labelRes,
                showLeadingConnector = index > 0,
                showTrailingConnector = index < CompressSteps.lastIndex,
                connectorColor = connectorColor,
                modifier = Modifier.weight(1f),
            )
        }
    }
}

@Composable
private fun StepItem(
    number: String,
    @StringRes labelRes: Int,
    showLeadingConnector: Boolean,
    showTrailingConnector: Boolean,
    connectorColor: Color,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(StepBadgeSize),
            contentAlignment = Alignment.Center,
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Connector(visible = showLeadingConnector, color = connectorColor, modifier = Modifier.weight(1f))
                Box(modifier = Modifier.width(StepBadgeSize + 12.dp))
                Connector(visible = showTrailingConnector, color = connectorColor, modifier = Modifier.weight(1f))
            }
            Box(
                modifier = Modifier
                    .size(StepBadgeSize)
                    .clip(CircleShape)
                    .background(Brush.linearGradient(BrandGradient.colors)),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = number,
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Black,
                        color = Color.White,
                    ),
                )
            }
        }
        Text(
            text = stringResource(labelRes),
            modifier = Modifier.padding(top = 10.dp, start = 4.dp, end = 4.dp),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

@Composable
private fun Connector(
    visible: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier.height(2.dp)) {
        if (!visible) return@Canvas
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2),
            end = Offset(size.width, size.height / 2),
            strokeWidth = size.height,
            cap = StrokeCap.Round,
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.dp.toPx(), 5.dp.toPx())),
        )
    }
}
