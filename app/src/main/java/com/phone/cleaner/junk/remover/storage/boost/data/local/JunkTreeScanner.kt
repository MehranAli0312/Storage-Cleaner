package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.content.pm.PackageInfo
import android.content.pm.PackageManager
import android.os.Environment
import android.os.StatFs
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkTreeScan
import com.phone.cleaner.junk.remover.storage.boost.util.appLeftoverFolderNames
import com.phone.cleaner.junk.remover.storage.boost.util.appOwnedFolderNames
import com.phone.cleaner.junk.remover.storage.boost.util.cacheFolderNames
import com.phone.cleaner.junk.remover.storage.boost.util.isResidualFile
import com.phone.cleaner.junk.remover.storage.boost.util.isTempFile
import com.phone.cleaner.junk.remover.storage.boost.util.looksLikePackageName
import com.phone.cleaner.junk.remover.storage.boost.util.looksOpaqueFolderName
import com.phone.cleaner.junk.remover.storage.boost.util.residualAppFolderPackages
import com.phone.cleaner.junk.remover.storage.boost.util.residualFolderNames
import com.phone.cleaner.junk.remover.storage.boost.util.tempFolderNames
import com.phone.cleaner.junk.remover.storage.boost.util.thumbnailFolderNames
import com.phone.cleaner.junk.remover.storage.boost.util.toReadableDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File

/**
 * Walks external storage once and feeds every junk category from that single traversal. Listing a
 * directory costs tens of milliseconds on the FUSE-backed volume, so visiting each directory more
 * than once is what made scanning slow.
 */
class JunkTreeScanner(private val context: Context) {

    suspend fun scan(): JunkTreeScan = withContext(Dispatchers.IO) {
        val scanContext = currentCoroutineContext()
        val storageRoot = Environment.getExternalStorageDirectory()
        val buckets = Buckets(
            storageRoot = storageRoot,
            minFolderSizeBytes = storageBlockSizeBytes(storageRoot),
            installedPackages = installedPackageNames(),
            ensureActive = { scanContext.ensureActive() },
        )

        val rootNode = walk(
            directory = storageRoot,
            depth = 0,
            branch = Branch(emptyRootDepth = 0, parentNode = null),
            buckets = buckets,
        )
        if (rootNode != null) {
            collectEmptyRoots(rootNode, depth = 0, skipProtectedRoots = true, result = buckets.emptyRoots)
        }
        buckets.mediaRegionRoots.forEach { mediaNode ->
            collectEmptyRoots(mediaNode, depth = 0, skipProtectedRoots = false, result = buckets.emptyRoots)
        }

        JunkTreeScan(
            apkFiles = buckets.apkFiles,
            residualFiles = buckets.residual.items,
            leftoverFiles = buckets.leftover.items,
            tempFiles = buckets.temp.items,
            thumbnailFiles = buckets.thumbnailFiles,
            cacheFiles = buckets.cache.items,
            emptyFolders = emptyFolderItems(buckets),
        )
    }

    private fun walk(
        directory: File,
        depth: Int,
        branch: Branch,
        buckets: Buckets,
    ): DirNode? {
        val node = if (branch.emptyRootDepth >= 0) DirNode(directory, branch.parentNode) else null

        val entries = JunkFileScanSupport.tryListFiles(directory)
        if (entries == null) {
            // Unreadable directories are never offered for cleaning.
            node?.markUnreadable(buckets.minFolderSizeBytes)
            return node
        }
        if (depth >= MAX_WALK_DEPTH && entries.isNotEmpty()) {
            node?.markUnreadable(buckets.minFolderSizeBytes)
            return node
        }

        var ownFileBytes = 0L
        var hasOwnRealFile = false

        for (entry in entries) {
            buckets.ensureActive()

            val childDepth = depth + 1

            if (!entry.isDirectory) {
                val length = entry.length()
                ownFileBytes += length
                if (entry.name.lowercase() !in IGNORABLE_FILE_NAMES) hasOwnRealFile = true
                collectFile(entry, childDepth, length, branch, buckets)
                continue
            }

            if (isAppOwnedFolder(entry)) continue

            val childNode = walkChildDirectory(entry, depth, branch, node, buckets)
            if (childNode != null) node?.children?.add(childNode)
        }

        node?.aggregate(ownFileBytes, hasOwnRealFile, entries.isEmpty(), buckets.minFolderSizeBytes)
        return node
    }

    private fun collectFile(
        file: File,
        depth: Int,
        length: Long,
        branch: Branch,
        buckets: Buckets,
    ) {
        branch.folderSizes.forEach { it.bytes += length }
        branch.captures.forEach { capture ->
            if (depth - capture.startDepth <= FOLDER_CONTENT_MAX_DEPTH) capture.bucket.addFile(file, length)
        }

        if (file.extension.equals(APK_EXTENSION, ignoreCase = true)) {
            buckets.apkFiles += apkInfo(file)
        }

        if (branch.underAndroid) return

        if (depth <= TEMP_FILE_MAX_DEPTH && isTempFile(file)) {
            buckets.temp.addFile(file, length)
        }
        if (depth <= RESIDUAL_FILE_MAX_DEPTH && !branch.skipResidualFiles && isResidualFile(file)) {
            buckets.residual.addFile(file, length)
        }
    }

    private fun walkChildDirectory(
        child: File,
        depth: Int,
        branch: Branch,
        parentNode: DirNode?,
        buckets: Buckets,
    ): DirNode? {
        val childDepth = depth + 1
        val lowerName = child.name.lowercase()
        val isAndroidRoot = depth == 0 && lowerName == ANDROID_FOLDER
        val isAndroidMedia = branch.underAndroid && depth == 1 && lowerName == MEDIA_FOLDER

        val captures = mutableListOf<Capture>()
        val canMatchFolderName = childDepth <= FOLDER_MATCH_MAX_DEPTH
        val matchesOutsideAndroid = canMatchFolderName && !branch.underAndroid
        val matchesInMediaPackage = canMatchFolderName && branch.mediaPackageDepth > 0

        if ((matchesOutsideAndroid || matchesInMediaPackage) && lowerName in tempFolderNames) {
            captures += Capture(buckets.temp, childDepth)
        }
        if (matchesOutsideAndroid) {
            if (lowerName in appLeftoverFolderNames) captures += Capture(buckets.leftover, childDepth)
            if (lowerName in cacheFolderNames) captures += Capture(buckets.cache, childDepth)
            if (lowerName in residualFolderNames) captures += Capture(buckets.residual, childDepth)
        }

        val thumbnailSize = if (matchesOutsideAndroid && lowerName in thumbnailFolderNames) {
            FolderSize(child)
        } else {
            null
        }
        val residualFolderSize = residualFolderSizeFor(child, depth, branch, buckets)

        val folderSizes = branch.folderSizes +
            listOfNotNull(thumbnailSize, residualFolderSize)

        val childEmptyRootDepth = when {
            isAndroidRoot -> OUTSIDE_EMPTY_REGION
            isAndroidMedia -> childDepth
            else -> branch.emptyRootDepth
        }

        val childNode = walk(
            directory = child,
            depth = childDepth,
            branch = Branch(
                emptyRootDepth = childEmptyRootDepth,
                parentNode = if (isAndroidMedia) null else parentNode,
                underAndroid = branch.underAndroid || isAndroidRoot,
                mediaPackageDepth = when {
                    branch.mediaPackageDepth > 0 -> branch.mediaPackageDepth
                    branch.isAndroidMediaRoot -> childDepth
                    else -> NO_MEDIA_PACKAGE
                },
                isAndroidMediaRoot = isAndroidMedia,
                skipResidualFiles = branch.skipResidualFiles ||
                    (depth == 0 && lowerName in residualAppFolderPackages),
                captures = if (captures.isEmpty()) branch.captures else branch.captures + captures,
                folderSizes = folderSizes,
            ),
            buckets = buckets,
        )

        thumbnailSize?.takeIf { it.bytes > 0L }?.let { size ->
            buckets.thumbnailFiles += JunkFile(
                name = relativeName(size.folder, buckets.storageRoot),
                path = size.folder.absolutePath,
                sizeBytes = size.bytes,
            )
        }
        residualFolderSize?.takeIf { it.bytes > 0L }?.let { size ->
            buckets.residual.addFolder(size.folder, size.bytes)
        }

        if (isAndroidMedia && childNode != null) {
            buckets.mediaRegionRoots += childNode
            return null
        }
        return childNode
    }

    private fun residualFolderSizeFor(
        child: File,
        depth: Int,
        branch: Branch,
        buckets: Buckets,
    ): FolderSize? {
        val name = child.name
        if (depth == 0) {
            if (name.equals(ANDROID_FOLDER, ignoreCase = true)) return null
            val owners = residualAppFolderPackages[name.lowercase()] ?: return null
            return if (owners.none { it in buckets.installedPackages }) FolderSize(child) else null
        }
        if (!branch.isAndroidMediaRoot) return null
        if (!looksLikePackageName(name)) return null
        if (name in buckets.installedPackages || name == context.packageName) return null
        return FolderSize(child)
    }

    private fun isAppOwnedFolder(folder: File): Boolean =
        folder.name == context.packageName || folder.name.lowercase() in appOwnedFolderNames

    // ---- empty folders -------------------------------------------------------------------------

    private fun collectEmptyRoots(
        node: DirNode,
        depth: Int,
        skipProtectedRoots: Boolean,
        result: MutableList<DirNode>,
    ) {
        for (child in node.children) {
            if (result.size >= MAX_EMPTY_RESULTS) return

            if (depth == 0 &&
                skipProtectedRoots &&
                child.file.name.lowercase() in PROTECTED_ROOT_FOLDERS &&
                !child.hasRealFiles
            ) {
                continue
            }

            if (!child.hasRealFiles) {
                result.add(child)
            } else {
                collectEmptyRoots(child, depth + 1, skipProtectedRoots = false, result = result)
            }
        }
    }

    private fun emptyFolderItems(buckets: Buckets): List<JunkFile> {
        val items = mutableListOf<JunkFile>()
        val seenPaths = mutableSetOf<String>()

        for (target in collapseToMeaningfulRoots(buckets.emptyRoots, buckets.storageRoot)) {
            if (items.size >= MAX_EMPTY_RESULTS) break
            val path = target.folder.absolutePath
            if (!seenPaths.add(path)) continue

            items += JunkFile(
                name = emptyFolderName(target.folder, buckets.storageRoot),
                path = path,
                sizeBytes = target.sizeBytes.coerceAtLeast(buckets.minFolderSizeBytes),
                cleanEmptyDescendantsOnly = target.cleanEmptyDescendantsOnly,
            )
        }

        return items
    }

    private fun collapseToMeaningfulRoots(
        emptyRoots: List<DirNode>,
        storageRoot: File,
    ): List<CollapsedTarget> {
        if (emptyRoots.isEmpty()) return emptyList()

        val remaining = emptyRoots.distinctBy { it.file.absolutePath }
        val targets = mutableListOf<CollapsedTarget>()
        val consumed = mutableSetOf<String>()

        for ((parentPath, children) in remaining.groupBy { it.parent?.file?.absolutePath }) {
            if (parentPath == null) continue
            val parent = children.first().parent ?: continue
            if (!isGroupableParent(parent.file, storageRoot)) continue

            val shouldGroup = children.size >= 2 || children.any { looksOpaqueFolderName(it.file.name) }
            if (!shouldGroup) continue

            targets += CollapsedTarget(
                folder = parent.file,
                cleanEmptyDescendantsOnly = parent.hasRealFiles,
                sizeBytes = children.sumOf { it.emptyBytes },
            )
            children.forEach { consumed.add(it.file.absolutePath) }
        }

        for (root in remaining) {
            if (root.file.absolutePath in consumed) continue

            val parent = root.parent
            if (looksOpaqueFolderName(root.file.name) &&
                parent != null &&
                parent.file.absolutePath != storageRoot.absolutePath &&
                !parent.file.name.equals(ANDROID_FOLDER, ignoreCase = true) &&
                parent.file.absolutePath !in consumed
            ) {
                val siblings = remaining.filter {
                    it.parent?.file?.absolutePath == parent.file.absolutePath &&
                        it.file.absolutePath !in consumed
                }
                targets += CollapsedTarget(
                    folder = parent.file,
                    cleanEmptyDescendantsOnly = parent.hasRealFiles,
                    sizeBytes = siblings.sumOf { it.emptyBytes },
                )
                siblings.forEach { consumed.add(it.file.absolutePath) }
                continue
            }

            targets += CollapsedTarget(
                folder = root.file,
                cleanEmptyDescendantsOnly = false,
                sizeBytes = root.emptyBytes,
            )
            consumed.add(root.file.absolutePath)
        }

        return targets.distinctBy { it.folder.absolutePath }
    }

    private fun isGroupableParent(parent: File, storageRoot: File): Boolean {
        if (parent.absolutePath == storageRoot.absolutePath) return false
        if (parent.name.equals(ANDROID_FOLDER, ignoreCase = true)) return false
        if (parent.name.equals(MEDIA_FOLDER, ignoreCase = true) &&
            parent.parentFile?.name.equals(ANDROID_FOLDER, ignoreCase = true) == true
        ) {
            return false
        }
        return true
    }

    private fun emptyFolderName(folder: File, storageRoot: File): String {
        val relative = relativeName(folder, storageRoot)
        val trimmed = relative.removePrefix("Android/media/")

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

    private fun relativeName(folder: File, storageRoot: File): String =
        runCatching { folder.relativeTo(storageRoot).path }
            .getOrDefault(folder.name)
            .replace('\\', '/')

    // ---- packages ------------------------------------------------------------------------------

    private fun apkInfo(apkFile: File): AppInfo {
        val packageInfo = apkPackageInfo(apkFile)
        val applicationInfo = packageInfo?.applicationInfo
        val dateModifiedRaw = apkFile.lastModified() / MILLIS_PER_SECOND

        return AppInfo(
            appName = apkFile.name,
            path = apkFile.absolutePath,
            sizeKb = (apkFile.length() / BYTES_PER_KB).toInt(),
            installed = isInstalledApk(packageInfo),
            icon = applicationInfo?.loadIcon(context.packageManager),
            lastUsedLabel = context.getString(R.string.app_not_in_use),
            lastUsedTimeMs = 0L,
            readableDate = dateModifiedRaw.toReadableDate(),
            dateModifiedRaw = dateModifiedRaw,
        )
    }

    private fun apkPackageInfo(apkFile: File): PackageInfo? = runCatching {
        val packageInfo = context.packageManager.getPackageArchiveInfo(apkFile.absolutePath, 0)
            ?: return null

        packageInfo.applicationInfo?.let { applicationInfo ->
            applicationInfo.sourceDir = apkFile.absolutePath
            applicationInfo.publicSourceDir = apkFile.absolutePath
        }
        packageInfo
    }.getOrNull()

    private fun isInstalledApk(packageInfo: PackageInfo?): Boolean {
        val packageName = packageInfo?.packageName ?: return false
        return isPackageInstalled(packageName)
    }

    private fun installedPackageNames(): Set<String> {
        val installed = mutableSetOf<String>()

        runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
                .mapTo(installed) { it.packageName }
        }

        residualAppFolderPackages.values.forEach { packages ->
            packages.forEach { packageName ->
                if (isPackageInstalled(packageName)) installed.add(packageName)
            }
        }

        return installed
    }

    private fun isPackageInstalled(packageName: String): Boolean = runCatching {
        @Suppress("DEPRECATION")
        context.packageManager.getPackageInfo(packageName, 0)
        true
    }.getOrDefault(false)

    private fun storageBlockSizeBytes(storageRoot: File): Long =
        runCatching { StatFs(storageRoot.path).blockSizeLong }
            .getOrNull()
            ?.takeIf { it > 0L }
            ?: DEFAULT_BLOCK_SIZE_BYTES

    // ---- traversal state -----------------------------------------------------------------------

    private class Branch(
        val emptyRootDepth: Int,
        val parentNode: DirNode?,
        val underAndroid: Boolean = false,
        val mediaPackageDepth: Int = NO_MEDIA_PACKAGE,
        val isAndroidMediaRoot: Boolean = false,
        val skipResidualFiles: Boolean = false,
        val captures: List<Capture> = emptyList(),
        val folderSizes: List<FolderSize> = emptyList(),
    )

    private class Capture(val bucket: Bucket, val startDepth: Int)

    private class FolderSize(val folder: File) {
        var bytes = 0L
    }

    private class Bucket {
        val items = mutableListOf<JunkFile>()
        private val seenPaths = mutableSetOf<String>()

        fun addFile(file: File, sizeBytes: Long) {
            if (!seenPaths.add(file.absolutePath)) return
            items += JunkFile(name = file.name, path = file.absolutePath, sizeBytes = sizeBytes)
        }

        fun addFolder(folder: File, sizeBytes: Long) {
            if (!seenPaths.add(folder.absolutePath)) return
            items += JunkFile(name = folder.name, path = folder.absolutePath, sizeBytes = sizeBytes)
        }
    }

    private class Buckets(
        val storageRoot: File,
        val minFolderSizeBytes: Long,
        val installedPackages: Set<String>,
        val ensureActive: () -> Unit,
    ) {
        val apkFiles = mutableListOf<AppInfo>()
        val leftover = Bucket()
        val cache = Bucket()
        val temp = Bucket()
        val residual = Bucket()
        val thumbnailFiles = mutableListOf<JunkFile>()
        val mediaRegionRoots = mutableListOf<DirNode>()
        val emptyRoots = mutableListOf<DirNode>()
    }

    private class DirNode(
        val file: File,
        val parent: DirNode?,
    ) {
        val children = mutableListOf<DirNode>()
        var hasRealFiles = false
        var emptyBytes = 0L
        private var totalFileBytes = 0L

        fun markUnreadable(minFolderSizeBytes: Long) {
            hasRealFiles = true
            emptyBytes = minFolderSizeBytes
        }

        fun aggregate(
            ownFileBytes: Long,
            hasOwnRealFile: Boolean,
            isEmptyDirectory: Boolean,
            minFolderSizeBytes: Long,
        ) {
            totalFileBytes = ownFileBytes + children.sumOf { it.totalFileBytes }
            hasRealFiles = hasOwnRealFile || children.any { it.hasRealFiles }
            emptyBytes = when {
                totalFileBytes > 0L -> totalFileBytes
                isEmptyDirectory -> minFolderSizeBytes
                else -> children.sumOf { it.emptyBytes }.coerceAtLeast(minFolderSizeBytes)
            }
        }
    }

    private data class CollapsedTarget(
        val folder: File,
        val cleanEmptyDescendantsOnly: Boolean,
        val sizeBytes: Long,
    )

    private companion object {
        const val ANDROID_FOLDER = "android"
        const val MEDIA_FOLDER = "media"
        const val APK_EXTENSION = "apk"

        const val OUTSIDE_EMPTY_REGION = -1
        const val NO_MEDIA_PACKAGE = -1

        const val MAX_WALK_DEPTH = 20
        const val FOLDER_MATCH_MAX_DEPTH = 9
        const val FOLDER_CONTENT_MAX_DEPTH = 10
        const val TEMP_FILE_MAX_DEPTH = 6
        const val RESIDUAL_FILE_MAX_DEPTH = 7
        const val MAX_EMPTY_RESULTS = 5_000

        const val DEFAULT_BLOCK_SIZE_BYTES = 4_096L
        const val BYTES_PER_KB = 1024L
        const val MILLIS_PER_SECOND = 1000L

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
