package com.phone.cleaner.junk.remover.storage.boost.ui.screens.fix.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.FixMyPhoneMetric
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.rememberAppShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DGlyphFit
import com.phone.cleaner.junk.remover.storage.boost.ui.models.Icon3DPalette
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.states.FixMyPhoneVerification
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.GrayGeneric
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.Green
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.valentinilk.shimmer.shimmer
import java.util.concurrent.TimeUnit

private val VerifyShape = RoundedCornerShape(24.dp)
private val VerifyBandHeight = 84.dp

@Composable
fun FixMyPhoneVerifySection(
    verifications: List<FixMyPhoneVerification>,
    isVerifying: Boolean,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(VerifyShape)
            .drawBehind {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(Green.copy(alpha = 0.1f), Color.Transparent),
                        endY = VerifyBandHeight.toPx(),
                    ),
                )
            }
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon3D(
                iconRes = R.drawable.ic_fix_glyph_verified,
                palette = Icon3DPalette.Mint,
                size = 48.dp,
                glyphFit = Icon3DGlyphFit.FullFace,
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.fix_verify_title),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 18.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                )
                Text(
                    text = stringResource(R.string.fix_verify_subtitle),
                    modifier = Modifier.padding(top = 2.dp),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Normal,
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
                )
            }
        }

        Spacer(Modifier.height(14.dp))

        when {
            isVerifying -> VerifyPlaceholder()

            verifications.isEmpty() -> VerifyNote(R.string.fix_verify_unconfirmed)

            else -> Column {
                verifications.forEachIndexed { index, verification ->
                    if (index > 0) {
                        HorizontalDivider(thickness = 1.dp, color = AppTheme.extendedColors.stroke)
                    }
                    VerificationRow(verification)
                }
                if (verifications.none { it.changed }) {
                    VerifyNote(R.string.fix_verify_no_change, Modifier.padding(top = 8.dp))
                }
            }
        }
    }
}

@Composable
private fun VerificationRow(verification: FixMyPhoneVerification) {
    val valueColor = when {
        verification.improved -> Green
        verification.changed -> MaterialTheme.colorScheme.onBackground
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(verification.metric.labelRes()),
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 13.5.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
        )
        Text(
            text = stringResource(
                R.string.fix_verify_before_after,
                verification.metric.format(verification.before),
                verification.metric.format(verification.after),
            ),
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 13.sp,
                color = valueColor,
            ),
        )
        when {
            verification.improved -> StatusPill(R.string.fix_verify_improved, Green)
            !verification.changed -> StatusPill(R.string.fix_verify_unchanged, GrayGeneric)
        }
    }
}

@Composable
private fun StatusPill(@StringRes textRes: Int, tint: Color) {
    Text(
        text = stringResource(textRes),
        modifier = Modifier
            .padding(start = 10.dp)
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.12f))
            .padding(horizontal = 10.dp, vertical = 4.dp),
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.ExtraBold,
            fontSize = 11.sp,
            color = tint,
        ),
    )
}

@Composable
private fun VerifyNote(@StringRes textRes: Int, modifier: Modifier = Modifier) {
    Text(
        text = stringResource(textRes),
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall.copy(
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 17.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        ),
    )
}

@Composable
private fun VerifyPlaceholder() {
    val shimmer = rememberAppShimmer()

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(2) {
            ShimmerBlock(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(18.dp)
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
