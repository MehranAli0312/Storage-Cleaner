package com.phone.cleaner.junk.remover.storage.boost.ui.screens.process.data

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.net.Uri
import android.provider.Settings
import androidx.core.content.FileProvider
import com.phone.cleaner.junk.remover.storage.boost.R
import com.phone.cleaner.junk.remover.storage.boost.domain.models.AppInfo
import com.phone.cleaner.junk.remover.storage.boost.ui.activity.MainActivity
import com.example.common.showToast
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

internal object ProcessManagerAppActions {

    /**
     * [finishWhenLeft] makes App Info drop off the back stack once the user leaves it, so the
     * stop flow never resurfaces a settings page it already handled.
     */
    fun openSettings(
        context: Context,
        packageName: String,
        finishWhenLeft: Boolean = false,
    ) {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
            data = Uri.fromParts("package", packageName, null)
            if (finishWhenLeft) addFlags(Intent.FLAG_ACTIVITY_NO_HISTORY)
        }
        context.startActivity(intent)
    }

    fun bringAppToFront(context: Context) {
        val intent = Intent(context, MainActivity::class.java).apply {
            addFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT)
            addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            if (context !is Activity) addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(intent)
    }

    fun isForceStopped(context: Context, packageName: String): Boolean {
        return runCatching {
            val flags = context.packageManager.getApplicationInfo(packageName, 0).flags
            flags and ApplicationInfo.FLAG_STOPPED != 0
        }.getOrDefault(false)
    }

    fun uninstall(context: Context, packageName: String) {
        context.startActivity(
            Intent(Intent.ACTION_DELETE, Uri.fromParts("package", packageName, null)),
        )
    }

    fun openPlayStore(context: Context, packageName: String) {
        val marketIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("market://details?id=$packageName"),
        )
        try {
            context.startActivity(marketIntent)
        } catch (_: ActivityNotFoundException) {
            context.startActivity(
                Intent(
                    Intent.ACTION_VIEW,
                    Uri.parse("https://play.google.com/store/apps/details?id=$packageName"),
                ),
            )
        }
    }

    fun launchApp(context: Context, packageName: String) {
        val launchIntent = context.packageManager.getLaunchIntentForPackage(packageName)
        if (launchIntent != null) {
            context.startActivity(launchIntent)
        } else {
            context.showToast(context.getString(R.string.unable_to_open_app))
        }
    }

    /** The APK is copied into the cache so it can be handed out through the FileProvider. */
    suspend fun shareApk(context: Context, app: AppInfo) {
        val sharedUri = withContext(Dispatchers.IO) {
            runCatching {
                val source = File(app.path)
                if (!source.exists() || !source.canRead()) return@runCatching null

                val shareDir = File(context.cacheDir, "apk_share").apply { mkdirs() }
                val dest = File(shareDir, "${app.packageName}.apk")
                source.copyTo(dest, overwrite = true)

                FileProvider.getUriForFile(
                    context,
                    "${context.packageName}.fileprovider",
                    dest,
                )
            }.getOrNull()
        }

        if (sharedUri == null) {
            context.showToast(context.getString(R.string.unable_to_share_apk))
            return
        }

        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/vnd.android.package-archive"
            putExtra(Intent.EXTRA_STREAM, sharedUri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        context.startActivity(
            Intent.createChooser(shareIntent, context.getString(R.string.share_apk)),
        )
    }
}
