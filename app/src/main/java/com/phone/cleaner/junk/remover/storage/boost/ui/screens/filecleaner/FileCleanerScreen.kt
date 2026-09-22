package com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner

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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateSet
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
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.FileCleanerFilterRow
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.components.FileCleanerEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.components.FileCleanerList
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.components.FileCleanerListShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.data.documentItems
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AllDocumentViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.CleanerSortOption
import com.phone.cleaner.junk.remover.storage.boost.util.DocumentTypeFilterOption
import com.phone.cleaner.junk.remover.storage.boost.util.filteredByDocumentType
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import com.phone.cleaner.junk.remover.storage.boost.util.sortedByCleanerOption
import com.phone.cleaner.junk.remover.storage.boost.util.states.AllDocumentsExtractionState
import androidx.compose.foundation.lazy.rememberLazyListState
import org.koin.androidx.compose.koinViewModel

@Composable
fun FileCleanerScreen(
    navController: NavHostController,
    vm: AllDocumentViewModel = koinViewModel(),
) {
    val context = LocalContext.current

    val permissionUiState by LocalAppPermissionManager.current.uiState
        .collectAsStateWithLifecycle()
    val hasPermission = permissionUiState.isGranted(AppPermission.AllFilesAccess)

    LaunchedEffect(hasPermission) {
        vm.getAllDocuments(context)
    }

    val state by vm.documentsState.collectAsStateWithLifecycle()

    val allItems = state.documentItems()
    var sortOption by remember { mutableStateOf(CleanerSortOption.SIZE) }
    var typeFilter by remember { mutableStateOf(DocumentTypeFilterOption.ALL) }
    val listState = rememberLazyListState()
    val filteredItems = remember(allItems, typeFilter) {
        allItems.filteredByDocumentType(
            option = typeFilter,
            typeSelector = { it.documentType },
        )
    }
    val sortedItems = remember(filteredItems, sortOption) {
        filteredItems.sortedByCleanerOption(
            option = sortOption,
            sizeSelector = { it.sizeInBytes },
            dateSelector = { it.dateModifiedRaw },
        )
    }

    LaunchedEffect(sortOption, typeFilter) {
        listState.scrollToItem(0)
    }

    val selectedPaths = remember { SnapshotStateSet<String>() }

    LaunchedEffect(sortedItems) {
        val validPaths = sortedItems.map { it.path }.toHashSet()
        selectedPaths.retainAll(validPaths)
    }

    val selectedCount = selectedPaths.size
    val totalSelectedBytes = sortedItems.filter { it.path in selectedPaths }.sumOf { it.sizeInBytes }
    val allSelected = sortedItems.isNotEmpty() && sortedItems.all { it.path in selectedPaths }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val screenTitle = if (selectedCount > 0)
        stringResource(R.string.n_selected, selectedCount)
    else
        stringResource(R.string.file_cleaner)

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        AppBar(
            text = screenTitle,
            navItem = {
                if (selectedCount > 0) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.clear_selection),
                        tint = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.bounceClick { selectedPaths.clear() },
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
            menuItems = if (sortedItems.isNotEmpty()) {
                {
                    SelectAllAction(
                        allSelected = allSelected,
                        onToggle = {
                            if (allSelected) {
                                selectedPaths.removeAll(sortedItems.map { it.path }.toHashSet())
                            } else {
                                selectedPaths.addAll(sortedItems.map { it.path })
                            }
                        },
                    )
                }
            } else {
                null
            },
        )

        when (val documentsState = state) {
            is AllDocumentsExtractionState.Loading ->
                FileCleanerListShimmer(modifier = Modifier.weight(1f))

            is AllDocumentsExtractionState.PermissionRequired -> MediaEmptyHint(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.storage_permission_required_files),
            )

            is AllDocumentsExtractionState.Error -> MediaEmptyHint(
                modifier = Modifier.weight(1f),
                message = documentsState.message,
            )

            is AllDocumentsExtractionState.Complete -> if (allItems.isEmpty()) {
                FileCleanerEmptyHint(modifier = Modifier.weight(1f))
            } else {
                FileCleanerFilterRow(
                    sortOption = sortOption,
                    onSortSelected = { sortOption = it },
                    typeFilter = typeFilter,
                    onTypeFilterSelected = { typeFilter = it },
                )
                if (sortedItems.isEmpty()) {
                    FileCleanerEmptyHint(modifier = Modifier.weight(1f))
                } else {
                    FileCleanerList(
                        modifier = Modifier.weight(1f),
                        listState = listState,
                        items = sortedItems,
                        selectedPaths = selectedPaths,
                        onToggle = { path ->
                            if (path in selectedPaths) selectedPaths.remove(path)
                            else selectedPaths.add(path)
                        },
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
                    text = stringResource( R.string.delete_button, totalSelectedBytes.formatStorageSize()),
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
            vm.deleteFiles(selectedPaths.toList()) { result ->
                selectedPaths.clear()
                if (result.deletedCount > 0) {
                    navController.navigateToSuccess(
                    deletedCount = result.deletedCount,
                    freedBytes = result.freedBytes,
                    callerRoute = NavRoute.FileCleanerScreenRoute.route,
                )
                }
            }
        },
    )
}
