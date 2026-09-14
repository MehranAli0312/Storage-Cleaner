package com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AnimatedButton
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SelectAllAction
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.NavRoute
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.navigateToSuccess
import com.phone.cleaner.junk.remover.storage.boost.ui.graph.popBackStackOnClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.components.AiApkEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.components.AiApkList
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.aicleaner.components.AiApkListShimmer
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.dialog.DeleteConfirmationDialog
import com.phone.cleaner.junk.remover.storage.boost.ui.vm.AiCleanerViewModel
import com.phone.cleaner.junk.remover.storage.boost.util.formatStorageSize
import org.koin.androidx.compose.koinViewModel

@Composable
fun AiApkSeeAllScreen(
    navController: NavHostController,
    vm: AiCleanerViewModel = koinViewModel(),
) {
    LaunchedEffect(Unit) {
        if (vm.apkFiles.value.isEmpty() && !vm.apkLoading.value) vm.loadApks()
    }

    val apkFiles by vm.apkFiles.collectAsStateWithLifecycle()
    val isLoading by vm.apkLoading.collectAsStateWithLifecycle()

    val selectedPaths = remember { SnapshotStateSet<String>() }

    LaunchedEffect(apkFiles) {
        val valid = apkFiles.map { it.path }.toHashSet()
        selectedPaths.retainAll(valid)
    }

    val selectedCount = selectedPaths.size
    val totalSelectedBytes = apkFiles.filter { it.path in selectedPaths }
        .sumOf { it.sizeKb.toLong() * 1024L }
    val allSelected = apkFiles.isNotEmpty() && apkFiles.all { it.path in selectedPaths }
    var showDeleteDialog by remember { mutableStateOf(false) }

    val screenTitle = if (selectedCount > 0)
        stringResource(R.string.n_selected, selectedCount)
    else
        stringResource(R.string.apk_files)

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
            menuItems = if (apkFiles.isNotEmpty()) {
                {
                    SelectAllAction(
                        allSelected = allSelected,
                        onToggle = {
                            if (allSelected) {
                                selectedPaths.removeAll(apkFiles.map { it.path }.toHashSet())
                            } else {
                                selectedPaths.addAll(apkFiles.map { it.path })
                            }
                        },
                    )
                }
            } else {
                null
            },
        )

        when {
            isLoading -> AiApkListShimmer(modifier = Modifier.weight(1f))
            apkFiles.isEmpty() -> AiApkEmptyHint(modifier = Modifier.weight(1f))
            else -> AiApkList(
                modifier = Modifier.weight(1f),
                items = apkFiles,
                selectedPaths = selectedPaths,
                onToggle = { path ->
                    if (path in selectedPaths) selectedPaths.remove(path)
                    else selectedPaths.add(path)
                },
            )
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
                    text = stringResource(
                        R.string.delete_button,
                        totalSelectedBytes.formatStorageSize()
                    ),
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
            vm.deleteFiles(selectedPaths.toList()) { result ->
                selectedPaths.clear()
                if (result.deletedCount > 0) {
                    navController.navigateToSuccess(
                        deletedCount = result.deletedCount,
                        freedBytes = result.freedBytes,
                        callerRoute = NavRoute.AiCleanerScreenRoute.route,
                    )
                }
            }
        },
    )
}
