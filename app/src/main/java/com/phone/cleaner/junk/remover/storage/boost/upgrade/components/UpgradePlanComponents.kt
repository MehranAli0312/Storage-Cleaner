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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.upgrade.data.BestOfferGreen
import com.phone.cleaner.junk.remover.storage.boost.upgrade.data.TrialBadgeGreen

@Composable
internal fun FreeTrialToggle(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extended = AppTheme.extendedColors

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(colors.secondaryContainer)
            .border(1.dp, extended.cardBorder, RoundedCornerShape(14.dp))
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(R.string.upgrade_free_trial_enabled),
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = colors.surface,
        )
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = AppMainColor,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = extended.stroke,
            ),
        )
    }
}

@Composable
internal fun BillingTimeline(
    trialDays: Int,
    trialEndLabel: String,
    priceLabel: String,
) {
    val colors = MaterialTheme.colorScheme

    Column(modifier = Modifier.fillMaxWidth()) {
        TimelineRow(
            label = stringResource(R.string.upgrade_from_today),
            trailing = {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .background(TrialBadgeGreen)
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        Text(
                            text = stringResource(R.string.upgrade_days_free, trialDays),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = stringResource(R.string.upgrade_price_zero),
                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                        color = colors.surface,
                    )
                }
            },
            showConnector = true,
        )
        TimelineRow(
            label = stringResource(R.string.upgrade_to_date, trialEndLabel),
            trailing = {
                Text(
                    text = priceLabel.ifEmpty { "â€”" },
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = colors.surface,
                )
            },
            showConnector = false,
        )
    }
}

@Composable
private fun TimelineRow(
    label: String,
    trailing: @Composable () -> Unit,
    showConnector: Boolean,
) {
    val colors = MaterialTheme.colorScheme
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.Top,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.width(16.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(colors.surface)
            )
            if (showConnector) {
                Box(
                    modifier = Modifier
                        .width(1.5.dp)
                        .height(28.dp)
                        .background(colors.surface.copy(alpha = 0.35f))
                )
            }
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = colors.surface,
            modifier = Modifier.weight(1f),
        )
        trailing()
    }
}

@Composable
internal fun PlanOptionCard(
    title: String,
    primaryPrice: String,
    secondaryPrice: String?,
    selected: Boolean,
    showBestOffer: Boolean,
    accentPrice: Boolean = false,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val extended = AppTheme.extendedColors
    val borderColor = if (selected) colors.surface else extended.cardBorder
    val borderWidth = if (selected) 2.dp else 1.dp

    Box(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .border(borderWidth, borderColor, RoundedCornerShape(14.dp))
                .background(colors.secondaryContainer)
                .bounceClick(onClick = onClick)
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(20.dp)
                    .border(
                        width = 2.dp,
                        color = if (selected) colors.surface else colors.onSurface,
                        shape = CircleShape,
                    ),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(CircleShape)
                            .background(colors.surface)
                    )
                }
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = colors.surface,
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = primaryPrice,
                    style = MaterialTheme.typography.bodySmall,
                    color = if (accentPrice) AppMainColor else colors.onSurface,
                )
            }

            if (!secondaryPrice.isNullOrBlank()) {
                Text(
                    text = secondaryPrice,
                    style = MaterialTheme.typography.labelSmall,
                    color = AppMainColor,
                )
            }
        }

        if (showBestOffer) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = (-10).dp, y = (-10).dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(BestOfferGreen)
                    .padding(horizontal = 8.dp, vertical = 3.dp),
            ) {
                Text(
                    text = stringResource(R.string.upgrade_best_offer),
                    color = Color.White,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }
    }
}

@Composable
internal fun FooterLink(text: String, onClick: () -> Unit) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall.copy(
            textDecoration = TextDecoration.Underline,
        ),
        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f),
        modifier = Modifier.bounceClick(onClick = onClick),
    )
}
