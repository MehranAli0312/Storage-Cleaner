package com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner

import android.os.Environment
import android.os.StatFs
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateSet
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.permission.AppPermission
import com.phone.cleaner.junk.remover.storage.boost.permission.LocalAppPermissionManager
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.components.FileManagerHub
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.components.FileManagerListLayout
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.data.documentItems
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.FileManagerSection
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AllDocumentViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.states.AllDocumentsExtractionState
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
    val totalDeviceBytes = remember {
        runCatching { StatFs(Environment.getExternalStorageDirectory().path).totalBytes }
            .getOrDefault(0L)
    }

    var openSection by rememberSaveable { mutableStateOf<FileManagerSection?>(null) }
    val selectedPaths = remember { SnapshotStateSet<String>() }
    var showDeleteDialog by remember { mutableStateOf(false) }

    fun closeSection() {
        selectedPaths.clear()
        openSection = null
    }

    BackHandler(enabled = openSection != null, onBack = ::closeSection)

    when (val section = openSection) {
        null -> FileManagerHub(
            state = state,
            totalDeviceBytes = totalDeviceBytes,
            onBack = { navController.popBackStackOnClick() },
            onOpen = { openSection = it },
        )

        else -> FileManagerListLayout(
            section = section,
            documents = state.documentItems(),
            isLoading = state is AllDocumentsExtractionState.Loading,
            selectedPaths = selectedPaths,
            onBack = ::closeSection,
            onDelete = { showDeleteDialog = true },
        )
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
