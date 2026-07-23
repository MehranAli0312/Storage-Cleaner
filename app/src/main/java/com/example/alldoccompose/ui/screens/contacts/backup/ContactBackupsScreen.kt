package com.example.alldoccompose.ui.screens.contacts.backup

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.contact.model.ContactBackupSummary
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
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
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = stringResource(R.string.contact_backups_title),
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
                    ContactBackupsEmptyState(modifier = Modifier.weight(1f))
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
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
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
                                            NavRoute.ContactBackupDetailScreenRoute.createRoute(backup.id),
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

@Composable
private fun ContactBackupsEmptyState(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(
                painter = painterResource(R.drawable.ic_speed_upload),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.35f),
                modifier = Modifier.size(72.dp),
            )
            Spacer(Modifier.height(16.dp))
            Text(
                text = stringResource(R.string.contact_no_backups_found),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                ),
            )
        }
    }
}

@Composable
private fun ContactBackupListCard(
    backup: ContactBackupSummary,
    onClick: () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = ContactBackupFormatters.formatBackupDate(backup.createdAtMillis),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.surface,
                    ),
                )
                Text(
                    text = stringResource(
                        R.string.contact_backup_contacts_count,
                        backup.contactCount,
                    ),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                    ),
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Icon(
                    painter = painterResource(R.drawable.ic_setting_chevron),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = ContactBackupFormatters.formatBackupTime(backup.createdAtMillis),
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                        fontSize = 12.sp,
                    ),
                )
            }
        }
    }
}

@Composable
fun ContactBackupActionButton(
    text: String,
    iconRes: Int,
    enabled: Boolean,
    loading: Boolean,
    onClick: () -> Unit,
) {
    AnimatedButton(
        cornerRadius = 14.dp,
        enabled = enabled && !loading,
        onClick = onClick,
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = MaterialTheme.colorScheme.surface,
                strokeWidth = 2.dp,
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Icon(
                    painter = painterResource(iconRes),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.size(22.dp),
                )
                Text(
                    text = text,
                    modifier = Modifier.padding(start = 8.dp),
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.surface,
                    ),
                )
            }
        }
    }
}
