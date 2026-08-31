package com.phone.cleaner.junk.remover.storage.boost.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R

/**
 * The day stepper every screen that reports one day at a time shares.
 *
 * It takes an already-formatted [label] rather than a date, so each feature keeps its own
 * wording and format resource while the control itself stays in one place.
 *
 * Stepping forward is disabled past the current day: a day that has not happened holds no
 * measurements, and a greyed arrow says that more plainly than an empty chart would.
 */
@Composable
fun UsageDateSelector(
    label: String,
    canMoveForward: Boolean,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(19.dp, Alignment.CenterHorizontally),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DateArrow(
            contentDescription = stringResource(R.string.usage_previous_day),
            enabled = true,
            onClick = onPrevious,
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                fontSize = 15.sp,
            ),
        )

        DateArrow(
            contentDescription = stringResource(R.string.usage_next_day),
            enabled = canMoveForward,
            rotated = true,
            onClick = onNext,
        )
    }
}

@Composable
private fun DateArrow(
    contentDescription: String,
    enabled: Boolean,
    onClick: () -> Unit,
    rotated: Boolean = false,
) {
    Icon(
        painter = painterResource(R.drawable.ic_chevron_left),
        contentDescription = contentDescription,
        tint = if (enabled) {
            MaterialTheme.colorScheme.onBackground
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.4f)
        },
        modifier = Modifier
            .size(24.dp)
            .rotate(if (rotated) 180f else 0f)
            .then(if (enabled) Modifier.bounceClick(onClick = onClick) else Modifier),
    )
}
