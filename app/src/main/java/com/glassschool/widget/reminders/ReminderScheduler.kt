package com.glassschool.widget.reminders

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.glassschool.widget.core.ScheduleEngine
import com.glassschool.widget.data.ScheduleRepository
import com.glassschool.widget.data.formatMinutes
import java.time.ZonedDateTime

/** Schedules a notification before the first lesson of the next school day. */
object ReminderScheduler {
    const val EXTRA_TEXT = "reminder_text"
    private const val REQUEST_CODE = 5219
    private const val ACTION_REMINDER = "com.glassschool.widget.action.REMINDER"

    fun schedule(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val repository = ScheduleRepository(appContext)
        val settings = repository.loadReminder().normalized()
        val cancelIntent = reminderIntent(appContext, "")
        if (!settings.enabled) {
            alarmManager.cancel(cancelIntent)
            return
        }

        val info = ScheduleEngine.nextReminder(
            schedule = repository.loadSchedule(),
            now = ZonedDateTime.now(),
            vacations = repository.loadVacations(),
            dayOffs = repository.loadDayOffs(),
            minutesBefore = settings.minutesBefore,
        )
        if (info == null) {
            alarmManager.cancel(cancelIntent)
            return
        }

        val text = buildString {
            append(settings.message)
            append(" · ")
            append(formatMinutes(info.startMin))
            if (info.subject.isNotBlank()) {
                append(" · ")
                append(info.subject)
            }
        }
        val intent = reminderIntent(appContext, text)
        val exactAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            alarmManager.canScheduleExactAlarms()
        val scheduled = runCatching {
            if (exactAllowed) {
                alarmManager.setExactAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    info.triggerAtMillis,
                    intent,
                )
            } else {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    info.triggerAtMillis,
                    intent,
                )
            }
        }.isSuccess
        if (!scheduled) {
            runCatching {
                alarmManager.setAndAllowWhileIdle(
                    AlarmManager.RTC_WAKEUP,
                    info.triggerAtMillis,
                    intent,
                )
            }
        }
    }

    fun cancel(context: Context) {
        val appContext = context.applicationContext
        val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        alarmManager.cancel(reminderIntent(appContext, ""))
    }

    private fun reminderIntent(context: Context, text: String): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            action = ACTION_REMINDER
            putExtra(EXTRA_TEXT, text)
        }
        return PendingIntent.getBroadcast(
            context,
            REQUEST_CODE,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
