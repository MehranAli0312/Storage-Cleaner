package com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProPlan
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppSwitch
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.BrandGradient
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ProUiState

private val PlanCardShape = RoundedCornerShape(24.dp)

@Composable
internal fun ProPlanCard(
    state: ProUiState,
    onFreeTrialEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(PlanCardShape)
            .border(1.dp, AppTheme.extendedColors.cardBorder, PlanCardShape),
    ) {
        ProPlanSwitchRow(
            labelRes = if (state.freeTrialAvailable) {
                R.string.pro_enable_free_trial
            } else {
                R.string.pro_choose_plan
            },
            checked = state.freeTrialEnabled,
            onCheckedChange = onFreeTrialEnabledChange,
        )

        HorizontalDivider(
            modifier = Modifier.padding(horizontal = 16.dp),
            thickness = 1.dp,
            color = AppTheme.extendedColors.stroke,
        )

        ProPlanRow(state = state)
    }
}

@Composable
private fun ProPlanSwitchRow(
    labelRes: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.titleSmall.copy(
                fontSize = 15.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onBackground,
            ),
            modifier = Modifier.weight(1f),
        )

        AppSwitch(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun ProPlanRow(state: ProUiState) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ProPlanTimeline()

        Spacer(Modifier.width(14.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(
                text = proPlanRowTitle(state.plan),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    lineHeight = 17.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
            Text(
                text = proPlanRowSubtitle(state),
                style = MaterialTheme.typography.bodySmall.copy(
                    lineHeight = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            if (state.plan == ProPlan.WEEKLY_TRIAL) {
                state.freeTrialPrice?.let { ProPlanPriceText(text = it) }
            }
            state.planPrice?.let { ProPlanPriceText(text = it) }
        }
    }
}

@Composable
private fun ProPlanTimeline() {
    Box(
        modifier = Modifier.size(width = 8.dp, height = 40.dp),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(width = 2.dp, height = 32.dp)
                .background(Brush.verticalGradient(BrandGradient.colors)),
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopCenter)
                .size(8.dp)
                .background(MaterialTheme.colorScheme.primary, CircleShape),
        )
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .size(8.dp)
                .background(MaterialTheme.colorScheme.tertiary, CircleShape),
        )
    }
}

@Composable
private fun ProPlanPriceText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            fontSize = 13.sp,
            lineHeight = 16.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        ),
        textAlign = TextAlign.End,
    )
}
