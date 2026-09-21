package com.phone.cleaner.junk.remover.storage.boost.domain.models

/**
 * Everything a single walk of external storage yields. Each junk category used to walk the tree on
 * its own; they all read from one traversal now.
 */
data class JunkTreeScan(
    val apkFiles: List<AppInfo> = emptyList(),
    val residualFiles: List<JunkFile> = emptyList(),
    val leftoverFiles: List<JunkFile> = emptyList(),
    val tempFiles: List<JunkFile> = emptyList(),
    val thumbnailFiles: List<JunkFile> = emptyList(),
    val cacheFiles: List<JunkFile> = emptyList(),
    val emptyFolders: List<JunkFile> = emptyList(),
) {
    val totalJunkBytes: Long
        get() = residualFiles.sumOf { it.sizeBytes } +
            leftoverFiles.sumOf { it.sizeBytes } +
            tempFiles.sumOf { it.sizeBytes } +
            thumbnailFiles.sumOf { it.sizeBytes } +
            cacheFiles.sumOf { it.sizeBytes } +
            emptyFolders.sumOf { it.sizeBytes } +
            apkFiles.sumOf { it.sizeKb.toLong() * BYTES_PER_KB }

    private companion object {
        const val BYTES_PER_KB = 1024L
    }
}
