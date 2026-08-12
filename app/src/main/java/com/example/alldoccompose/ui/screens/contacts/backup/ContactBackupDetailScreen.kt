package com.example.alldoccompose.ui.screens.contacts.backup

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.screens.contacts.backup.components.BackupContactList
import com.example.alldoccompose.ui.screens.contacts.backup.components.ContactBackupActionButton
import com.example.alldoccompose.ui.screens.contacts.backup.components.ContactBackupDetailHeader
import com.example.alldoccompose.ui.screens.contacts.components.ContactFeatureMessageState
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
                    tint = MaterialTheme.colorScheme.onBackground,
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
