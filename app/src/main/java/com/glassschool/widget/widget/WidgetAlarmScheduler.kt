package com.glassschool.widget.widget

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.glassschool.widget.core.ScheduleEngine
import com.glassschool.widget.data.ScheduleRepository
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit

/**
 * Wakes the widget exactly at the next bell when the system allows exact alarms, otherwise uses
 * an inexact idle-safe alarm. While the countdown is shown as "N дн M ч", the widget is refreshed
 * every hour and switches to the live Chronometer when less than 24 hours remain.
 */
object WidgetAlarmScheduler {
    private const val REQUEST_CODE = 4107
    private const val FALLBACK_INTERVAL_MS = 6 * 60 * 60 * 1000L
    private const val TRANSITION_PADDING_MS = 1_500L
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun schedule(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val pendingIntent = tickIntent(appContext)
        val now = ZonedDateTime.now()
        val nowMs = now.toInstant().toEpochMilli()
        val repository = ScheduleRepository(appContext)
        val vacations = repository.loadVacations()
        val dayOffs = repository.loadDayOffs()
        val eventShown = repository.loadEventCountdown().isShownOn(now.toLocalDate())
        val state = ScheduleEngine.stateAt(
            schedule = repository.loadSchedule(),
            now = now,
            timeFormat = repository.loadAppearance().timeFormat,
            vacations = vacations,
            dayOffs = dayOffs,
        )
        val nextTransition = state.targetAtMillis
        if (nextTransition == null &&
            vacations.isEmpty() &&
            dayOffs.weeklyDays.isEmpty() &&
            dayOffs.periods.isEmpty() &&
            !eventShown
        ) {
            alarmManager.cancel(pendingIntent)
            return
        }

        val candidates = mutableListOf<Long>()
        if (nextTransition != null) {
            candidates += nextTransition + TRANSITION_PADDING_MS
            val remaining = nextTransition - nowMs
            if (remaining > DAY_MS) {
                // Refresh the "days + hours" line at every hour boundary.
                candidates += now.truncatedTo(ChronoUnit.HOURS)
                    .plusHours(1)
                    .toInstant()
                    .toEpochMilli()
                // Switch from static text to the tick-per-second Chronometer at the 24 h mark.
                val switchToClock = nextTransition - DAY_MS
                if (switchToClock > nowMs) candidates += switchToClock + 1_000L
            }
        }
        if (eventShown) {
            // Re-render the custom countdown chip when the calendar day rolls over.
            val nextMidnight = now.toLocalDate()
                .plusDays(1)
                .atStartOfDay(now.zone)
                .toInstant()
                .toEpochMilli()
            candidates += nextMidnight + TRANSITION_PADDING_MS
        }
        candidates += nowMs + FALLBACK_INTERVAL_MS
        val triggerAt = candidates.minOrNull()!!.coerceAtLeast(nowMs + TRANSITION_PADDING_MS)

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
