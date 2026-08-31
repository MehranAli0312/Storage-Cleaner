package com.phone.cleaner.junk.remover.storage.boost.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.os.Build
import com.phone.cleaner.junk.remover.storage.boost.R
import com.example.common.showToast

object WidgetPinHelper {

    sealed interface PinResult {
        data object PinRequested : PinResult
        data object AlreadyPinned : PinResult
        data object NotSupported : PinResult
    }

    fun isPhoneCleanerWidgetPinned(context: Context): Boolean {
        return getPhoneCleanerWidgetIds(context).isNotEmpty()
    }

    fun getPhoneCleanerWidgetIds(context: Context): IntArray {
        val appWidgetManager = AppWidgetManager.getInstance(context)
        val componentName = ComponentName(context, PhoneCleanerWidgetReceiver::class.java)
        return appWidgetManager.getAppWidgetIds(componentName)
    }

    suspend fun handlePhoneCleanerWidgetPin(
        context: Context,
        junkSizeBytes: Long,
    ): PinResult {
        if (isPhoneCleanerWidgetPinned(context)) {
            PhoneCleanerWidgetUpdater.update(context, junkSizeBytes)
            context.showToast(context.getString(R.string.widget_already_added))
            return PinResult.AlreadyPinned
        }

        val appWidgetManager = AppWidgetManager.getInstance(context)
        val componentName = ComponentName(context, PhoneCleanerWidgetReceiver::class.java)

        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O &&
            appWidgetManager.isRequestPinAppWidgetSupported
        ) {
            appWidgetManager.requestPinAppWidget(componentName, null, null)
            PinResult.PinRequested
        } else {
            context.showToast(context.getString(R.string.widget_pin_not_supported))
            PinResult.NotSupported
        }
    }
}
