package com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.BatteryOptimizeStep
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppCheckbox
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.battery.models.iconStyle
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.BatteryOptimizeStepStatus
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private val CardShape = RoundedCornerShape(24.dp)
private val StatusBadgeSize = 22.dp
private const val PENDING_ALPHA = 0.45f

@Composable
internal fun BatterySelectableStepsCard(
    steps: List<BatteryOptimizeStep>,
    selected: Set<BatteryOptimizeStep>,
    onToggle: (BatteryOptimizeStep) -> Unit,
    modifier: Modifier = Modifier,
) {
    StepsCard(steps = steps, modifier = modifier) { step ->
        StepRow(
            step = step,
            subtitle = stringResource(step.subtitleRes),
            subtitleColor = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.bounceClick { onToggle(step) },
        ) {
            AppCheckbox(
                checked = step in selected,
                onCheckedChange = { onToggle(step) },
            )
        }
    }
}

@Composable
internal fun BatteryStepProgressCard(
    steps: List<BatteryOptimizeStep>,
    statusOf: (BatteryOptimizeStep) -> BatteryOptimizeStepStatus,
    modifier: Modifier = Modifier,
) {
    val colorScheme = MaterialTheme.colorScheme
    val extendedColors = AppTheme.extendedColors
    StepsCard(steps = steps, modifier = modifier) { step ->
        val status = statusOf(step)
        val (subtitle, color) = when (status) {
            BatteryOptimizeStepStatus.RUNNING ->
                stringResource(R.string.battery_step_applying) to colorScheme.primary

            BatteryOptimizeStepStatus.COMPLETED ->
                stringResource(R.string.battery_step_applied) to extendedColors.onSoftAccentGreen

            BatteryOptimizeStepStatus.SKIPPED ->
                stringResource(R.string.battery_step_skipped) to extendedColors.onSoftAccentOrange

            BatteryOptimizeStepStatus.HIDDEN ->
                stringResource(R.string.battery_step_waiting) to colorScheme.onSurfaceVariant
        }
        StepRow(
            step = step,
            subtitle = subtitle,
            subtitleColor = color,
            isPending = status == BatteryOptimizeStepStatus.HIDDEN,
        ) {
            StepStatusBadge(status = status)
        }
    }
}

@Composable
private fun StepsCard(
    steps: List<BatteryOptimizeStep>,
    modifier: Modifier = Modifier,
    row: @Composable (BatteryOptimizeStep) -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(CardShape)
            .padding(vertical = 4.dp),
    ) {
        steps.forEachIndexed { index, step ->
            row(step)
            if (index < steps.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(start = 70.dp, end = 16.dp),
                    color = AppTheme.extendedColors.stroke,
                )
            }
        }
    }
}

@Composable
private fun StepRow(
    step: BatteryOptimizeStep,
    subtitle: String,
    subtitleColor: Color,
    modifier: Modifier = Modifier,
    isPending: Boolean = false,
    trailing: @Composable () -> Unit,
) {
    val style = step.iconStyle
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(
            iconRes = style.glyphRes,
            palette = style.palette,
            size = 40.dp,
            modifier = Modifier.alpha(if (isPending) PENDING_ALPHA else 1f),
        )
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(step.titleRes),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 15.sp,
                    lineHeight = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                        .copy(alpha = if (isPending) PENDING_ALPHA else 1f),
                ),
            )
            Text(
                text = subtitle,
                modifier = Modifier.padding(top = 3.dp),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 12.sp,
                    lineHeight = 15.sp,
                    fontWeight = FontWeight.Medium,
                    color = subtitleColor,
                ),
            )
        }
        Spacer(modifier = Modifier.width(10.dp))
        trailing()
    }
}

@Composable
private fun StepStatusBadge(status: BatteryOptimizeStepStatus) {
    val extendedColors = AppTheme.extendedColors
    when (status) {
        BatteryOptimizeStepStatus.RUNNING -> CircularProgressIndicator(
            modifier = Modifier.size(20.dp),
            strokeWidth = 2.5.dp,
            color = MaterialTheme.colorScheme.primary,
            trackColor = MaterialTheme.colorScheme.primaryContainer,
        )

        BatteryOptimizeStepStatus.COMPLETED -> BadgeCircle(background = extendedColors.softAccentGreen) {
            Icon(
                painter = painterResource(R.drawable.ic_check_mark),
                contentDescription = null,
                tint = extendedColors.accentGreen,
                modifier = Modifier.size(13.dp),
            )
        }

        BatteryOptimizeStepStatus.SKIPPED -> BadgeCircle(background = extendedColors.softAccentOrange) {
            Text(
                text = "!",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Black,
                    color = extendedColors.accentOrange,
                ),
            )
        }

        BatteryOptimizeStepStatus.HIDDEN -> BadgeCircle(background = extendedColors.mutedBackground) {
            Row {
                repeat(3) { index ->
                    if (index > 0) Spacer(modifier = Modifier.width(2.dp))
                    Box(
                        modifier = Modifier
                            .size(3.dp)
                            .background(MaterialTheme.colorScheme.onSurfaceVariant, CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun BadgeCircle(
    background: Color,
    content: @Composable () -> Unit,
) {
    Box(
        modifier = Modifier
            .size(StatusBadgeSize)
            .background(background, CircleShape),
        contentAlignment = Alignment.Center,
    ) {
        content()
    }
}
