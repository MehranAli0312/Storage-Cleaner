package com.phone.cleaner.junk.remover.storage.boost.ui.screens.calendar.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick

private val PillShape = RoundedCornerShape(14.dp)
private const val PILL_ALPHA = 0.14f

@Composable
internal fun CalendarSelectAllPill(
    allSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(if (allSelected) R.string.unselect_all else R.string.select_all),
        modifier = modifier
            .padding(end = 16.dp)
            .clip(PillShape)
            .background(MaterialTheme.colorScheme.primary.copy(alpha = PILL_ALPHA))
            .bounceClick(onClick = onClick)
            .padding(horizontal = 13.dp, vertical = 6.dp),
        style = MaterialTheme.typography.labelMedium.copy(
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary,
        ),
        maxLines = 1,
    )
}
