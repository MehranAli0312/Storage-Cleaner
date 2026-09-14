package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.backup

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.backup.components.BackupContactList
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.backup.components.ContactBackupActionButton
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.backup.components.ContactBackupDetailHeader
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.ContactFeatureMessageState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.ContactListShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.ContactBackupDetailViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.states.contact.ContactBackupDetailUiState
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
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier
                        .size(32.dp)
                        .bounceClick { navController.popBackStackOnClick() },
                )
            },
            menuItems = null,
        )

        when (val state = uiState) {
            ContactBackupDetailUiState.Loading -> {
                ContactListShimmer(
                    modifier = Modifier.weight(1f),
                    groupCount = 1,
                    rowsPerGroup = 8,
                )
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
                        if (navController.acceptNavigationClick()) {
                            viewModel.restore(context, backupId) { restored ->
                                if (restored > 0) {
                                    navController.popBackStack()
                                }
                            }
                        }
                    },
                )
            }
        }
    }
}
