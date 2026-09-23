package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCopyGroupItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.DuplicateCopyKind
import java.text.NumberFormat

@Composable
internal fun DuplicateCopyContent(
    groups: List<DuplicateCopyGroupItem>,
    kind: DuplicateCopyKind,
    selectedPaths: Set<String>,
    selectedBytes: Long,
    keepBestShots: Boolean,
    onKeepBestShotsChange: (Boolean) -> Unit,
    onToggle: (String) -> Unit,
    onSetSelection: (Collection<String>, Boolean) -> Unit,
    modifier: Modifier = Modifier,
) {
    val numberFormat = NumberFormat.getIntegerInstance()
    val totalBytes = remember(groups) { groups.sumOf { it.totalBytes } }
    val reclaimableBytes = remember(groups) { groups.sumOf { it.reclaimableBytes } }
    val copyCount = remember(groups) { groups.sumOf { it.others.size + 1 } }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "hero") {
            DuplicateHeroCard(
                gradient = kind.heroGradient,
                reclaimableBytes = reclaimableBytes,
                totalBytes = totalBytes,
                selectedBytes = selectedBytes,
                summary = stringResource(
                    R.string.media_group_summary,
                    pluralStringResource(R.plurals.media_group_count, groups.size, numberFormat.format(groups.size)),
                    pluralStringResource(R.plurals.dup_copy_count, copyCount, numberFormat.format(copyCount)),
                ),
            ) {
                DuplicateCopyHeroVisual(kind = kind, topGroup = groups.firstOrNull())
            }
        }
        item(key = "smart_select") {
            MediaSmartSelectCard(checked = keepBestShots, onCheckedChange = onKeepBestShotsChange)
        }
        item(key = "section_header") {
            GroupSectionHeader(groupCount = groups.size)
        }
        items(items = groups, key = { it.key }) { group ->
            DuplicateCopyGroupCard(
                item = group,
                selectedPaths = selectedPaths,
                onToggle = onToggle,
                onSetSelection = onSetSelection,
                modifier = Modifier.animateItem(),
            )
        }
    }
}
