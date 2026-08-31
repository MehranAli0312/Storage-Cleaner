package com.phone.cleaner.junk.remover.storage.boost.ui.screens.components

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.painterResource
import com.phone.cleaner.junk.remover.storage.boost.ui.models.WidgetItem

@Composable
internal fun WidgetCardIcon(item: WidgetItem) {
    Image(
        painter = painterResource(item.iconRes),
        contentDescription = null,
    )
}
