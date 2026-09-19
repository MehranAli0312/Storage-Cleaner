package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.os.Environment
import android.os.StatFs
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import java.io.File

class EmptyFoldersScanner(private val context: Context) {

    fun scanEmptyFolders(): List<JunkFile> {
        val result = mutableListOf<JunkFile>()
        val seenPaths = mutableSetOf<String>()
        val storageRoot = Environment.getExternalStorageDirectory()
        val minFolderSizeBytes = storageBlockSizeBytes(storageRoot)

        val emptyRoots = mutableListOf<File>()

        collectEmptyRoots(
            directory = storageRoot,
            result = emptyRoots,
            depth = 0,
            skipAndroidAtRoot = true,
        )

        listOf(
            File(storageRoot, "Android/media"),
            File(storageRoot, "Android/obb"),
        ).forEach { androidSubRoot ->
            if (!androidSubRoot.isDirectory) return@forEach
            collectEmptyRoots(
                directory = androidSubRoot,
                result = emptyRoots,
                depth = 0,
                skipAndroidAtRoot = false,
            )
        }

        File(storageRoot, "Android/data").takeIf { it.isDirectory }?.let { dataRoot ->
            val packages = JunkFileScanSupport.tryListFiles(dataRoot) ?: return@let
            for (pkgDir in packages) {
                if (!pkgDir.isDirectory) continue
                collectEmptyRoots(
                    directory = pkgDir,
                    result = emptyRoots,
                    depth = 0,
                    skipAndroidAtRoot = false,
                )
            }
        }

        for (target in collapseToMeaningfulRoots(emptyRoots, storageRoot)) {
            if (result.size >= MAX_RESULTS) break
            addFolderItem(
                folder = target.folder,
                storageRoot = storageRoot,
                result = result,
                seenPaths = seenPaths,
                minFolderSizeBytes = minFolderSizeBytes,
                cleanEmptyDescendantsOnly = target.cleanEmptyDescendantsOnly,
                sizeOverride = target.sizeBytes,
            )
        }

        return result
    }

    private fun collectEmptyRoots(
        directory: File,
        result: MutableList<File>,
        depth: Int,
        skipAndroidAtRoot: Boolean,
    ) {
        if (depth > MAX_DEPTH || result.size >= MAX_RESULTS) return
        if (!directory.isDirectory || !directory.exists()) return

        val children = JunkFileScanSupport.tryListFiles(directory) ?: return

        for (child in children) {
            if (result.size >= MAX_RESULTS) return
            if (!child.isDirectory) continue
            if (skipAndroidAtRoot && depth == 0 && child.name.equals("Android", ignoreCase = true)) continue

            if (depth == 0 &&
                skipAndroidAtRoot &&
                child.name.lowercase() in PROTECTED_ROOT_FOLDERS &&
                isSubtreeWithoutRealFiles(child)
            ) {
                continue
            }

            if (isSubtreeWithoutRealFiles(child)) {
                result.add(child)
            } else {
                collectEmptyRoots(
                    directory = child,
                    result = result,
                    depth = depth + 1,
                    skipAndroidAtRoot = false,
                )
            }
        }
    }

    private fun collapseToMeaningfulRoots(
        emptyRoots: List<File>,
        storageRoot: File,
    ): List<CollapsedTarget> {
        if (emptyRoots.isEmpty()) return emptyList()

        val remaining = emptyRoots
            .distinctBy { it.absolutePath }
            .toMutableList()
        val targets = mutableListOf<CollapsedTarget>()
        val consumed = mutableSetOf<String>()

        val groupedByParent = remaining.groupBy { it.parentFile?.absolutePath }

        for ((parentPath, children) in groupedByParent) {
            val parent = parentPath?.let { File(it) } ?: continue
            if (parent.absolutePath == storageRoot.absolutePath) continue
            if (parent.name.equals("Android", ignoreCase = true)) continue
            if (parent.name.equals("media", ignoreCase = true) &&
                parent.parentFile?.name.equals("Android", ignoreCase = true) == true
            ) {
                continue
            }
            if (parent.name.equals("data", ignoreCase = true) &&
                parent.parentFile?.name.equals("Android", ignoreCase = true) == true
            ) {
                continue
            }
            if (parent.name.equals("obb", ignoreCase = true) &&
                parent.parentFile?.name.equals("Android", ignoreCase = true) == true
            ) {
                continue
            }

            val shouldGroup = children.size >= 2 || children.any { looksOpaqueFolderName(it.name) }
            if (!shouldGroup) continue

            val sizeBytes = children.sumOf { emptySubtreeSizeBytes(it, DEFAULT_BLOCK_SIZE_BYTES) }
            targets += CollapsedTarget(
                folder = parent,
                cleanEmptyDescendantsOnly = !isSubtreeWithoutRealFiles(parent),
                sizeBytes = sizeBytes,
            )
            children.forEach { consumed.add(it.absolutePath) }
        }

        for (root in remaining) {
            if (root.absolutePath in consumed) continue
            if (looksOpaqueFolderName(root.name)) {
                val parent = root.parentFile
                if (parent != null &&
                    parent.absolutePath != storageRoot.absolutePath &&
                    !parent.name.equals("Android", ignoreCase = true) &&
                    parent.absolutePath !in consumed
                ) {
                    val siblings = remaining.filter {
                        it.parentFile?.absolutePath == parent.absolutePath &&
                            it.absolutePath !in consumed
                    }
                    targets += CollapsedTarget(
                        folder = parent,
                        cleanEmptyDescendantsOnly = !isSubtreeWithoutRealFiles(parent),
                        sizeBytes = siblings.sumOf {
                            emptySubtreeSizeBytes(it, DEFAULT_BLOCK_SIZE_BYTES)
                        },
                    )
                    siblings.forEach { consumed.add(it.absolutePath) }
                    continue
                }
            }
            targets += CollapsedTarget(
                folder = root,
                cleanEmptyDescendantsOnly = false,
                sizeBytes = emptySubtreeSizeBytes(root, DEFAULT_BLOCK_SIZE_BYTES),
            )
            consumed.add(root.absolutePath)
        }

        return targets.distinctBy { it.folder.absolutePath }
    }

    private fun looksOpaqueFolderName(name: String): Boolean {
        if (OPAQUE_DATE_FOLDER.matches(name)) return true
        if (OPAQUE_NUMERIC_FOLDER.matches(name)) return true
        return false
    }

    private fun isSubtreeWithoutRealFiles(directory: File, depth: Int = 0): Boolean {
        if (depth > MAX_DEPTH) return true
        val entries = JunkFileScanSupport.tryListFiles(directory) ?: return false
        for (entry in entries) {
            when {
                entry.isFile && entry.name.lowercase() !in IGNORABLE_FILE_NAMES -> return false
                entry.isDirectory && !isSubtreeWithoutRealFiles(entry, depth + 1) -> return false
            }
        }
        return true
    }

    private fun emptySubtreeSizeBytes(directory: File, minFolderSizeBytes: Long): Long {
        val fileBytes = JunkFileScanSupport.directorySizeBytes(directory)
        if (fileBytes > 0L) return fileBytes
        val entries = JunkFileScanSupport.tryListFiles(directory) ?: return minFolderSizeBytes
        if (entries.isEmpty()) return minFolderSizeBytes
        return entries
            .filter { it.isDirectory }
            .sumOf { emptySubtreeSizeBytes(it, minFolderSizeBytes) }
            .coerceAtLeast(minFolderSizeBytes)
    }

    private fun addFolderItem(
        folder: File,
        storageRoot: File,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>,
        minFolderSizeBytes: Long,
        cleanEmptyDescendantsOnly: Boolean,
        sizeOverride: Long? = null,
    ) {
        val path = folder.absolutePath
        if (!seenPaths.add(path)) return

        result.add(
            JunkFile(
                name = displayName(folder, storageRoot),
                path = path,
                sizeBytes = (sizeOverride ?: emptySubtreeSizeBytes(folder, minFolderSizeBytes))
                    .coerceAtLeast(minFolderSizeBytes),
                cleanEmptyDescendantsOnly = cleanEmptyDescendantsOnly,
            ),
        )
    }

    private fun displayName(folder: File, storageRoot: File): String {
        val relative = runCatching {
            folder.relativeTo(storageRoot).path
        }.getOrDefault(folder.name).replace('\\', '/')

        val trimmed = when {
            relative.startsWith("Android/media/") -> relative.removePrefix("Android/media/")
            relative.startsWith("Android/data/") -> relative.removePrefix("Android/data/")
            relative.startsWith("Android/obb/") -> relative.removePrefix("Android/obb/")
            else -> relative
        }

        val parts = trimmed.split('/').filter { it.isNotEmpty() }
        return when {
            parts.isEmpty() -> folder.name
            parts.size == 1 -> parts[0]
            parts[0].contains('.') -> {
                val rest = parts.drop(1)
                when {
                    rest.isEmpty() -> parts[0]
                    rest.size == 1 -> "${parts[0]}/${rest[0]}"
                    else -> rest.takeLast(2).joinToString("/")
                }
            }
            parts.size <= 2 -> parts.joinToString("/")
            else -> parts.takeLast(2).joinToString("/")
        }
    }

    private fun storageBlockSizeBytes(storageRoot: File): Long =
        runCatching { StatFs(storageRoot.path).blockSizeLong }
            .getOrNull()
            ?.takeIf { it > 0L }
            ?: DEFAULT_BLOCK_SIZE_BYTES

    private data class CollapsedTarget(
        val folder: File,
        val cleanEmptyDescendantsOnly: Boolean,
        val sizeBytes: Long,
    )

    private companion object {
        const val DEFAULT_BLOCK_SIZE_BYTES = 4_096L
        const val MAX_DEPTH = 14
        const val MAX_RESULTS = 5_000

        val OPAQUE_DATE_FOLDER = Regex("""^\d{4}([-_]?\d{2}){1,2}$""")
        val OPAQUE_NUMERIC_FOLDER = Regex("""^\d{3,}$""")

        val IGNORABLE_FILE_NAMES = setOf(
            ".nomedia",
            ".ds_store",
            "thumbs.db",
            "desktop.ini",
        )

        val PROTECTED_ROOT_FOLDERS = setOf(
            "dcim",
            "download",
            "downloads",
            "pictures",
            "movies",
            "music",
            "documents",
            "alarms",
            "ringtones",
            "notifications",
            "podcasts",
            "audiobooks",
            "android",
        )
    }
}
