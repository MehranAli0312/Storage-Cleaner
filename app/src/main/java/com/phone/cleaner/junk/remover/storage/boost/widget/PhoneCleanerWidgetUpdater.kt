package com.phone.cleaner.junk.remover.storage.boost.widget

import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.glance.appwidget.GlanceAppWidgetManager

object PhoneCleanerWidgetUpdater {

    private val widget = PhoneCleanerWidget()

    suspend fun update(context: Context, junkSizeBytes: Long) {
        val appContext = context.applicationContext
        PhoneCleanerWidgetStorage.saveJunkSizeBytes(appContext, junkSizeBytes)

        val manager = GlanceAppWidgetManager(appContext)
        val glanceIds = manager.getGlanceIds(PhoneCleanerWidget::class.java)

        glanceIds.forEach { glanceId ->
            widget.update(appContext, glanceId)
        }

        val appWidgetManager = AppWidgetManager.getInstance(appContext)
        val componentName = ComponentName(appContext, PhoneCleanerWidgetReceiver::class.java)
        val widgetIds = appWidgetManager.getAppWidgetIds(componentName)
        if (widgetIds.isNotEmpty()) {
            val updateIntent = Intent(AppWidgetManager.ACTION_APPWIDGET_UPDATE).apply {
                component = componentName
                putExtra(AppWidgetManager.EXTRA_APPWIDGET_IDS, widgetIds)
            }
            appContext.sendBroadcast(updateIntent)
        }
    }
}
