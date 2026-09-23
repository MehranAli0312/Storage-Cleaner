package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.model.ContactMenuItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.model.ContactMenuSection
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.model.ContactSectionStyle

@Composable
fun ContactMenuSectionContent(
    section: ContactMenuSection,
    isCountLoading: Boolean,
    onItemClick: (ContactMenuItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    when (section.style) {
        ContactSectionStyle.GroupedList -> ContactGroupedList(
            items = section.items,
            isCountLoading = isCountLoading,
            onItemClick = onItemClick,
            modifier = modifier,
        )

        ContactSectionStyle.CompactGrid,
        ContactSectionStyle.FeaturedGrid -> Row(
            modifier = modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),
            horizontalArrangement = Arrangement.spacedBy(11.dp),
        ) {
            section.items.forEach { item ->
                val tileModifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                if (section.style == ContactSectionStyle.CompactGrid) {
                    ContactCompactTile(
                        item = item,
                        isCountLoading = isCountLoading,
                        onClick = { onItemClick(item) },
                        modifier = tileModifier,
                    )
                } else {
                    ContactFeaturedTile(
                        item = item,
                        isCountLoading = isCountLoading,
                        onClick = { onItemClick(item) },
                        modifier = tileModifier,
                    )
                }
            }
        }
    }
}
