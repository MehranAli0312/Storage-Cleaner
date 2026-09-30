package com.phone.cleaner.junk.remover.storage.boost.permission

import android.app.Activity
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import com.phone.cleaner.junk.remover.storage.boost.ads.ExternalScreenLaunch
import com.phone.cleaner.junk.remover.storage.boost.ui.activity.PermissionGuideActivity

object PermissionSettingsLauncher {

    fun open(context: Context, requests: List<PermissionSettingsRequest>) {
        val activity = context.findActivity()
        requests.forEach { request ->
            if (activity != null && startWithGuide(activity, request)) return
            if (startWithoutGuide(context, request.intent)) return
        }
    }

    private fun startWithGuide(activity: Activity, request: PermissionSettingsRequest): Boolean {
        val guide = request.guide ?: return false
        val settingsIntent = Intent(request.intent).apply {
            removeFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val guideIntent = PermissionGuideActivity.createIntent(activity, guide.key)
        return try {
            activity.startActivities(arrayOf(settingsIntent, guideIntent))
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    private fun startWithoutGuide(context: Context, intent: Intent): Boolean = runCatching {
        ExternalScreenLaunch.mark()
        context.startActivity(Intent(intent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.isSuccess

    private tailrec fun Context.findActivity(): Activity? = when (this) {
        is Activity -> this
        is ContextWrapper -> baseContext.findActivity()
        else -> null
    }
}
