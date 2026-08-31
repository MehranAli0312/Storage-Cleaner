package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.duplicate.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.DuplicateContactGroup
import com.phone.cleaner.junk.remover.storage.boost.ui.common.KeepOptionCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.duplicate.DuplicateContactGroupHeader
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.duplicate.DuplicateContactListItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.duplicate.commonShape
import com.phone.cleaner.junk.remover.storage.boost.ui.theme.AppTheme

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
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 20.dp),
        verticalArrangement = Arrangement.spacedBy(22.dp),
    ) {
        item(key = "keep_one_per_group") {
            KeepOptionCard(
                title = stringResource(R.string.contact_keep_one_per_group),
                description = stringResource(R.string.contact_keep_one_per_group_desc),
                checked = keepOnePerGroup,
                onCheckedChange = onKeepOnePerGroupChange,
            )
        }

        groups.forEachIndexed { index, group ->
            item(key = "group_${group.groupKey}_$index", contentType = "contact_group") {
                Column(
                    modifier = Modifier.animateItem(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    DuplicateContactGroupHeader(
                        title = stringResource(
                            R.string.contact_duplicate_group_header,
                            group.displayLabel,
                            group.count,
                        ),
                    )

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = commonShape(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer,
                        ),
                        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    ) {
                        Column {
                            group.contacts.forEachIndexed { contactIndex, contact ->
                                DuplicateContactListItem(
                                    contact = contact,
                                    isSelected = contact.id in selectedIds,
                                    onToggle = { onToggle(contact.id) },
                                )
                                if (contactIndex < group.contacts.lastIndex) {
                                    HorizontalDivider(
                                        color = AppTheme.extendedColors.cardBorder,
                                        thickness = 1.dp,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
