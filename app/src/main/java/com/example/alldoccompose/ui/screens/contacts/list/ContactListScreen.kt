package com.example.alldoccompose.ui.screens.contacts.list

import com.example.alldoccompose.ui.theme.AppTheme

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.contact.model.ContactRecord
import com.example.alldoccompose.permission.LocalAppPermissionManager
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.navigateToDeletionSuccess
import com.example.alldoccompose.ui.screens.contacts.components.ContactFeatureMessageState
import com.example.alldoccompose.ui.screens.contacts.components.ContactPermissionLoadEffect
import com.example.alldoccompose.ui.screens.contacts.components.ContactScanningProgressBar
import com.example.alldoccompose.ui.screens.contacts.components.duplicate.DuplicateContactListItem
import com.example.alldoccompose.ui.screens.contacts.components.duplicate.contactGroupCardShape
import com.example.alldoccompose.ui.screens.dialog.DeleteConfirmationDialog
import com.example.alldoccompose.ui.vm.contact.ContactSelectionViewModel
import com.example.alldoccompose.util.states.contact.ContactListUiState

@Composable
fun ContactListScreen(
    navController: NavHostController,
    viewModel: ContactSelectionViewModel,
    @StringRes screenTitleRes: Int,
    @StringRes emptyMessageRes: Int,
    successCallerRoute: String,
) {
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current

    ContactPermissionLoadEffect { force ->
        viewModel.loadContacts(context, force = force)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedIds by viewModel.selectedContactIds.collectAsStateWithLifecycle()

    val contacts = (uiState as? ContactListUiState.Content)?.contacts.orEmpty()
    val selectedCount = selectedIds.size
    val allSelected = contacts.isNotEmpty() && contacts.all { it.id in selectedIds }

    val title = if (selectedCount > 0) {
        stringResource(R.string.n_selected, selectedCount)
    } else {
        stringResource(screenTitleRes)
    }

    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = title,
            navItem = {
                if (selectedCount > 0) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.clear_selection),
                        tint = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.bounceClick { viewModel.clearSelection() },
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_back),
                        contentDescription = stringResource(R.string.back),
                        tint = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.bounceClick { navController.popBackStack() },
                    )
                }
            },
            menuItems = if (contacts.isNotEmpty()) {
                {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.clickable {
                            viewModel.setSelectAll(!allSelected)
                        },
                    ) {
                        Text(
                            text = stringResource(
                                if (allSelected) R.string.unselect_all else R.string.select_all,
                            ),
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.surface,
                            ),
                            modifier = Modifier.padding(end = 5.dp),
                        )
                        Checkbox(
                            checked = allSelected,
                            onCheckedChange = { viewModel.setSelectAll(!allSelected) },
                            checkmarkStroke = Stroke(5f),
                            outlineStroke = Stroke(5f),
                            modifier = Modifier
                                .size(20.dp)
                                .padding(start = 5.dp),
                            colors = CheckboxDefaults.colors(
                                checkmarkColor = Color.White,
                                checkedColor = MaterialTheme.colorScheme.primary,
                                uncheckedColor = AppTheme.extendedColors.checkboxUnchecked,
                            ),
                        )
                    }
                }
            } else {
                null
            },
        )

        val contentState = uiState as? ContactListUiState.Content
        ContactScanningProgressBar(isScanning = contentState?.isScanning == true)

        when (val state = uiState) {
            is ContactListUiState.PermissionRequired -> ContactFeatureMessageState(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.contact_permission_required),
            )

            is ContactListUiState.Error -> ContactFeatureMessageState(
                modifier = Modifier.weight(1f),
                message = state.message,
            )

            is ContactListUiState.Content -> {
                if (state.isEmpty) {
                    ContactFeatureMessageState(
                        modifier = Modifier.weight(1f),
                        message = stringResource(emptyMessageRes),
                    )
                } else {
                    ContactFlatListContent(
                        modifier = Modifier.weight(1f),
                        contacts = state.contacts,
                        selectedIds = selectedIds,
                        onToggle = viewModel::toggleSelection,
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = selectedCount > 0,
            enter = slideInVertically(initialOffsetY = { it }),
            exit = slideOutVertically(targetOffsetY = { it }),
        ) {
            AnimatedButton(
                cornerRadius = 12.dp,
                onClick = { showDeleteDialog = true },
            ) {
                Text(
                    text = stringResource(R.string.contact_delete_selected, selectedCount),
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = Color.White,
                        fontWeight = FontWeight.SemiBold,
                    ),
                )
            }
        }
    }

    DeleteConfirmationDialog(
        visible = showDeleteDialog,
        onDismiss = { showDeleteDialog = false },
        onConfirm = {
            showDeleteDialog = false
            viewModel.deleteSelected(context) { deletedCount ->
                if (deletedCount > 0) {
                    navController.navigateToDeletionSuccess(
                    deletedCount = deletedCount,
                    freedBytes = 0L,
                    callerRoute = successCallerRoute,
                )
                }
            }
        },
    )
}

@Composable
private fun ContactFlatListContent(
    modifier: Modifier = Modifier,
    contacts: List<ContactRecord>,
    selectedIds: Set<Long>,
    onToggle: (Long) -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        items(
            items = contacts,
            key = { contact -> contact.id },
        ) { contact ->
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = contactGroupCardShape(),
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
