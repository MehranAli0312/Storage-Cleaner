package com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity
import com.phone.cleaner.junk.remover.storage.boost.ui.common.AppBar
import com.phone.cleaner.junk.remover.storage.boost.ui.common.MediaEmptyHint
import com.phone.cleaner.junk.remover.storage.boost.ui.common.SectionTitle
import com.phone.cleaner.junk.remover.storage.boost.ui.common.bounceClick
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.FileManagerSection
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.oldFileCutoffSeconds
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.olderThan
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models.typeGroups
import com.phone.cleaner.junk.remover.storage.boost.util.states.AllDocumentsExtractionState

private const val LARGEST_FILE_COUNT = 5

@Composable
internal fun FileManagerHub(
    state: AllDocumentsExtractionState,
    totalDeviceBytes: Long,
    onBack: () -> Unit,
    onOpen: (FileManagerSection) -> Unit,
) {
    Column(modifier = Modifier.fillMaxSize()) {
        AppBar(
            text = stringResource(R.string.file_cleaner),
            navItem = {
                Icon(
                    painter = painterResource(R.drawable.ic_back),
                    contentDescription = stringResource(R.string.back),
                    tint = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.bounceClick(onClick = onBack),
                )
            },
        )

        val contentModifier = Modifier
            .fillMaxWidth()
            .weight(1f)
        when (state) {
            is AllDocumentsExtractionState.Loading -> FileManagerHubShimmer(modifier = contentModifier)

            is AllDocumentsExtractionState.PermissionRequired -> MediaEmptyHint(
                modifier = contentModifier,
                message = stringResource(R.string.storage_permission_required_files),
            )

            is AllDocumentsExtractionState.Error -> MediaEmptyHint(
                modifier = contentModifier,
                message = state.message,
            )

            is AllDocumentsExtractionState.Complete -> if (state.documents.isEmpty()) {
                FileCleanerEmptyHint(modifier = contentModifier)
            } else {
                FileManagerHubContent(
                    documents = state.documents,
                    totalDeviceBytes = totalDeviceBytes,
                    onOpen = onOpen,
                    modifier = contentModifier,
                )
            }
        }
    }
}

@Composable
private fun FileManagerHubContent(
    documents: List<AllDocumentEntity>,
    totalDeviceBytes: Long,
    onOpen: (FileManagerSection) -> Unit,
    modifier: Modifier = Modifier,
) {
    val groups = remember(documents) { documents.typeGroups() }
    val oldFiles = remember(documents) { documents.olderThan(oldFileCutoffSeconds()) }
    val largestFiles = remember(documents) {
        documents.sortedByDescending { it.sizeInBytes }.take(LARGEST_FILE_COUNT)
    }

    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        item(key = "fm_hero") {
            FileManagerHero(
                groups = groups,
                oldFileCount = oldFiles.size,
                totalDeviceBytes = totalDeviceBytes,
            )
        }

        if (oldFiles.isNotEmpty()) {
            item(key = "fm_old") {
                FileOldFilesCard(
                    fileCount = oldFiles.size,
                    totalBytes = oldFiles.sumOf { it.sizeInBytes },
                    onReview = { onOpen(FileManagerSection.OLD) },
                )
            }
        }

        item(key = "fm_categories") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(
                    title = stringResource(R.string.fm_categories),
                    trailing = pluralStringResource(R.plurals.fm_type_count, groups.size, groups.size.toString()),
                )
                FileCategoryGrid(
                    groups = groups,
                    onOpen = { type -> onOpen(FileManagerSection.of(type)) },
                )
            }
        }

        item(key = "fm_largest") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                SectionTitle(
                    title = stringResource(R.string.wa_largest_files),
                    trailing = stringResource(R.string.see_all),
                    onTrailingClick = { onOpen(FileManagerSection.ALL) },
                )
                FileLargestCard(
                    items = largestFiles,
                    onOpen = { doc -> onOpen(FileManagerSection.of(doc.documentType)) },
                )
            }
        }
    }
}
