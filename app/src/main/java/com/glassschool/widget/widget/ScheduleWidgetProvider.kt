package com.glassschool.widget.widget

import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.os.Bundle

class ScheduleWidgetProvider : AppWidgetProvider() {
    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        appWidgetIds.forEach { widgetId ->
            WidgetRenderer.update(context, appWidgetManager, widgetId)
        }
        WidgetAlarmScheduler.schedule(context)
    }

    override fun onAppWidgetOptionsChanged(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetId: Int,
        newOptions: Bundle,
    ) {
        WidgetRenderer.update(context, appWidgetManager, appWidgetId)
        WidgetAlarmScheduler.schedule(context)
    }

    override fun onEnabled(context: Context) {
        updateAll(context)
    }

    override fun onDisabled(context: Context) {
        WidgetAlarmScheduler.cancel(context)
    }

    override fun onReceive(context: Context, intent: Intent) {
        super.onReceive(context, intent)
        when (intent.action) {
            ACTION_REFRESH, ACTION_TICK -> updateAll(context)
        }
    }

    companion object {
        const val ACTION_REFRESH = "com.glassschool.widget.action.REFRESH"
        const val ACTION_TICK = "com.glassschool.widget.action.TICK"

        fun updateAll(context: Context) {
            val appContext = context.applicationContext
            val manager = AppWidgetManager.getInstance(appContext)
            val widgetIds = manager.getAppWidgetIds(
                ComponentName(appContext, ScheduleWidgetProvider::class.java),
            )
            if (widgetIds.isEmpty()) {
                WidgetAlarmScheduler.cancel(appContext)
                return
            }
            widgetIds.forEach { widgetId ->
                WidgetRenderer.update(appContext, manager, widgetId)
            }
            WidgetAlarmScheduler.schedule(appContext)
        }
    }
}
