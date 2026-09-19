package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.content.pm.PackageManager
import android.os.Environment
import com.phone.cleaner.junk.remover.storage.boost.domain.models.JunkFile
import com.phone.cleaner.junk.remover.storage.boost.util.residualAppFolderPackages
import com.phone.cleaner.junk.remover.storage.boost.util.residualFileExtensions
import com.phone.cleaner.junk.remover.storage.boost.util.residualFolderNames
import java.io.File

class JunkResidualFilesScanner(private val context: Context) {

    fun scanJunkResidualFiles(): List<JunkFile> {
        val result = mutableListOf<JunkFile>()
        val seenPaths = mutableSetOf<String>()
        val externalRoot = Environment.getExternalStorageDirectory()
        val installedPackages = installedPackageNames()

        JunkFileScanSupport.scanDirectory(
            directory = File(externalRoot, "LOST.DIR"),
            result = result,
            seenPaths = seenPaths,
            collectAll = true,
            matchesFile = { true },
        )

        JunkFileScanSupport.findAndScanNamedFolders(
            directory = externalRoot,
            folderNames = residualFolderNames,
            result = result,
            seenPaths = seenPaths,
        )

        scanResidualFilesOnStorage(externalRoot, result, seenPaths)
        scanUninstalledAppFolders(externalRoot, installedPackages, result, seenPaths)

        return result
    }

    private fun scanUninstalledAppFolders(
        storageRoot: File,
        installedPackages: Set<String>,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>,
    ) {
        val rootChildren = JunkFileScanSupport.tryListFiles(storageRoot).orEmpty()
        for (child in rootChildren) {
            if (!child.isDirectory) continue
            if (child.name.equals("Android", ignoreCase = true)) continue
            if (!isUninstalledAppFolder(child.name, installedPackages)) continue
            addResidualFolder(child, result, seenPaths)
        }

        listOf(
            File(storageRoot, "Android/media"),
            File(storageRoot, "Android/data"),
            File(storageRoot, "Android/obb"),
        ).forEach { androidRoot ->
            scanPackageNamedResiduals(androidRoot, installedPackages, result, seenPaths)
        }
    }

    private fun scanPackageNamedResiduals(
        directory: File,
        installedPackages: Set<String>,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>,
    ) {
        if (!directory.isDirectory) return
        val children = JunkFileScanSupport.tryListFiles(directory) ?: return

        for (child in children) {
            if (!child.isDirectory) continue
            val packageName = child.name
            if (!looksLikePackageName(packageName)) continue
            if (packageName in installedPackages) continue
            if (packageName == context.packageName) continue
            addResidualFolder(child, result, seenPaths)
        }
    }

    private fun isUninstalledAppFolder(folderName: String, installedPackages: Set<String>): Boolean {
        val key = folderName.lowercase()
        val ownerPackages = residualAppFolderPackages[key] ?: return false
        return ownerPackages.none { it in installedPackages }
    }

    private fun looksLikePackageName(name: String): Boolean {
        if (!name.contains('.')) return false
        if (name.startsWith('.')) return false
        return PACKAGE_NAME_PATTERN.matches(name)
    }

    private fun addResidualFolder(
        folder: File,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>,
    ) {
        val path = folder.absolutePath
        if (!seenPaths.add(path)) return

        val sizeBytes = JunkFileScanSupport.directorySizeBytes(folder)
        if (sizeBytes <= 0L) return

        result.add(
            JunkFile(
                name = folder.name,
                path = path,
                sizeBytes = sizeBytes,
            ),
        )
    }

    private fun installedPackageNames(): Set<String> {
        val packageManager = context.packageManager
        val installed = mutableSetOf<String>()

        runCatching {
            @Suppress("DEPRECATION")
            packageManager.getInstalledApplications(PackageManager.GET_META_DATA)
                .mapTo(installed) { it.packageName }
        }

        residualAppFolderPackages.values.forEach { packages ->
            packages.forEach { packageName ->
                if (isPackageInstalled(packageName)) {
                    installed.add(packageName)
                }
            }
        }

        return installed
    }

    private fun isPackageInstalled(packageName: String): Boolean =
        runCatching {
            @Suppress("DEPRECATION")
            context.packageManager.getPackageInfo(packageName, 0)
            true
        }.getOrDefault(false)

    private fun scanResidualFilesOnStorage(
        root: File,
        result: MutableList<JunkFile>,
        seenPaths: MutableSet<String>,
        depth: Int = 0,
        maxDepth: Int = 6,
    ) {
        if (depth > maxDepth) return

        val children = JunkFileScanSupport.tryListFiles(root) ?: return

        for (child in children) {
            if (child.isFile && isResidualFile(child)) {
                JunkFileScanSupport.addFile(child, result, seenPaths)
            } else if (child.isDirectory) {
                if (child.name.equals("Android", ignoreCase = true) && depth == 0) continue
                if (depth == 0 && child.name.lowercase() in residualAppFolderPackages) continue
                scanResidualFilesOnStorage(child, result, seenPaths, depth + 1, maxDepth)
            }
        }
    }

    private fun isResidualFile(file: File): Boolean {
        val extension = file.extension.lowercase()
        if (extension in residualFileExtensions) return true

        val fileName = file.name.lowercase()
        return fileName.contains("crash") && fileName.endsWith(".txt")
    }

    private companion object {
        val PACKAGE_NAME_PATTERN = Regex("""^[a-zA-Z][a-zA-Z0-9_]*(\.[a-zA-Z][a-zA-Z0-9_]*)+$""")
    }
}
