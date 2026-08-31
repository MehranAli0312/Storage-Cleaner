package com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.util.SpeedDisplay

/**
 * A caption over a figure, as the Processor and Network headers show their readings.
 *
 * The unit is set smaller than the number it follows, so the figure reads first — which
 * is what the design does and what makes a row of three comparable at a glance.
 */
@Composable
internal fun DeviceInfoStat(
    @StringRes labelRes: Int,
    reading: SpeedDisplay?,
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int? = null,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (iconRes != null) {
            Image(
                painter = painterResource(iconRes),
                contentDescription = null,
                modifier = Modifier.size(32.dp),
            )
            Spacer(Modifier.width(12.dp))
        }

        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Text(
                text = stringResource(labelRes),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
            )

            Text(
                text = readingText(reading),
                style = MaterialTheme.typography.titleSmall.copy(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold,
                ),
                maxLines = 1,
            )
        }
    }
}

/** The divider the design sets between neighbouring stats. */
@Composable
internal fun DeviceInfoStatDivider(modifier: Modifier = Modifier) {
    VerticalDivider(
        modifier = modifier.height(37.dp),
        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
        thickness = 0.5.dp,
    )
}

@Composable
private fun readingText(reading: SpeedDisplay?) = buildAnnotatedString {
    if (reading == null) {
        append(stringResource(R.string.value_unavailable))
        return@buildAnnotatedString
    }

    append(reading.value)

    if (reading.unit.isNotEmpty()) {
        withStyle(SpanStyle(fontSize = 11.sp, fontWeight = FontWeight.Normal)) {
            append(" ")
            append(reading.unit)
        }
    }
}
