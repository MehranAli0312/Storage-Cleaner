package com.phone.cleaner.junk.remover.storage.boost.ui.screens.pro.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.ProPlan
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.LottieView
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.ProUiState

@Composable
internal fun ProBottomCta(
    state: ProUiState,
    onContinue: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = proFooterText(state),
            style = MaterialTheme.typography.labelMedium.copy(
                fontSize = 12.sp,
                lineHeight = 16.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(10.dp))

        AppButton(
            text = proCtaText(state.plan),
            onClick = { if (state.canPurchase) onContinue() },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp),
            useGradient = !state.isPlanUnavailable,
            containerColor = MaterialTheme.colorScheme.onSurfaceVariant,
            cornerRadius = 28.dp,
            horizontalPadding = 16.dp,
            verticalPadding = 14.dp,
            textStyle = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 16.sp,
            ),
            enabled = !state.isPurchasing && !state.isLoadingProducts,
            trailingContent = {
                LottieView(
                    animationRes = R.raw.pro_button_right_arrow,
                    modifier = Modifier.size(24.dp),
                )
            },
        )

        Spacer(Modifier.height(12.dp))

        ProBottomNote(plan = state.plan)
    }
}

@Composable
private fun ProBottomNote(plan: ProPlan) {
    when (plan) {
        ProPlan.WEEKLY_TRIAL -> Row(verticalAlignment = Alignment.CenterVertically) {
            Image(
                painter = painterResource(R.drawable.ic_no_payment_badge),
                contentDescription = null,
                modifier = Modifier.size(14.dp),
            )
            Spacer(Modifier.width(4.dp))
            ProNoteText(text = stringResource(R.string.pro_no_payment_now))
        }

        ProPlan.WEEKLY, ProPlan.YEARLY -> ProNoteText(
            text = stringResource(R.string.pro_auto_renewal_note),
        )

        ProPlan.LIFETIME -> ProNoteText(
            text = stringResource(R.string.pro_lifetime_note),
            fontSize = 10.sp,
            fontWeight = FontWeight.Medium,
        )
    }
}

@Composable
private fun ProNoteText(
    text: String,
    fontSize: TextUnit = 11.sp,
    fontWeight: FontWeight = FontWeight.Normal,
) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = fontSize,
            fontWeight = fontWeight,
            lineHeight = 16.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
        textAlign = TextAlign.Center,
    )
}
