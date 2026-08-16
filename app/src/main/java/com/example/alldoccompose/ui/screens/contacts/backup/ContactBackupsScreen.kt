package com.example.alldoccompose.ui.screens.contacts.backup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.MediaEmptyHint
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.screens.contacts.backup.components.ContactBackupActionButton
import com.example.alldoccompose.ui.screens.contacts.backup.components.ContactBackupListCard
import com.example.alldoccompose.ui.screens.contacts.components.ContactFeatureMessageState
import com.example.alldoccompose.ui.screens.contacts.components.ContactPermissionLoadEffect
import com.example.alldoccompose.ui.vm.contact.ContactBackupsViewModel
import com.example.alldoccompose.util.states.contact.ContactBackupsUiState
import org.koin.androidx.compose.koinViewModel

@Composable
fun ContactBackupsScreen(
    navController: NavHostController,
    viewModel: ContactBackupsViewModel = koinViewModel(),
) {
    val context = LocalContext.current

    ContactPermissionLoadEffect { force ->
        viewModel.load(context)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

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
                        .bounceClick { navController.popBackStack() },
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = pluralStringResource(
                                R.plurals.contact_backup_count_header,
                                state.backups.size,
                                state.backups.size,
                            ),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.65f),
                            ),
                        )
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            items(state.backups, key = { it.id }) { backup ->
                                ContactBackupListCard(
                                    backup = backup,
                                    onClick = {
                                        navController.navigate(
                                            NavRoute.ContactBackupDetailScreenRoute.createRoute(
                                                backup.id
                                            ),
                                        )
                                    },
                                )
                            }
                        }
                    }
                }

                ContactBackupActionButton(
                    text = stringResource(R.string.contact_create_backup),
                    iconRes = R.drawable.ic_add_widget,
                    enabled = !state.isCreating,
                    loading = state.isCreating,
                    onClick = {
                        viewModel.createBackup(context) { backupId ->
                            navController.navigate(
                                NavRoute.ContactBackupDetailScreenRoute.createRoute(backupId),
                            )
                        }
                    },
                )
            }
        }
    }
}
