package com.example.alldoccompose.ui.screens.contacts.backup

import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.contact.model.BackedUpContact
import com.example.alldoccompose.domain.contact.model.ContactBackupSummary
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.screens.contacts.components.ContactFeatureMessageState
import com.example.alldoccompose.ui.screens.contacts.backup.contactDisplayTitleForBackup
import com.example.alldoccompose.ui.screens.contacts.components.duplicate.ContactAvatar
import com.example.alldoccompose.ui.vm.contact.ContactBackupDetailViewModel
import com.example.alldoccompose.util.states.contact.ContactBackupDetailUiState
import org.koin.androidx.compose.koinViewModel

@Composable
fun ContactBackupDetailScreen(
    navController: NavHostController,
    backupId: String,
    viewModel: ContactBackupDetailViewModel = koinViewModel(),
) {
    val context = LocalContext.current

    LaunchedEffect(backupId) {
        viewModel.load(context, backupId)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = when (val state = uiState) {
                is ContactBackupDetailUiState.Content ->
                    ContactBackupFormatters.formatBackupDate(state.summary.createdAtMillis)

                else -> stringResource(R.string.contact_backup_contacts)
            },
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier
                        .size(32.dp)
                        .bounceClick { navController.popBackStack() },
                )
            },
            menuItems = null,
        )

        when (val state = uiState) {
            ContactBackupDetailUiState.Loading -> {
                Column(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }

            ContactBackupDetailUiState.PermissionRequired -> {
                ContactFeatureMessageState(
                    message = stringResource(R.string.contact_permission_required),
                )
            }

            ContactBackupDetailUiState.NotFound -> {
                ContactFeatureMessageState(
                    message = stringResource(R.string.contact_backup_not_found),
                )
            }

            is ContactBackupDetailUiState.Error -> {
                ContactFeatureMessageState(message = state.message)
            }

            is ContactBackupDetailUiState.Content -> {
                ContactBackupDetailHeader(summary = state.summary)
                BackupContactList(
                    modifier = Modifier.weight(1f),
                    contacts = state.contacts,
                )
                ContactBackupActionButton(
                    text = stringResource(R.string.contact_restore_backup),
                    iconRes = R.drawable.ic_speed_upload,
                    enabled = state.contacts.isNotEmpty(),
                    loading = state.isRestoring,
                    onClick = {
                        viewModel.restore(context, backupId) { restored ->
                            if (restored > 0) {
                                navController.popBackStack()
                            }
                        }
                    },
                )
            }
        }
    }
}

@Composable
private fun ContactBackupDetailHeader(summary: ContactBackupSummary) {
    Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
        Text(
            text = stringResource(
                R.string.contact_backup_header_subtitle,
                summary.contactCount,
                ContactBackupFormatters.formatBackupTime(summary.createdAtMillis),
            ),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
            ),
        )
    }
}

@Composable
private fun BackupContactList(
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
                        color = MaterialTheme.colorScheme.surface,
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
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                )
            }
        }
    }
}

@Composable
private fun BackupContactRow(contact: BackedUpContact) {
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
                    color = MaterialTheme.colorScheme.surface,
                    fontSize = 15.sp,
                ),
            )
            if (subtitle.isNotBlank() && subtitle != title) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    ),
                )
            }
        }
    }
}

