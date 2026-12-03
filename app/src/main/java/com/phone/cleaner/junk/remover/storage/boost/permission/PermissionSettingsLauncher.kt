package com.phone.cleaner.junk.remover.storage.boost.permission

import android.content.Context
import android.content.Intent

object PermissionSettingsLauncher {

    fun open(context: Context, requests: List<PermissionSettingsRequest>) {
        requests.forEach { request ->
            if (start(context, request.intent)) return
        }
    }

    private fun start(context: Context, intent: Intent): Boolean = runCatching {
        context.startActivity(Intent(intent).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK))
    }.isSuccess
}
