package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components

import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.ui.common.ShimmerBlock
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.model.ContactMenuItem
import com.valentinilk.shimmer.shimmer

@Composable
fun ContactCountText(
    item: ContactMenuItem,
    isCountLoading: Boolean,
    modifier: Modifier = Modifier,
) {
    if (isCountLoading) {
        ShimmerBlock(
            modifier = modifier
                .padding(top = 4.dp)
                .width(88.dp)
                .height(13.dp)
                .shimmer(),
            corner = 4.dp,
        )
    } else {
        Text(
            text = stringResource(item.countLabel.formatRes, item.count),
            modifier = modifier,
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.Medium,
                fontSize = 12.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
        )
    }
}
