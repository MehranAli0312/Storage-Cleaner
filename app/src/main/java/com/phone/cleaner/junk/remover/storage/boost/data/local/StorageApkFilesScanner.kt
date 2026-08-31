package com.phone.cleaner.junk.remover.storage.boost.data.local

import android.content.Context
import android.content.pm.PackageInfo
import android.os.Environment
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.util.toReadableDate
import java.io.File

class StorageApkFilesScanner(
    private val context: Context
) {

    fun scanStorageApkFiles(): List<AppInfo> {

        val result = mutableListOf<AppInfo>()

        val root =
            Environment.getExternalStorageDirectory()

        scanDirectory(
            root,
            result
        )

        return result
    }

    private fun scanDirectory(
        directory: File,
        result: MutableList<AppInfo>
    ) {

        directory.listFiles()?.forEach { file ->

            if (file.isDirectory) {

                scanDirectory(
                    file,
                    result
                )

            } else {

                if (
                    file.extension.equals(
                        "apk",
                        true
                    )
                ) {

                    val packageInfo = getApkPackageInfo(file)
                    val appInfo = packageInfo?.applicationInfo

                    val dateModifiedRaw = file.lastModified() / 1000L

                    result.add(
                        AppInfo(
                            appName = file.name,
                            path = file.absolutePath,
                            sizeKb = (file.length() / 1024).toInt(),
                            installed = isInstalledApk(packageInfo),
                            icon = appInfo?.loadIcon(context.packageManager),
                            lastUsedLabel = context.getString(com.phone.cleaner.junk.remover.storage.boost.R.string.app_not_in_use),
                            lastUsedTimeMs = 0L,
                            readableDate = dateModifiedRaw.toReadableDate(),
                            dateModifiedRaw = dateModifiedRaw,
                        )
                    )
                }
            }
        }
    }

    private fun getApkPackageInfo(apkFile: File): PackageInfo? {
        return try {
            val packageInfo = context.packageManager.getPackageArchiveInfo(
                apkFile.absolutePath,
                0
            ) ?: return null

            packageInfo.applicationInfo?.let { appInfo ->
                appInfo.sourceDir = apkFile.absolutePath
                appInfo.publicSourceDir = apkFile.absolutePath
            }

            packageInfo
        } catch (_: Exception) {
            null
        }
    }

    private fun isInstalledApk(packageInfo: PackageInfo?): Boolean {
        val packageName = packageInfo?.packageName ?: return false

        return try {
            context.packageManager.getPackageInfo(packageName, 0)
            true
        } catch (_: Exception) {
            false
        }
    }
}
