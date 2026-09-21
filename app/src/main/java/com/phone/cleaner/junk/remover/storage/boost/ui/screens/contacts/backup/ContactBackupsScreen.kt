package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.backup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.domain.contact.model.ContactBackupSummary
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.acceptNavigationClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.backup.components.ContactBackupActionButton
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.backup.components.ContactBackupListCard
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.ContactFeatureMessageState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.ContactPermissionLoadEffect
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.ContactBackupsViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.states.contact.ContactBackupsUiState
import org.koin.androidx.compose.koinViewModel

@Composable
fun ContactBackupsScreen(
    navController: NavHostController,
    viewModel: ContactBackupsViewModel = koinViewModel(),
) {
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current

    ContactPermissionLoadEffect { force ->
        viewModel.load(context)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var backupPendingDelete by remember { mutableStateOf<ContactBackupSummary?>(null) }

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        AppBar(
            text = stringResource(R.string.contact_backups_title),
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
            is ContactBackupsUiState.PermissionRequired -> {
                ContactFeatureMessageState(
                    message = stringResource(R.string.contact_permission_required),
                )
            }

            is ContactBackupsUiState.Error -> {
                ContactFeatureMessageState(message = state.message)
            }

            is ContactBackupsUiState.Content -> {
                if (state.backups.isEmpty()) {
                    MediaEmptyHint(
                        modifier = Modifier.weight(1f),
                        stringResource(R.string.contact_no_backups_found)
                    )
                } else {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 20.dp, vertical = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Text(
                            text = pluralStringResource(
                                R.plurals.contact_backup_count_header,
                                state.backups.size,
                                state.backups.size,
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                        )
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(
                                items = state.backups,
                                key = { it.id },
                                contentType = { "backup" },
                            ) { backup ->
                                ContactBackupListCard(
                                    backup = backup,
                                    isDeleting = state.deletingBackupId == backup.id,
                                    onClick = {
                                        val route = NavRoute.ContactBackupDetailScreenRoute
                                            .createRoute(backup.id)
                                        if (navController.acceptNavigationClick()) {
                                            permissionManager.runWithRoute(route) {
                                                navController.navigate(route)
                                            }
                                        }
                                    },
                                    onDelete = { backupPendingDelete = backup },
                                )
                            }
                        }
                    }
                }

                ContactBackupActionButton(
                    text = stringResource(R.string.contact_create_backup),
                    iconRes = R.drawable.ic_create_backup,
                    enabled = !state.isCreating,
                    loading = state.isCreating,
                    onClick = {
                        if (navController.acceptNavigationClick()) {
                            viewModel.createBackup(context) { backupId ->
                                val route = NavRoute.ContactBackupDetailScreenRoute
                                    .createRoute(backupId)
                                permissionManager.runWithRoute(route) {
                                    navController.navigate(route)
                                }
                            }
                        }
                    },
                )

                Spacer(Modifier.height(20.dp))
            }
        }
    }

    val pendingDelete = backupPendingDelete
    DeleteConfirmationDialog(
        visible = pendingDelete != null,
        title = stringResource(R.string.contact_delete_backup_title),
        message = stringResource(R.string.contact_delete_backup_message),
        countdownSeconds = 0,
        onDismiss = { backupPendingDelete = null },
        onConfirm = {
            backupPendingDelete = null
            pendingDelete?.let { viewModel.deleteBackup(it.id) }
        },
    )
}
