package com.example.alldoccompose.ui.screens.duplicate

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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.alldoccompose.R
import com.example.alldoccompose.domain.models.DuplicateGroup
import com.example.alldoccompose.domain.models.MediaFile
import com.example.alldoccompose.ui.common.AnimatedButton
import com.example.alldoccompose.ui.common.AppBar
import com.example.alldoccompose.ui.common.bounceClick
import com.example.alldoccompose.ui.screens.dialog.DeleteConfirmationDialog
import com.example.alldoccompose.util.formatStorageSize
import com.example.alldoccompose.util.states.DuplicateMediaUiState
import java.io.File

private val KeepBestCardColor = Color(0xFFEAF3FF)

@Composable
internal fun PhotoGroupScreenContent(
    navController: NavHostController,
    uiState: DuplicateMediaUiState,
    selectedPaths: Set<String>,
    keepBestShots: Boolean,
    @StringRes defaultTitleRes: Int,
    @StringRes emptyMessageRes: Int,
    showKeepBestShots: Boolean = true,
    onKeepBestShotsChange: (Boolean) -> Unit,
    onToggle: (String) -> Unit,
    onSelectAll: () -> Unit = {},
    onClearSelection: () -> Unit = {},
    onDelete: (onDone: () -> Unit) -> Unit,
) {
    val groups = (uiState as? DuplicateMediaUiState.Content)?.groups.orEmpty()
    val allFiles = groups.flatMap { it.files }
    val selectedCount = selectedPaths.size
    val totalSelectedBytes = allFiles
        .filter { it.path in selectedPaths }
        .sumOf { it.sizeInBytes }
    val allSelected = allFiles.isNotEmpty() && allFiles.all { it.path in selectedPaths }

    val title = if (selectedCount > 0) {
        stringResource(R.string.n_selected, selectedCount)
    } else {
        stringResource(defaultTitleRes)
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
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.bounceClick { navController.popBackStack() },
                )
            },
            menuItems = if (allFiles.isNotEmpty()) {
                {
                    Text(
                        text = stringResource(
                            if (allSelected) R.string.unselect_all else R.string.select_all,
                        ),
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Medium,
                        ),
                        modifier = Modifier.clickable {
                            if (allSelected) onClearSelection() else onSelectAll()
                        },
                    )
                }
            } else {
                null
            },
        )

        when (uiState) {
            is DuplicateMediaUiState.Idle,
            is DuplicateMediaUiState.Loading -> LoadingState(Modifier.weight(1f))

            is DuplicateMediaUiState.PermissionRequired -> MessageState(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.storage_permission_required),
            )

            is DuplicateMediaUiState.Error -> MessageState(
                modifier = Modifier.weight(1f),
                message = uiState.message,
            )

            is DuplicateMediaUiState.Content -> {
                if (uiState.isEmpty) {
                    MessageState(
                        modifier = Modifier.weight(1f),
                        message = stringResource(emptyMessageRes),
                    )
                } else {
                    DuplicateContent(
                        modifier = Modifier.weight(1f),
                        groups = uiState.groups,
                        selectedPaths = selectedPaths,
                        keepBestShots = keepBestShots,
                        showKeepBestShots = showKeepBestShots,
                        onKeepBestShotsChange = onKeepBestShotsChange,
                        onToggle = onToggle,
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
                    text = stringResource(
                        R.string.remove_button,
                        totalSelectedBytes.formatStorageSize(),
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
            onDelete { }
        },
    )
}

@Composable
private fun DuplicateContent(
    modifier: Modifier = Modifier,
    groups: List<DuplicateGroup>,
    selectedPaths: Set<String>,
    keepBestShots: Boolean,
    showKeepBestShots: Boolean,
    onKeepBestShotsChange: (Boolean) -> Unit,
    onToggle: (String) -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        if (showKeepBestShots) {
            item(key = "keep_best_shots") {
                KeepBestShotsCard(
                    checked = keepBestShots,
                    onCheckedChange = onKeepBestShotsChange,
                )
            }
        }

        itemsIndexed(
            items = groups,
            key = { index, group ->
                "group_${index}_${group.files.firstOrNull()?.path.orEmpty()}"
            },
        ) { _, group ->
            DuplicateMediaGroupCard(
                group = group,
                selectedPaths = selectedPaths,
                onToggle = onToggle,
            )
        }
    }
}

@Composable
private fun KeepBestShotsCard(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(KeepBestCardColor)
            .bounceClick { onCheckedChange(!checked) }
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.keep_best_shots),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface,
            ),
            modifier = Modifier.weight(1f),
        )
        DuplicateCheckbox(
            checked = checked,
            onCheckedChange = onCheckedChange,
        )
    }
}

@Composable
private fun DuplicateMediaGroupCard(
    group: DuplicateGroup,
    selectedPaths: Set<String>,
    onToggle: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        group.files.forEachIndexed { index, file ->
            DuplicateMediaListItem(
                file = file,
                isSelected = file.path in selectedPaths,
                isChild = index > 0,
                onToggle = { onToggle(file.path) },
            )
        }
    }
}

@Composable
private fun DuplicateMediaListItem(
    file: MediaFile,
    isSelected: Boolean,
    isChild: Boolean,
    onToggle: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (isChild) {
            Icon(
                painter = painterResource(R.drawable.ic_duplicate_branch),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.45f),
                modifier = Modifier
                    .padding(start = 4.dp, end = 6.dp)
                    .size(18.dp),
            )
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(14.dp))
                .background(MaterialTheme.colorScheme.secondaryContainer)
                .bounceClick(onClick = onToggle)
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFFE0E0E0)),
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(LocalContext.current)
                        .data(File(file.path))
                        .crossfade(true)
                        .build(),
                    contentDescription = file.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize(),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.surface,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.size(2.dp))
                Text(
                    text = buildMediaMeta(file),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.55f),
                        fontSize = 12.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            DuplicateCheckbox(
                checked = isSelected,
                onCheckedChange = { onToggle() },
            )
        }
    }
}

@Composable
private fun DuplicateCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Checkbox(
        checked = checked,
        onCheckedChange = onCheckedChange,
        checkmarkStroke = Stroke(5f),
        outlineStroke = Stroke(5f),
        modifier = Modifier.size(20.dp),
        colors = CheckboxDefaults.colors(
            checkmarkColor = Color.White,
            checkedColor = MaterialTheme.colorScheme.primary,
            uncheckedColor = MaterialTheme.colorScheme.outline,
        ),
    )
}

@Composable
private fun LoadingState(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.size(12.dp))
            Text(
                text = stringResource(R.string.scanning),
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f),
                ),
            )
        }
    }
}

@Composable
private fun MessageState(
    modifier: Modifier = Modifier,
    message: String,
) {
    Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                fontSize = 14.sp,
            ),
        )
    }
}

private fun buildMediaMeta(file: MediaFile): String {
    val date = file.readableDate.substringBefore(' ').ifBlank { file.readableDate }
    return "${file.sizeInBytes.formatStorageSize()} • $date"
}
