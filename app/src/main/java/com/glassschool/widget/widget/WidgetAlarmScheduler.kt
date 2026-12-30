package com.glassschool.widget.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.glassschool.widget.core.ScheduleEngine
import com.glassschool.widget.data.ScheduleRepository
import java.time.ZonedDateTime

/**
 * Wakes the widget exactly at the next bell when the system allows exact alarms, otherwise uses
 * an inexact idle-safe alarm. A 6-hour fallback keeps the widget fresh even on long weekends.
 */
object WidgetAlarmScheduler {
    private const val REQUEST_CODE = 4107
    private const val FALLBACK_INTERVAL_MS = 6 * 60 * 60 * 1000L
    private const val TRANSITION_PADDING_MS = 1_500L

    fun schedule(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = tickIntent(appContext)
        val nowMs = System.currentTimeMillis()
        val repository = ScheduleRepository(appContext)
        val vacations = repository.loadVacations()
        val nextTransition = ScheduleEngine.nextTransitionMillis(
            repository.loadSchedule(),
            ZonedDateTime.now(),
            vacations,
        )
        if (nextTransition == null && vacations.isEmpty()) {
            alarmManager.cancel(pendingIntent)
            return
        }

        val triggerAt = minOf(
            nextTransition?.plus(TRANSITION_PADDING_MS) ?: Long.MAX_VALUE,
            nowMs + FALLBACK_INTERVAL_MS,
        ).coerceAtLeast(nowMs + TRANSITION_PADDING_MS)

        val exactAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        val scheduled = runCatching {
            if (exactAllowed) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent,
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent,
                )
            }
        }.isSuccess

        if (!scheduled) {
            runCatching {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    triggerAt,
                    pendingIntent,
                )
            }
        }
    }

    fun cancel(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(tickIntent(appContext))
    }

    private fun tickIntent(context: Context): PendingIntent {
        val intent = Intent(context, ScheduleWidgetProvider::class.java).apply {
            action = ScheduleWidgetProvider.ACTION_TICK
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
