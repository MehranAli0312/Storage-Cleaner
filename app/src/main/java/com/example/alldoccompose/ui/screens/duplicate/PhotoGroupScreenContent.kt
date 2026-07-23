package com.example.alldoccompose.ui.screens.duplicate

import androidx.annotation.StringRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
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
    onKeepBestShotsChange: (Boolean) -> Unit,
    onToggle: (String) -> Unit,
    onDelete: (onDone: () -> Unit) -> Unit,
) {
    val groups = (uiState as? DuplicateMediaUiState.Content)?.groups.orEmpty()
    val allFiles = groups.flatMap { it.files }
    val selectedCount = selectedPaths.size
    val totalSelectedBytes = allFiles
        .filter { it.path in selectedPaths }
        .sumOf { it.sizeInBytes }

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
            menuItems = null,
        )

        when (val state = uiState) {
            is DuplicateMediaUiState.Idle,
            is DuplicateMediaUiState.Loading -> LoadingState(Modifier.weight(1f))

            is DuplicateMediaUiState.PermissionRequired -> MessageState(
                modifier = Modifier.weight(1f),
                message = stringResource(R.string.storage_permission_required),
            )

            is DuplicateMediaUiState.Error -> MessageState(
                modifier = Modifier.weight(1f),
                message = state.message,
            )

            is DuplicateMediaUiState.Content -> {
                if (state.isEmpty) {
                    MessageState(
                        modifier = Modifier.weight(1f),
                        message = stringResource(emptyMessageRes),
                    )
                } else {
                    DuplicateContent(
                        modifier = Modifier.weight(1f),
                        groups = state.groups,
                        selectedPaths = selectedPaths,
                        keepBestShots = keepBestShots,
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
    onKeepBestShotsChange: (Boolean) -> Unit,
    onToggle: (String) -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 12.dp),
    ) {
        item(key = "keep_best_shots") {
            KeepBestShotsCard(
                checked = keepBestShots,
                onCheckedChange = onKeepBestShotsChange,
            )
            Spacer(Modifier.size(16.dp))
        }

        groups.forEachIndexed { index, group ->
            item(key = "header_$index") {
                Text(
                    text = stringResource(
                        R.string.n_images_group,
                        group.count,
                        group.totalSizeInBytes.formatStorageSize(),
                    ),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f),
                    ),
                    modifier = Modifier.padding(bottom = 10.dp),
                )
            }

            val rows = group.files.chunked(3)
            items(rows.size, key = { "row_${index}_$it" }) { rowIndex ->
                DuplicateRow(
                    files = rows[rowIndex],
                    selectedPaths = selectedPaths,
                    onToggle = onToggle,
                )
                Spacer(Modifier.size(12.dp))
            }

            item(key = "spacer_$index") {
                Spacer(Modifier.size(12.dp))
            }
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
            .padding(horizontal = 16.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = stringResource(R.string.keep_best_shots),
            style = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Medium,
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
private fun DuplicateRow(
    files: List<MediaFile>,
    selectedPaths: Set<String>,
    onToggle: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        files.forEach { file ->
            DuplicateThumbnail(
                modifier = Modifier.weight(1f),
                file = file,
                isSelected = file.path in selectedPaths,
                onToggle = { onToggle(file.path) },
            )
        }
        repeat(3 - files.size) {
            Spacer(Modifier.weight(1f))
        }
    }
}

@Composable
private fun DuplicateThumbnail(
    modifier: Modifier = Modifier,
    file: MediaFile,
    isSelected: Boolean,
    onToggle: () -> Unit,
) {
    Column(modifier = modifier.bounceClick(onClick = onToggle)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(1f)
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = file.sizeInBytes.formatStorageSize(),
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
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
            Spacer(Modifier.size(12.dp))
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
