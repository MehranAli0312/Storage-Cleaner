package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity
import com.phone.cleaner.junk.remover.storage.boost.domain.models.DuplicateDocumentGroup
import com.phone.cleaner.junk.remover.storage.boost.ui.common.KeepOptionCard
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.data.buildFileMeta
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.data.documentTypeIconRes

@Composable
internal fun DuplicateFileList(
    modifier: Modifier = Modifier,
    groups: List<DuplicateDocumentGroup>,
    selectedPaths: Set<String>,
    keepBestShots: Boolean,
    onKeepBestShotsChange: (Boolean) -> Unit,
    onToggle: (String) -> Unit,
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "keep_best_shots") {
            KeepOptionCard(
                title = stringResource(R.string.keep_best_shots),
                checked = keepBestShots,
                onCheckedChange = onKeepBestShotsChange,
            )
        }

        itemsIndexed(
            items = groups,
            key = { index, group ->
                "group_${index}_${group.files.firstOrNull()?.path.orEmpty()}"
            },
        ) { _, group ->
            DuplicateFileGroupCard(
                group = group,
                selectedPaths = selectedPaths,
                onToggle = onToggle,
            )
        }
    }
}

@Composable
internal fun DuplicateFileGroupCard(
    group: DuplicateDocumentGroup,
    selectedPaths: Set<String>,
    onToggle: (String) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        group.files.forEachIndexed { index, file ->
            DuplicateFileListItem(
                file = file,
                isSelected = file.path in selectedPaths,
                isChild = index > 0,
                onToggle = { onToggle(file.path) },
            )
        }
    }
}

@Composable
internal fun DuplicateFileListItem(
    file: AllDocumentEntity,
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
                tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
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
                    .size(40.dp)
                    .clip(RoundedCornerShape(8.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    painter = painterResource(
                        documentTypeIconRes(file.documentType, file.fileExtension),
                    ),
                    contentDescription = file.name,
                    modifier = Modifier.size(28.dp),
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = file.name,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onBackground,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(modifier = Modifier.size(2.dp))
                Text(
                    text = buildFileMeta(file),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f),
                        fontSize = 12.sp,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            DuplicateSelectionCheckbox(
                checked = isSelected,
                onCheckedChange = onToggle,
            )
        }
    }
}
