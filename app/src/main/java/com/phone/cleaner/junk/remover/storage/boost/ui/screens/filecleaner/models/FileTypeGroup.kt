package com.phone.cleaner.junk.remover.storage.boost.ui.screens.filecleaner.models

import androidx.compose.runtime.Immutable
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AllDocumentEntity
import com.phone.cleaner.junk.remover.storage.boost.ui.screens.wacleaner.models.WaSortOrder
import com.phone.cleaner.junk.remover.storage.boost.util.DocumentType

private const val MILLIS_PER_SECOND = 1000L
private const val SECONDS_PER_DAY = 86_400L
private const val OLD_FILE_AGE_DAYS = 180L

@Immutable
data class FileTypeGroup(
    val type: DocumentType,
    val items: List<AllDocumentEntity>,
) {
    val totalBytes: Long = items.sumOf { it.sizeInBytes }
}

fun List<AllDocumentEntity>.typeGroups(): List<FileTypeGroup> {
    val byType = groupBy { it.documentType }
    return DocumentType.entries.map { type -> FileTypeGroup(type, byType[type].orEmpty()) }
}

fun oldFileCutoffSeconds(nowMillis: Long = System.currentTimeMillis()): Long =
    nowMillis / MILLIS_PER_SECOND - OLD_FILE_AGE_DAYS * SECONDS_PER_DAY

fun List<AllDocumentEntity>.olderThan(cutoffSeconds: Long): List<AllDocumentEntity> =
    filter { it.dateModifiedRaw in 1..cutoffSeconds }

fun List<AllDocumentEntity>.inSection(
    section: FileManagerSection,
    cutoffSeconds: Long,
): List<AllDocumentEntity> = when (section) {
    FileManagerSection.ALL -> this
    FileManagerSection.OLD -> olderThan(cutoffSeconds)
    else -> filter { it.documentType == section.documentType }
}

fun List<AllDocumentEntity>.sortedFor(order: WaSortOrder): List<AllDocumentEntity> =
    when (order) {
        WaSortOrder.LARGEST -> sortedByDescending { it.sizeInBytes }
        WaSortOrder.NEWEST -> sortedByDescending { it.dateModifiedRaw }
        WaSortOrder.OLDEST -> sortedBy { it.dateModifiedRaw }
    }
