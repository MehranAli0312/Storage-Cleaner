package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.TileArrowBadge
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.model.ContactMenuItem
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppMainColor
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

private val GroupedListShape = RoundedCornerShape(22.dp)
private val ListIconSize = 44.dp
private val ListIconSpacing = 12.dp
private val ListHorizontalPadding = 14.dp

@Composable
fun ContactGroupedList(
    items: List<ContactMenuItem>,
    isCountLoading: Boolean,
    onItemClick: (ContactMenuItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .tileCardSurface(GroupedListShape),
    ) {
        items.forEachIndexed { index, item ->
            if (index > 0) {
                HorizontalDivider(
                    modifier = Modifier.padding(
                        start = ListHorizontalPadding + ListIconSize + ListIconSpacing,
                        end = ListHorizontalPadding,
                    ),
                    thickness = 1.dp,
                    color = AppTheme.extendedColors.stroke,
                )
            }
            ContactListRow(
                item = item,
                isCountLoading = isCountLoading,
                onClick = { onItemClick(item) },
            )
        }
    }
}

@Composable
private fun ContactListRow(
    item: ContactMenuItem,
    isCountLoading: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .bounceClick(onClick = onClick)
            .padding(horizontal = ListHorizontalPadding, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon3D(
            iconRes = item.iconRes,
            palette = item.palette,
            size = ListIconSize,
        )
        Spacer(Modifier.width(ListIconSpacing))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(item.titleRes),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onBackground,
                ),
            )
            ContactCountText(
                item = item,
                isCountLoading = isCountLoading,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
        Spacer(Modifier.width(8.dp))
        TileArrowBadge(tint = AppMainColor)
    }
}
