package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components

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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.featureNameRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.labelRes
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.data.titleText
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor

/**
 * One numbered step: what was found, what to do about it, and where that will take the user.
 *
 * The destination is named on the card rather than left as a surprise — a step that quietly
 * jumps into another feature is exactly what this flow exists to spare the user. Any further
 * ways to tackle the same finding sit underneath as alternatives, so the numbered line stays
 * one thing to do rather than a second menu.
 */
@Composable
fun FixMyPhonePlanStepCard(
    step: FixMyPhonePlanStep,
    onAction: (FixMyPhoneAction) -> Unit,
    modifier: Modifier = Modifier,
) {
    val alternatives = step.finding.actions.drop(1)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .bounceClick { onAction(step.action) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(28.dp)
                        .background(AppMainColor, CircleShape),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = step.order.toString(),
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimary,
                        ),
                    )
                }

                Spacer(Modifier.width(12.dp))

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = step.finding.titleText(),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                        ),
                    )
                    Text(
                        text = stringResource(step.action.target.labelRes),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = MaterialTheme.colorScheme.onBackground,
                        ),
                    )
                    Text(
                        text = stringResource(
                            R.string.fix_plan_opens,
                            stringResource(step.action.target.featureNameRes),
                        ),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontSize = 12.sp,
                        ),
                    )
                }

                Spacer(Modifier.width(10.dp))

                Icon(
                    painter = painterResource(R.drawable.ic_arrow_forward),
                    contentDescription = null,
                    tint = AppMainColor,
                    modifier = Modifier.size(18.dp),
                )
            }

            if (alternatives.isNotEmpty()) {
                Spacer(Modifier.height(12.dp))

                Text(
                    text = stringResource(R.string.fix_plan_other_ways),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                        fontSize = 12.sp,
                    ),
                )

                Spacer(Modifier.height(6.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    alternatives.forEach { action ->
                        Text(
                            text = stringResource(action.target.labelRes),
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary,
                                fontSize = 13.sp,
                            ),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .border(
                                    width = 1.dp,
                                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.35f),
                                    shape = RoundedCornerShape(50),
                                )
                                .click { onAction(action) }
                                .padding(horizontal = 14.dp, vertical = 7.dp),
                        )
                    }
                }
            }
        }
    }
}
