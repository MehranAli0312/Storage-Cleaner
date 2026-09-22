package com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.duplicate

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.ContactFeatureMessageState
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.ContactListShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.ContactPermissionLoadEffect
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.components.ContactScanningProgressBar
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.contacts.duplicate.components.DuplicateContactGroupsContent
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.contact.DuplicateContactsViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.states.contact.DuplicateContactsUiState

@Composable
fun DuplicateContactsScreen(
    navController: NavHostController,
    viewModel: DuplicateContactsViewModel,
    @StringRes screenTitleRes: Int,
    @StringRes emptyMessageRes: Int,
) {
    val context = LocalContext.current

    ContactPermissionLoadEffect { force ->
        viewModel.loadDuplicates(context, force = force)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val selectedIds by viewModel.selectedContactIds.collectAsStateWithLifecycle()
    val keepOnePerGroup by viewModel.keepOnePerGroup.collectAsStateWithLifecycle()

    val groups = (uiState as? DuplicateContactsUiState.Content)?.groups.orEmpty()
    val allContacts = groups.flatMap { it.contacts }
    val selectedCount = selectedIds.size
    val allSelected = allContacts.isNotEmpty() && allContacts.all { it.id in selectedIds }

    val title = if (selectedCount > 0) {
        stringResource(R.string.n_selected, selectedCount)
    } else {
        stringResource(screenTitleRes)
    }

    var showDeleteDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = title,
            navItem = {
                if (selectedCount > 0) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.clear_selection),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.bounceClick { viewModel.clearSelection() },
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.ic_back),
                        contentDescription = stringResource(R.string.back),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.bounceClick { navController.popBackStackOnClick() },
                    )
                }
            },
            menuItems = if (allContacts.isNotEmpty()) {
                {
                    SelectAllAction(
                        allSelected = allSelected,
                        onToggle = { viewModel.setSelectAll(!allSelected) },
                    )
                }
            } else {
                null
            },
        )

        val contentState = uiState as? DuplicateContactsUiState.Content
        ContactScanningProgressBar(isScanning = contentState?.isScanning == true)

        when (val state = uiState) {
            is DuplicateContactsUiState.PermissionRequired -> ContactFeatureMessageState(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.contact_permission_required),
            )

            is DuplicateContactsUiState.Error -> ContactFeatureMessageState(
                modifier = Modifier.weight(1f),
                message = state.message,
            )

            is DuplicateContactsUiState.Content -> {
                if (state.groups.isEmpty() && state.isScanning) {
                    ContactListShimmer(modifier = Modifier.weight(1f))
                } else if (state.isEmpty) {
                    MediaEmptyHint(
                        modifier = Modifier.weight(1f),
                        message = stringResource(emptyMessageRes),
                    )
                } else {
                    DuplicateContactGroupsContent(
                        modifier = Modifier.weight(1f),
                        groups = state.groups,
                        selectedIds = selectedIds,
                        keepOnePerGroup = keepOnePerGroup,
                        onKeepOnePerGroupChange = viewModel::setKeepOnePerGroup,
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
        Spacer(modifier = Modifier.height(20.dp))
    }

    DeleteConfirmationDialog(
        visible = showDeleteDialog,
        onDismiss = { showDeleteDialog = false },
        onConfirm = {
            showDeleteDialog = false
            viewModel.deleteSelected(context) { deletedCount ->
                if (deletedCount > 0) {
                    navController.navigateToSuccess(
                        deletedCount = deletedCount,
                        freedBytes = 0L,
                        callerRoute = NavRoute.ContactsScreenRoute.route,
                    )
                }
            }
        },
    )
}
