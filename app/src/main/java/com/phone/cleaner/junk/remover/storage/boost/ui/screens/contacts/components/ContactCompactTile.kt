package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.Icon3D
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.common.tileCardSurface
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.model.ContactMenuItem
import com.valentinilk.shimmer.shimmer

private val CompactTileShape = RoundedCornerShape(20.dp)

@Composable
fun ContactCompactTile(
    item: ContactMenuItem,
    isCountLoading: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .bounceClick(onClick = onClick)
            .tileCardSurface(CompactTileShape)
            .padding(14.dp),
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            Icon3D(
                iconRes = item.iconRes,
                palette = item.palette,
            )
            CompactCountPill(
                item = item,
                isCountLoading = isCountLoading,
                modifier = Modifier.align(Alignment.TopEnd),
            )
        }
        Spacer(Modifier.height(8.dp))
        Text(
            text = stringResource(item.titleRes),
            minLines = 2,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp,
                lineHeight = 17.sp,
                color = MaterialTheme.colorScheme.onBackground,
            ),
        )
    }
}

@Composable
private fun CompactCountPill(
    item: ContactMenuItem,
    isCountLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    if (isCountLoading) {
        ShimmerBlock(
            modifier = modifier
                .size(width = 26.dp, height = 20.dp)
                .shimmer(),
            shape = CircleShape,
        )
    } else {
        Text(
            text = item.count.toString(),
            modifier = modifier
                .clip(CircleShape)
                .background(item.palette.end.copy(alpha = 0.14f))
                .padding(horizontal = 8.dp, vertical = 2.dp),
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.sp,
                color = item.palette.end,
            ),
        )
    }
}
