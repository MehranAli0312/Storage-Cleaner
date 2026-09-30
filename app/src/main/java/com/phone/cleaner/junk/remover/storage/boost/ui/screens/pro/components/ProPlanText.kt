package com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.res.stringResource
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ads.ProRestoreResult
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProPlan
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ProUiState
import com.pdfutility.billing.presentation.states.PurchaseResult
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
internal fun proSummaryText(state: ProUiState): String {
    val price = state.planPrice ?: return stringResource(R.string.pro_summary_generic)
    return when (state.plan) {
        ProPlan.WEEKLY_TRIAL -> stringResource(
            R.string.pro_summary_free_trial,
            state.freeTrialDays,
            price,
        )

        ProPlan.WEEKLY -> stringResource(R.string.pro_summary_weekly, price)
        ProPlan.YEARLY -> stringResource(R.string.pro_summary_yearly, price)
        ProPlan.LIFETIME -> stringResource(R.string.pro_summary_lifetime, price)
    }
}

@Composable
internal fun proFooterText(state: ProUiState): String {
    val price = state.planPrice ?: return stringResource(
        if (state.isLoadingProducts) R.string.pro_price_loading else R.string.pro_plan_unavailable,
    )
    return when (state.plan) {
        ProPlan.WEEKLY_TRIAL -> stringResource(
            R.string.pro_footer_free_trial,
            state.freeTrialDays,
            price,
        )

        ProPlan.WEEKLY -> stringResource(R.string.pro_footer_weekly, price)
        ProPlan.YEARLY -> stringResource(R.string.pro_footer_yearly, price)
        ProPlan.LIFETIME -> stringResource(R.string.pro_footer_lifetime, price)
    }
}

@Composable
internal fun proCtaText(plan: ProPlan): String = stringResource(
    if (plan == ProPlan.WEEKLY_TRIAL) R.string.pro_try_for_free else R.string.pro_continue,
)

@Composable
internal fun proPlanRowTitle(plan: ProPlan): String = stringResource(
    when (plan) {
        ProPlan.WEEKLY_TRIAL -> R.string.pro_from_today
        ProPlan.WEEKLY -> R.string.pro_weekly_access
        ProPlan.YEARLY -> R.string.pro_annual
        ProPlan.LIFETIME -> R.string.pro_one_time_payment
    },
)

@Composable
internal fun proPlanRowSubtitle(state: ProUiState): String = when (state.plan) {
    ProPlan.WEEKLY_TRIAL -> stringResource(
        R.string.pro_trial_until,
        rememberFreeTrialEndLabel(state.freeTrialEndMillis),
    )

    ProPlan.WEEKLY -> stringResource(R.string.pro_one_week)
    ProPlan.YEARLY -> stringResource(R.string.pro_one_year)
    ProPlan.LIFETIME -> stringResource(R.string.pro_lifetime)
}

@Composable
internal fun proPurchaseMessage(result: PurchaseResult): String = when (result) {
    is PurchaseResult.Success -> stringResource(R.string.pro_purchase_success)
    PurchaseResult.AlreadyOwned -> stringResource(R.string.pro_purchase_already_owned)
    PurchaseResult.Pending -> stringResource(R.string.pro_purchase_pending)
    PurchaseResult.Cancelled -> stringResource(R.string.pro_purchase_cancelled)
    is PurchaseResult.Error -> stringResource(R.string.pro_purchase_failed, result.message)
}

@Composable
internal fun proRestoreMessage(result: ProRestoreResult): String = when (result) {
    ProRestoreResult.Restored -> stringResource(R.string.pro_restore_success)
    ProRestoreResult.NothingFound -> stringResource(R.string.pro_restore_nothing_found)
    ProRestoreResult.Failed -> stringResource(R.string.pro_restore_failed)
}

@Composable
private fun rememberFreeTrialEndLabel(endMillis: Long): String {
    val pattern = stringResource(R.string.pro_trial_end_date_format)
    return remember(pattern, endMillis) {
        SimpleDateFormat(pattern, Locale.getDefault()).format(Date(endMillis))
    }
}
