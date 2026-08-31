package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.annotation.StringRes
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneMetric
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.FixMyPhoneVerification
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.valentinilk.shimmer.shimmer
import java.util.concurrent.TimeUnit

/**
 * What actually changed, measured rather than assumed.
 *
 * Only the metrics that could be read a second time appear here, and a metric that did not
 * move is shown as unchanged instead of being quietly dropped. When nothing moved at all the
 * section says the device cannot confirm a change — never that the problem is fixed.
 */
@Composable
fun FixMyPhoneVerifySection(
    verifications: List<FixMyPhoneVerification>,
    isVerifying: Boolean,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(
                text = stringResource(R.string.fix_verify_title),
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )

            Spacer(Modifier.height(10.dp))

            when {
                isVerifying -> VerifyPlaceholder()

                verifications.isEmpty() -> Text(
                    text = stringResource(R.string.fix_verify_unconfirmed),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                        fontSize = 13.sp,
                    ),
                )

                else -> Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    verifications.forEach { VerificationRow(it) }

                    if (verifications.none { it.changed }) {
                        Text(
                            text = stringResource(R.string.fix_verify_no_change),
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                    .copy(alpha = 0.8f),
                                fontSize = 13.sp,
                            ),
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VerificationRow(verification: FixMyPhoneVerification) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(verification.metric.labelRes()),
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 13.sp,
            ),
            modifier = Modifier.weight(1f),
        )

        Text(
            text = stringResource(
                R.string.fix_verify_before_after,
                verification.metric.format(verification.before),
                verification.metric.format(verification.after),
            ),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.sp,
                color = if (verification.improved) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onBackground
                },
            ),
        )
    }
}

@Composable
private fun VerifyPlaceholder() {
    val shimmer = rememberAppShimmer()

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(2) {
            ShimmerBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(16.dp)
                    .shimmer(shimmer),
            )
        }
    }
}

@StringRes
private fun FixMyPhoneMetric.labelRes(): Int = when (this) {
    FixMyPhoneMetric.FREE_STORAGE -> R.string.fix_metric_free_storage
    FixMyPhoneMetric.BRIGHTNESS -> R.string.fix_metric_brightness
    FixMyPhoneMetric.SCREEN_TIMEOUT -> R.string.fix_metric_screen_timeout
    FixMyPhoneMetric.RUNNING_APPS -> R.string.fix_metric_running_apps
}

/**
 * Each metric printed in its own unit.
 *
 * A screen timeout under a minute is shown in seconds rather than as a rounded-down zero,
 * which would read as the screen never staying on at all.
 */
@Composable
private fun FixMyPhoneMetric.format(value: Long): String = when (this) {
    FixMyPhoneMetric.FREE_STORAGE -> value.formatStorageSize()

    FixMyPhoneMetric.BRIGHTNESS -> stringResource(R.string.fix_value_percent, value.toInt())

    FixMyPhoneMetric.SCREEN_TIMEOUT -> {
        val minutes = TimeUnit.MILLISECONDS.toMinutes(value)
        if (minutes >= 1) {
            stringResource(R.string.fix_value_minutes, minutes.toInt())
        } else {
            stringResource(R.string.fix_value_seconds, TimeUnit.MILLISECONDS.toSeconds(value).toInt())
        }
    }

    FixMyPhoneMetric.RUNNING_APPS -> stringResource(R.string.fix_value_count, value.toInt())
}
