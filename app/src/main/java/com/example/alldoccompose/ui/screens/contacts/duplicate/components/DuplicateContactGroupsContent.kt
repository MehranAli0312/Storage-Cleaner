package com.example.alldoccompose.ui.screens.contacts.duplicate.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.contact.model.DuplicateContactGroup
import com.example.alldoccompose.ui.common.KeepOptionCard
import com.example.alldoccompose.ui.screens.contacts.components.duplicate.DuplicateContactGroupHeader
import com.example.alldoccompose.ui.screens.contacts.components.duplicate.DuplicateContactListItem
import com.example.alldoccompose.ui.screens.contacts.components.duplicate.contactGroupCardShape

@Composable
internal fun DuplicateContactGroupsContent(
    modifier: Modifier = Modifier,
    groups: List<DuplicateContactGroup>,
    selectedIds: Set<Long>,
    keepOnePerGroup: Boolean,
    onKeepOnePerGroupChange: (Boolean) -> Unit,
    onToggle: (Long) -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "keep_one_per_group") {
            KeepOptionCard(
                title = stringResource(R.string.contact_keep_one_per_group),
                description = stringResource(R.string.contact_keep_one_per_group_desc),
                checked = keepOnePerGroup,
                onCheckedChange = onKeepOnePerGroupChange,
                shape = contactGroupCardShape(),
            )
        }

        groups.forEachIndexed { index, group ->
            item(key = "group_${group.groupKey}_$index") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = contactGroupCardShape(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                ) {
                    Column {
                        DuplicateContactGroupHeader(
                            title = stringResource(
                                R.string.contact_duplicate_group_header,
                                group.displayLabel,
                                group.count,
                            ),
                        )
                        group.contacts.forEachIndexed { contactIndex, contact ->
                            DuplicateContactListItem(
                                contact = contact,
                                isSelected = contact.id in selectedIds,
                                onToggle = { onToggle(contact.id) },
                            )
                            if (contactIndex < group.contacts.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f),
                                    thickness = 0.5.dp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
