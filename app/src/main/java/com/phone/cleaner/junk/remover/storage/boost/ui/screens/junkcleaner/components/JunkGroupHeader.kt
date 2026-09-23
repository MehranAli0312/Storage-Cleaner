package com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkCategoryGroup
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.home.models.homeStyle
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.junkcleaner.models.hintRes
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize

@Composable
internal fun JunkGroupHeader(
    group: JunkCategoryGroup,
    sizeBytes: Long,
    selection: ToggleableState?,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hint = stringResource(group.hintRes)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 12.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(iconRes = group.homeStyle.glyphRes, palette = group.homeStyle.palette, size = 30.dp)
        Spacer(modifier = Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(group.titleRes),
                style = MaterialTheme.typography.titleMedium.copy(
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
                maxLines = 1,
            )
            Text(
                text = if (sizeBytes > 0L) {
                    stringResource(R.string.junk_group_summary, sizeBytes.formatStorageSize(), hint)
                } else {
                    hint
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
        if (selection != null) {
            Text(
                text = stringResource(
                    if (selection == ToggleableState.On) R.string.junk_deselect_group else R.string.junk_select_group,
                ),
                modifier = Modifier
                    .padding(start = 8.dp)
                    .bounceClick(onClick = onToggle),
                style = MaterialTheme.typography.labelMedium.copy(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary,
                ),
                maxLines = 1,
            )
        }
    }
}
