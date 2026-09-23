package com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.phone.cleaner.junk.remover.storage.boost.domain.models.MediaFile
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.MediaGroupItem
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.MediaGroupKind
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.MediaPeekTarget
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.duplicate.models.toOverview

@Composable
internal fun MediaGroupContent(
    items: List<MediaGroupItem>,
    kind: MediaGroupKind,
    selectedPaths: Set<String>,
    selectedBytes: Long,
    keepBestShots: Boolean,
    onKeepBestShotsChange: (Boolean) -> Unit,
    onToggle: (String) -> Unit,
    onSetSelection: (Collection<String>, Boolean) -> Unit,
    onOpen: (MediaFile) -> Unit,
    modifier: Modifier = Modifier,
) {
    val overview = remember(items) { items.toOverview() }
    var peekPath by rememberSaveable { mutableStateOf<String?>(null) }
    val peekTarget = remember(items, peekPath) {
        peekPath?.let { path ->
            items.firstNotNullOfOrNull { group ->
                group.files.firstOrNull { it.path == path }?.let { MediaPeekTarget(file = it, group = group) }
            }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item(key = "hero") {
            MediaGroupHero(overview = overview, kind = kind, selectedBytes = selectedBytes)
        }
        item(key = "smart_select") {
            MediaSmartSelectCard(checked = keepBestShots, onCheckedChange = onKeepBestShotsChange)
        }
        item(key = "section_header") {
            GroupSectionHeader(groupCount = overview.groupCount)
        }
        items(items = items, key = { it.key }) { item ->
            MediaGroupCard(
                item = item,
                kind = kind,
                selectedPaths = selectedPaths,
                onToggle = onToggle,
                onSetSelection = onSetSelection,
                onOpen = onOpen,
                onPeek = { file -> peekPath = file.path },
                modifier = Modifier.animateItem(),
            )
        }
    }

    peekTarget?.let { target ->
        MediaPeekDialog(
            target = target,
            kind = kind,
            isSelected = target.file.path in selectedPaths,
            onDismiss = { peekPath = null },
            onOpen = {
                peekPath = null
                onOpen(target.file)
            },
            onToggle = {
                peekPath = null
                onToggle(target.file.path)
            },
            onKeepBestOnly = {
                peekPath = null
                onSetSelection(listOf(target.group.best.path), false)
                onSetSelection(target.group.otherPaths, true)
            },
        )
    }
}
