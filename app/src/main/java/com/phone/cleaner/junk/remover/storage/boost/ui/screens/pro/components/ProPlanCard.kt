package com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProPlan
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppSwitch
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ProUiState

@Composable
internal fun ProPlanCard(
    state: ProUiState,
    onFreeTrialEnabledChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        ProPlanSwitchRow(
            labelRes = if (state.freeTrialAvailable) {
                R.string.pro_enable_free_trial
            } else {
                R.string.pro_choose_plan
            },
            checked = state.freeTrialEnabled,
            onCheckedChange = onFreeTrialEnabledChange,
        )

        Spacer(Modifier.height(16.dp))

        ProPlanRow(state = state)
    }
}

@Composable
private fun ProPlanSwitchRow(
    labelRes: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val shape = RoundedCornerShape(9.dp)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(56.dp)
            .background(MaterialTheme.colorScheme.secondaryContainer, shape)
            .border(1.dp, MaterialTheme.colorScheme.onPrimary, shape)
            .padding(horizontal = 16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelLarge.copy(
                fontSize = 13.sp,
                color = MaterialTheme.colorScheme.surface,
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
            .height(47.dp)
            .padding(horizontal = 16.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Image(
            painter = painterResource(R.drawable.pro_vertical_line),
            contentDescription = null,
            modifier = Modifier.size(width = 8.dp, height = 36.dp),
        )

        Spacer(Modifier.width(16.dp))

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text(
                text = proPlanRowTitle(state.plan),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 14.sp,
                    lineHeight = 16.8.sp,
                    color = MaterialTheme.colorScheme.surface,
                ),
            )
            Text(
                text = proPlanRowSubtitle(state),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    lineHeight = 14.4.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                ),
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (state.plan == ProPlan.WEEKLY_TRIAL) {
                state.freeTrialPrice?.let { ProPlanPriceText(text = it) }
            }
            state.planPrice?.let { ProPlanPriceText(text = it) }
        }
    }
}

@Composable
private fun ProPlanPriceText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelLarge.copy(
            fontSize = 12.sp,
            lineHeight = 14.4.sp,
            color = MaterialTheme.colorScheme.onSurface,
        ),
        textAlign = TextAlign.End,
    )
}
