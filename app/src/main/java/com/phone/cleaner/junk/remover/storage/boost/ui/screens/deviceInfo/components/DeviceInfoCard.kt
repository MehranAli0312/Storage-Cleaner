package com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.deviceInfo.models.DeviceInfoRowItem

/**
 * The white card every Device Info tab lists its values in.
 *
 * Rows are separated rather than boxed: the divider stops after the last one, so the card
 * ends on the value instead of on a line, as the design has it.
 */
@Composable
internal fun DeviceInfoCard(
    rows: List<DeviceInfoRowItem>,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(15.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Column(modifier = Modifier.padding(6.dp)) {
            rows.forEachIndexed { index, row ->
                DeviceInfoRow(row = row)

                if (index < rows.lastIndex) {
                    HorizontalDivider(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                        thickness = 0.5.dp,
                    )
                }
            }
        }
    }
}

/**
 * Label on the left, value on the right.
 *
 * The value takes whatever width it needs and the label gives way, because values such as
 * an ABI list or a MAC address are long and are the part worth reading in full.
 */
@Composable
private fun DeviceInfoRow(
    row: DeviceInfoRowItem,
    modifier: Modifier = Modifier,
) {
    val textStyle = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp)

    Row(
        modifier = modifier
            .fillMaxWidth()
            // The design's row height is a floor, not a cap: a long value — an ABI list, a
            // camera's capabilities — wraps and grows the row instead of being cut off.
            .heightIn(min = 43.dp)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = stringResource(row.labelRes),
            style = textStyle,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )

        Spacer(Modifier.width(16.dp))

        Text(
            text = row.value ?: stringResource(R.string.value_unavailable),
            style = textStyle.copy(
                color = if (row.value == null) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    textStyle.color
                },
            ),
            textAlign = TextAlign.End,
            maxLines = 3,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
    }
}
