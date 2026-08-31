package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.backup.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.BackedUpContact
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactBackupSummary
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.backup.ContactBackupFormatters
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.backup.contactDisplayTitleForBackup
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.duplicate.ContactAvatar

@Composable
internal fun ContactBackupDetailHeader(summary: ContactBackupSummary) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
            text = stringResource(
                R.string.contact_backup_header_subtitle,
                summary.contactCount,
                ContactBackupFormatters.formatBackupTime(summary.createdAtMillis),
            ),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
            ),
        )
    }
}

@Composable
internal fun BackupContactList(
    modifier: Modifier = Modifier,
    contacts: List<BackedUpContact>,
) {
    val sorted = remember(contacts) {
        contacts.sortedBy { contactDisplayTitleForBackup(it).lowercase() }
    }
    val sections = remember(sorted) {
        sorted.groupBy { contact ->
            contactDisplayTitleForBackup(contact).firstOrNull()?.uppercaseChar()?.toString() ?: "#"
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 12.dp),
    ) {
        sections.forEach { (letter, sectionContacts) ->
            item(key = "header_$letter") {
                Text(
                    text = letter,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    style = MaterialTheme.typography.titleSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                )
            }
            itemsIndexed(
                items = sectionContacts,
                key = { index, contact ->
                    "${letter}_${index}_${contactDisplayTitleForBackup(contact)}"
                },
            ) { _, contact ->
                BackupContactRow(contact = contact)
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.08f),
                )
            }
        }
    }
}

@Composable
internal fun BackupContactRow(contact: BackedUpContact) {
    val title = contactDisplayTitleForBackup(contact)
    val subtitle = contact.phones.firstOrNull()
        ?: contact.emails.firstOrNull().orEmpty()

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ContactAvatar(label = title)
        Spacer(modifier = Modifier.size(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    fontSize = 15.sp,
                ),
            )
            if (subtitle.isNotBlank() && subtitle != title) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                    ),
                )
            }
        }
    }
}
