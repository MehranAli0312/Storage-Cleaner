package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneAction
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhonePlanStep
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.click
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.featureNameRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.labelRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.titleText
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppSecondaryColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.FixStepDepth

private val StepCardShape = RoundedCornerShape(22.dp)
private val StepBrush = Brush.linearGradient(listOf(AppMainColor, AppSecondaryColor))
private val RailWidth = 36.dp
private val StepDiscSize = 34.dp
private val CtaSize = 42.dp

@Composable
fun FixMyPhonePlanStepCard(
    step: FixMyPhonePlanStep,
    isLast: Boolean,
    onAction: (FixMyPhoneAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val railColor = AppTheme.extendedColors.stroke

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Min),
    ) {
        Box(
            modifier = Modifier
                .width(RailWidth)
                .drawBehind { if (!isLast) drawRail(railColor) },
            contentAlignment = Alignment.TopCenter,
        ) {
            StepDisc(order = step.order)
        }
        Spacer(Modifier.width(10.dp))
        StepCard(
            step = step,
            onAction = onAction,
            modifier = Modifier
                .weight(1f)
                .padding(bottom = if (isLast) 0.dp else 12.dp),
        )
    }
}

@Composable
private fun StepCard(
    step: FixMyPhonePlanStep,
    onAction: (FixMyPhoneAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val alternatives = step.finding.actions.drop(1)
    val accent = fixAccentColor()

    Column(
        modifier = modifier
            .tileCardSurface(StepCardShape)
            .padding(16.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .bounceClick { onAction(step.action) },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = step.finding.titleText(),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 12.sp,
                        lineHeight = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
                Text(
                    text = stringResource(step.action.target.labelRes),
                    modifier = Modifier.padding(top = 3.dp),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 15.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                )
                Text(
                    text = stringResource(
                        R.string.fix_plan_opens,
                        stringResource(step.action.target.featureNameRes),
                    ),
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.08f))
                        .padding(horizontal = 12.dp, vertical = 5.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.5.sp,
                        color = accent,
                    ),
                )
            }
            Spacer(Modifier.width(12.dp))
            StepCta()
        }

        if (alternatives.isNotEmpty()) {
            HorizontalDivider(
                modifier = Modifier.padding(vertical = 14.dp),
                thickness = 1.dp,
                color = AppTheme.extendedColors.stroke,
            )
            Text(
                text = stringResource(R.string.fix_plan_other_ways),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
            FlowRow(
                modifier = Modifier.padding(top = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                alternatives.forEach { action ->
                    Text(
                        text = stringResource(action.target.labelRes),
                        modifier = Modifier
                            .clip(CircleShape)
                            .border(1.5.dp, accent.copy(alpha = 0.35f), CircleShape)
                            .click { onAction(action) }
                            .padding(horizontal = 14.dp, vertical = 7.dp),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.5.sp,
                            color = accent,
                        ),
                    )
                }
            }
        }
    }
}

@Composable
private fun StepDisc(order: Int) {
    Box(
        modifier = Modifier
            .size(StepDiscSize)
            .drawBehind { drawGlossyCircle() },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = order.toString(),
            style = MaterialTheme.typography.labelLarge.copy(
                fontWeight = FontWeight.Black,
                fontSize = 15.sp,
                color = Color.White,
            ),
        )
    }
}

@Composable
private fun StepCta() {
    Box(
        modifier = Modifier
            .size(CtaSize)
            .drawBehind { drawGlossyCircle() },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.ic_arrow_forward),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(18.dp),
        )
    }
}

private fun DrawScope.drawGlossyCircle() {
    val radius = size.minDimension / 2f
    val depth = 3.dp.toPx()
    drawCircle(color = FixStepDepth, radius = radius - depth / 2f, center = center.copy(y = center.y + depth / 2f))
    drawCircle(brush = StepBrush, radius = radius - depth / 2f, center = center.copy(y = center.y - depth / 2f))
    val glossWidth = radius * 1.2f
    val glossHeight = radius * 0.65f
    drawOval(
        brush = Brush.verticalGradient(
            colors = listOf(Color.White.copy(alpha = 0.5f), Color.Transparent),
            startY = center.y - radius,
            endY = center.y - radius + glossHeight,
        ),
        topLeft = Offset(center.x - glossWidth / 2f, center.y - radius + depth / 2f),
        size = Size(glossWidth, glossHeight),
    )
}

private fun DrawScope.drawRail(color: Color) {
    val x = size.width / 2f
    drawLine(
        color = color,
        start = Offset(x, StepDiscSize.toPx() + 4.dp.toPx()),
        end = Offset(x, size.height),
        strokeWidth = 2.dp.toPx(),
        cap = StrokeCap.Round,
        pathEffect = PathEffect.dashPathEffect(floatArrayOf(3.dp.toPx(), 5.dp.toPx())),
    )
}
