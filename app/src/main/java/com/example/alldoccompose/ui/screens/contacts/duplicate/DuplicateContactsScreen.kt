package com.example.alldoccompose.ui.screens.contacts.duplicate

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.contact.model.DuplicateContactGroup
import com.example.alldoccompose.permission.LocalAppPermissionManager
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.navigateToMoreFeatureSuccess
import com.example.alldoccompose.ui.screens.contacts.components.ContactFeatureMessageState
import com.example.alldoccompose.ui.screens.contacts.components.ContactPermissionLoadEffect
import com.example.alldoccompose.ui.screens.contacts.components.ContactScanningProgressBar
import com.example.alldoccompose.ui.screens.contacts.components.duplicate.DuplicateContactGroupHeader
import com.example.alldoccompose.ui.screens.contacts.components.duplicate.DuplicateContactListItem
import com.example.alldoccompose.ui.screens.contacts.components.duplicate.contactGroupCardShape
import com.example.alldoccompose.ui.screens.dialog.DeleteConfirmationDialog
import com.example.alldoccompose.ui.vm.contact.DuplicateContactsViewModel
import com.example.alldoccompose.util.states.contact.DuplicateContactsUiState

private val KeepOneCardColor = Color(0xFFEAF3FF)

@Composable
fun DuplicateContactsScreen(
    navController: NavHostController,
    viewModel: DuplicateContactsViewModel,
    @StringRes screenTitleRes: Int,
    @StringRes emptyMessageRes: Int,
    successCallerRoute: String,
) {
    val context = LocalContext.current
    val permissionManager = LocalAppPermissionManager.current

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
            menuItems = if (allContacts.isNotEmpty()) {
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
                                uncheckedColor = MaterialTheme.colorScheme.outline,
                            ),
                        )
                    }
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
                if (state.isEmpty) {
                    ContactFeatureMessageState(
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
                    navController.navigateToMoreFeatureSuccess(successCallerRoute)
                }
            }
        },
    )
}

@Composable
private fun DuplicateContactGroupsContent(
    modifier: Modifier = Modifier,
    groups: List<DuplicateContactGroup>,
    selectedIds: Set<Long>,
    keepOnePerGroup: Boolean,
    onKeepOnePerGroupChange: (Boolean) -> Unit,
    onToggle: (Long) -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "keep_one_per_group") {
            KeepOnePerGroupCard(
                checked = keepOnePerGroup,
                onCheckedChange = onKeepOnePerGroupChange,
            )
        }

        groups.forEachIndexed { index, group ->
            item(key = "group_${group.groupKey}_$index") {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = contactGroupCardShape(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                ) {
                    Column {
                        DuplicateContactGroupHeader(
                            title = stringResource(
                                R.string.contact_duplicate_group_header,
                                group.displayLabel,
                                group.count,
                            ),
                        )
                        group.contacts.forEachIndexed { contactIndex, contact ->
                            DuplicateContactListItem(
                                contact = contact,
                                isSelected = contact.id in selectedIds,
                                onToggle = { onToggle(contact.id) },
                            )
                            if (contactIndex < group.contacts.lastIndex) {
                                HorizontalDivider(
                                    modifier = Modifier.padding(horizontal = 12.dp),
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.08f),
                                    thickness = 0.5.dp,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KeepOnePerGroupCard(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(contactGroupCardShape())
            .background(KeepOneCardColor)
            .bounceClick { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.contact_keep_one_per_group),
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            )
            Text(
                text = stringResource(R.string.contact_keep_one_per_group_desc),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f),
                ),
                modifier = Modifier.padding(top = 4.dp),
            )
        }
        Checkbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
            checkmarkStroke = Stroke(5f),
            outlineStroke = Stroke(5f),
            colors = CheckboxDefaults.colors(
                checkmarkColor = Color.White,
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = MaterialTheme.colorScheme.outline,
            ),
        )
    }
}
