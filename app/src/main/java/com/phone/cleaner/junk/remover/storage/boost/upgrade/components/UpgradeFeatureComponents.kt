package com.phone.cleaner.junk.remover.storage.boost.upgrade.components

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
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.upgrade.PlanPriceInfo

@Composable
internal fun FeatureChecklist() {
    val features = listOf(
        R.string.upgrade_feature_unlimited,
        R.string.upgrade_feature_compress,
        R.string.upgrade_feature_ai,
    )

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        features.forEach { res ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(AppMainColor),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.ic_check_mark),
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp),
                    )
                }
                Spacer(Modifier.width(10.dp))
                Text(
                    text = stringResource(res),
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = MaterialTheme.colorScheme.onBackground,
                )
            }
        }
    }
}

@Composable
internal fun ProValueCard(
    weeklyPrice: PlanPriceInfo,
    yearlyPrice: PlanPriceInfo,
    freeTrialEnabled: Boolean,
    trialDays: Int,
) {
    val colors = MaterialTheme.colorScheme
    val extended = AppTheme.extendedColors
    val priceText = when {
        freeTrialEnabled && weeklyPrice.isAvailable -> {
            stringResource(
                R.string.upgrade_trial_then_price,
                trialDays.coerceAtLeast(3),
                weeklyPrice.displayPrice() + " / week",
            )
        }

        yearlyPrice.isAvailable -> {
            stringResource(R.string.upgrade_just_per_year, yearlyPrice.displayPrice())
        }

        weeklyPrice.isAvailable -> weeklyPrice.displayPrice()
        else -> stringResource(R.string.upgrade_pro_card_features)
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(colors.secondaryContainer)
            .border(1.dp, extended.cardBorder, RoundedCornerShape(16.dp))
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                painter = painterResource(R.drawable.ic_pro),
                contentDescription = null,
                tint = Color.Unspecified,
                modifier = Modifier.size(22.dp),
            )
            Spacer(Modifier.width(8.dp))
            Text(
                text = stringResource(R.string.upgrade_pro_card_title),
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = colors.surface,
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.upgrade_pro_card_features),
            style = MaterialTheme.typography.bodySmall,
            color = colors.onSurface,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = priceText,
            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
            color = colors.onSurface,
        )
    }
}
