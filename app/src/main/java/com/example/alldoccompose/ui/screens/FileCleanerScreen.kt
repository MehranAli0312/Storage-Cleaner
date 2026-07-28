package com.example.alldoccompose.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.AllDocumentEntity
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.SortByDropdownRow
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.graph.NavRoute
import com.example.alldoccompose.ui.graph.navigateToDeletionSuccess
import com.example.alldoccompose.ui.screens.dialog.DeleteConfirmationDialog
import com.example.alldoccompose.ui.theme.AppTheme
import com.example.alldoccompose.ui.vm.AllDocumentViewModel
import com.example.alldoccompose.util.DocumentType
import com.example.alldoccompose.util.CleanerSortOption
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.sortedByCleanerOption
import com.example.alldoccompose.util.states.AllDocumentsExtractionState
import com.valentinilk.shimmer.ShimmerBounds
import com.valentinilk.shimmer.rememberShimmer
import com.valentinilk.shimmer.shimmer
import org.koin.androidx.compose.koinViewModel

@Composable
fun FileCleanerScreen(
    navController: NavHostController,
    vm: AllDocumentViewModel = koinViewModel(),
) {
    val context = LocalContext.current

    LaunchedEffect(Unit) {
        if (vm.documentsState.value is AllDocumentsExtractionState.Loading) {
            vm.getAllDocuments(context)
        }
    }

    val state by vm.documentsState.collectAsStateWithLifecycle()

    val allItems = state.documentItems()
    val isLoading = state is AllDocumentsExtractionState.Loading
    var sortOption by remember { mutableStateOf(CleanerSortOption.SIZE) }
    val listState = rememberLazyListState()
    val sortedItems = remember(allItems, sortOption) {
        allItems.sortedByCleanerOption(
            option = sortOption,
            sizeSelector = { it.sizeInBytes },
            dateSelector = { it.dateModifiedRaw },
        )
    }

    LaunchedEffect(sortOption) {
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
            .navigationBarsPadding(),
    ) {
        AppBar(
            text = screenTitle,
            navItem = {
                if (selectedCount > 0) {
                    Icon(
                        painter = painterResource(R.drawable.ic_close),
                        contentDescription = stringResource(R.string.clear_selection),
                        tint = MaterialTheme.colorScheme.surface,
                        modifier = Modifier.bounceClick { selectedPaths.clear() },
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
            menuItems = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.clickable {
                        if (allSelected) selectedPaths.removeAll(sortedItems.map { it.path }.toHashSet())
                        else selectedPaths.addAll(sortedItems.map { it.path })
                    },
                ) {
                    Text(
                        text = stringResource(R.string.select_all),
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(end = 5.dp),
                    )
                    Checkbox(
                        checked = allSelected,
                        onCheckedChange = {
                            if (allSelected) selectedPaths.removeAll(sortedItems.map { it.path }.toHashSet())
                            else selectedPaths.addAll(sortedItems.map { it.path })
                        },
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
            },
        )

        when {
            isLoading -> FileCleanerListShimmer(modifier = Modifier.weight(1f))
            sortedItems.isEmpty() -> FileCleanerEmptyHint(modifier = Modifier.weight(1f))
            else -> {
                SortByDropdownRow(
                    selected = sortOption,
                    onSelected = { sortOption = it },
                )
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
                    text = stringResource( R.string.delete_button, totalSelectedBytes.formatStorageSize()),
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
                    navController.navigateToDeletionSuccess(
                    deletedCount = result.deletedCount,
                    freedBytes = result.freedBytes,
                    callerRoute = NavRoute.FileCleanerScreenRoute.route,
                )
                }
            }
        },
    )
}

@Composable
private fun FileCleanerList(
    modifier: Modifier = Modifier,
    listState: LazyListState,
    items: List<AllDocumentEntity>,
    selectedPaths: SnapshotStateSet<String>,
    onToggle: (String) -> Unit,
) {
    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
    ) {
        items(items = items, key = { it.path }) { doc ->
            FileCleanerListItem(
                doc = doc,
                isSelected = doc.path in selectedPaths,
                onToggle = { onToggle(doc.path) },
            )
            HorizontalDivider(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.1f),
                thickness = 0.5.dp,
            )
        }
    }
}

@Composable
private fun FileCleanerListItem(
    doc: AllDocumentEntity,
    isSelected: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onToggle)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(AppTheme.extendedColors.softAccent),
            contentAlignment = Alignment.Center,
        ) {
            Image(
                painter = painterResource(documentTypeIconRes(doc.documentType, doc.fileExtension)),
                contentDescription = doc.fileExtension
            )
        }

        Spacer(Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = doc.name,
                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "${doc.readableDate}  •  ${doc.sizeInBytes.formatStorageSize()}",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(Modifier.width(8.dp))

        Checkbox(
            checked = isSelected,
            onCheckedChange = { onToggle() },
            modifier = Modifier.size(20.dp),
            checkmarkStroke = Stroke(5f),
            outlineStroke = Stroke(5f),
            colors = CheckboxDefaults.colors(
                checkmarkColor = Color.White,
                checkedColor = MaterialTheme.colorScheme.primary,
                uncheckedColor = AppTheme.extendedColors.checkboxUnchecked,
            ),
        )
    }
}

@Composable
private fun FileCleanerListShimmer(modifier: Modifier = Modifier) {
    val shimmer = rememberShimmer(shimmerBounds = ShimmerBounds.View)
    LazyColumn(
        modifier = modifier
            .fillMaxWidth()
            .shimmer(shimmer),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(0.dp),
    ) {
        items(12) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    modifier = Modifier
                        .size(52.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(AppTheme.extendedColors.mediaPlaceholder),
                )
                Spacer(Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.65f)
                            .size(14.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(AppTheme.extendedColors.mediaPlaceholder),
                    )
                    Spacer(Modifier.size(6.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.4f)
                            .size(11.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(AppTheme.extendedColors.mediaPlaceholder),
                    )
                }
            }
        }
    }
}

@Composable
private fun FileCleanerEmptyHint(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Text(
            text = stringResource(R.string.no_media_found, stringResource(R.string.files)),
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.38f),
            ),
        )
    }
}

private fun documentTypeIconRes(type: DocumentType, extension: String): Int = when (type) {
    DocumentType.PDF -> R.drawable.ic_pdf
    DocumentType.POWERPOINT -> R.drawable.ic_ppt
    DocumentType.EXCEL -> R.drawable.ic_xl
    DocumentType.WORD -> R.drawable.ic_doc
    DocumentType.TEXT -> R.drawable.ic_text
    DocumentType.HTML -> R.drawable.ic_files_sample
}

private fun AllDocumentsExtractionState.documentItems(): List<AllDocumentEntity> = when (this) {
    is AllDocumentsExtractionState.Success -> documents
    is AllDocumentsExtractionState.Complete -> documents
    else -> emptyList()
}
