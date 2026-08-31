package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.list.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactRecord
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.duplicate.DuplicateContactListItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.duplicate.commonShape

@Composable
internal fun ContactFlatListContent(
    modifier: Modifier = Modifier,
    contacts: List<ContactRecord>,
    selectedIds: Set<Long>,
    onToggle: (Long) -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        items(
            items = contacts,
            key = { contact -> contact.id },
            contentType = { "contact" },
        ) { contact ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateItem(),
                shape = commonShape(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
            ) {
                DuplicateContactListItem(
                    contact = contact,
                    isSelected = contact.id in selectedIds,
                    onToggle = { onToggle(contact.id) },
                )
            }
        }
    }
}
