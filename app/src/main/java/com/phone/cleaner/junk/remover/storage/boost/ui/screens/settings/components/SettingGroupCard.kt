package com.phone.cleaner.junk.remover.storage.boost.ui.screens.settings.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.material3.MaterialTheme
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.duplicate.commonShape

@Composable
internal fun SettingGroupCard(content: @Composable () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(commonShape())
            .background(MaterialTheme.colorScheme.secondaryContainer),
    ) {
        content()
    }
}
