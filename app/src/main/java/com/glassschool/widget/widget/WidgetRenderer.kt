package com.glassschool.widget.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.content.Context
import android.content.Intent
import android.os.SystemClock
import android.util.TypedValue
import android.view.View
import android.widget.RemoteViews
import androidx.core.content.ContextCompat
import com.glassschool.widget.MainActivity
import com.glassschool.widget.R
import com.glassschool.widget.core.ScheduleEngine
import com.glassschool.widget.core.formatDaysHours
import com.glassschool.widget.data.AppTheme
import com.glassschool.widget.data.BackgroundSettings
import com.glassschool.widget.data.ScheduleRepository
import com.glassschool.widget.data.WidgetBackgroundMode
import java.time.ZonedDateTime

object WidgetRenderer {
    private const val DAY_MS = 24L * 60L * 60L * 1000L

    fun update(context: Context, manager: AppWidgetManager, widgetId: Int) {
        val repository = ScheduleRepository(context)
        val schedule = repository.loadSchedule()
        val theme = repository.loadTheme()
        val appearance = repository.loadAppearance()
        val vacations = repository.loadVacations()
        val dayOffs = repository.loadDayOffs()
        val background = repository.loadBackground()
        val now = ZonedDateTime.now()
        val state = ScheduleEngine.stateAt(
            schedule = schedule,
            now = now,
            timeFormat = appearance.timeFormat,
            vacations = vacations,
            dayOffs = dayOffs,
        )
        val eventChip = repository.loadEventCountdown().chipText(now.toLocalDate())

        val views = RemoteViews(context.packageName, R.layout.widget_schedule)
        applyBackground(context, views, theme, background)
        val accent = ContextCompat.getColor(context, accentFor(theme))
        applyFontScale(views, appearance.fontScale)

        views.setTextViewText(R.id.widget_day, state.dayLabel)
        views.setTextViewText(R.id.widget_hero, state.hero)
        views.setTextViewText(R.id.widget_details, state.details)
        views.setTextViewText(R.id.widget_countdown_label, state.countdownLabel)
        views.setTextColor(R.id.widget_countdown_label, accent)
        views.setTextViewText(R.id.widget_next_label, state.nextLabel)
        views.setTextViewText(R.id.widget_next, state.nextText)

        if (state.vacationChip.isNotBlank()) {
            views.setViewVisibility(R.id.widget_vacation, View.VISIBLE)
            views.setTextViewText(R.id.widget_vacation, state.vacationChip)
            views.setTextColor(R.id.widget_vacation, accent)
        } else {
            views.setViewVisibility(R.id.widget_vacation, View.GONE)
        }

        if (eventChip.isNotBlank()) {
            views.setViewVisibility(R.id.widget_event, View.VISIBLE)
            views.setTextViewText(R.id.widget_event, eventChip)
            views.setTextColor(R.id.widget_event, accent)
        } else {
            views.setViewVisibility(R.id.widget_event, View.GONE)
        }

        val targetAt = state.targetAtMillis
        val remaining = targetAt?.let { maxOf(0L, it - System.currentTimeMillis()) }
        if (targetAt != null && remaining != null && remaining < DAY_MS) {
            views.setViewVisibility(R.id.widget_countdown, View.VISIBLE)
            views.setViewVisibility(R.id.widget_vacation_days, View.GONE)
            views.setTextColor(R.id.widget_countdown, accent)
            // Chronometer counts down to a SystemClock.elapsedRealtime() base natively in the launcher.
            val base = SystemClock.elapsedRealtime() + remaining
            views.setChronometerCountDown(R.id.widget_countdown, true)
            views.setChronometer(R.id.widget_countdown, base, "%s", true)
        } else {
            views.setViewVisibility(R.id.widget_countdown, View.GONE)
            val bigText = when {
                remaining != null -> formatDaysHours(remaining)
                state.vacationBigText.isNotBlank() -> state.vacationBigText
                else -> ""
            }
            if (bigText.isNotBlank()) {
                views.setViewVisibility(R.id.widget_vacation_days, View.VISIBLE)
                views.setTextViewText(R.id.widget_vacation_days, bigText)
                views.setTextColor(R.id.widget_vacation_days, accent)
            } else {
                views.setViewVisibility(R.id.widget_vacation_days, View.GONE)
            }
        }

        views.setOnClickPendingIntent(R.id.widget_root, openAppIntent(context))
        views.setOnClickPendingIntent(R.id.widget_refresh, refreshIntent(context))
        val vacationSpeech = if (state.vacationChip.isNotBlank()) " ${state.vacationChip}." else ""
        val eventSpeech = if (eventChip.isNotBlank()) " ${eventChip.lowercase()}." else ""
        views.setContentDescription(
            R.id.widget_root,
            "${state.dayLabel}. ${state.hero}. ${state.details}.$eventSpeech$vacationSpeech " +
                "${state.countdownLabel}. ${state.nextLabel}: ${state.nextText}",
        )

        manager.updateAppWidget(widgetId, views)
    }

    private fun applyBackground(
        context: Context,
        views: RemoteViews,
        theme: AppTheme,
        background: BackgroundSettings,
    ) {
        val image = when (background.widgetMode) {
            WidgetBackgroundMode.IMAGE -> WidgetBackgrounds.render(background)
            else -> null
        }
        when {
            image != null -> {
                views.setViewVisibility(R.id.widget_bg_image, View.VISIBLE)
                views.setImageViewBitmap(R.id.widget_bg_image, image)
                views.setInt(R.id.widget_root, "setBackgroundResource", R.drawable.widget_bg_frame)
            }

            background.widgetMode == WidgetBackgroundMode.CLEAR -> {
                views.setViewVisibility(R.id.widget_bg_image, View.GONE)
                views.setInt(R.id.widget_root, "setBackgroundResource", R.drawable.widget_bg_clear)
            }

            else -> {
                views.setViewVisibility(R.id.widget_bg_image, View.GONE)
                views.setInt(R.id.widget_root, "setBackgroundResource", backgroundFor(theme))
            }
        }
    }

    private fun applyFontScale(views: RemoteViews, scale: Float) {
        val factor = scale.coerceIn(0.8f, 1.4f)
        views.setTextViewTextSize(R.id.widget_day, TypedValue.COMPLEX_UNIT_SP, 9f * factor)
        views.setTextViewTextSize(R.id.widget_hero, TypedValue.COMPLEX_UNIT_SP, 23f * factor)
        views.setTextViewTextSize(R.id.widget_details, TypedValue.COMPLEX_UNIT_SP, 10f * factor)
        views.setTextViewTextSize(R.id.widget_countdown_label, TypedValue.COMPLEX_UNIT_SP, 8.5f * factor)
        views.setTextViewTextSize(R.id.widget_countdown, TypedValue.COMPLEX_UNIT_SP, 20f * factor)
        views.setTextViewTextSize(R.id.widget_next_label, TypedValue.COMPLEX_UNIT_SP, 8.5f * factor)
        views.setTextViewTextSize(R.id.widget_next, TypedValue.COMPLEX_UNIT_SP, 10.5f * factor)
        views.setTextViewTextSize(R.id.widget_vacation, TypedValue.COMPLEX_UNIT_SP, 8.5f * factor)
        views.setTextViewTextSize(R.id.widget_vacation_days, TypedValue.COMPLEX_UNIT_SP, 20f * factor)
        views.setTextViewTextSize(R.id.widget_event, TypedValue.COMPLEX_UNIT_SP, 9f * factor)
    }

    private fun backgroundFor(theme: AppTheme): Int = when (theme) {
        AppTheme.GRAPHITE -> R.drawable.widget_bg_graphite
        AppTheme.CRIMSON -> R.drawable.widget_bg_crimson
        AppTheme.BLUE -> R.drawable.widget_bg_blue
        AppTheme.PURPLE -> R.drawable.widget_bg_purple
        AppTheme.GREEN -> R.drawable.widget_bg_green
        AppTheme.ORANGE -> R.drawable.widget_bg_orange
        AppTheme.YELLOW -> R.drawable.widget_bg_yellow
        AppTheme.TEAL -> R.drawable.widget_bg_teal
        AppTheme.PINK -> R.drawable.widget_bg_pink
        AppTheme.MINIMAL -> R.drawable.widget_bg_minimal
    }

    private fun accentFor(theme: AppTheme): Int = when (theme) {
        AppTheme.GRAPHITE -> R.color.widget_accent_graphite
        AppTheme.CRIMSON -> R.color.widget_accent_crimson
        AppTheme.BLUE -> R.color.widget_accent_blue
        AppTheme.PURPLE -> R.color.widget_accent_purple
        AppTheme.GREEN -> R.color.widget_accent_green
        AppTheme.ORANGE -> R.color.widget_accent_orange
        AppTheme.YELLOW -> R.color.widget_accent_yellow
        AppTheme.TEAL -> R.color.widget_accent_teal
        AppTheme.PINK -> R.color.widget_accent_pink
        AppTheme.MINIMAL -> R.color.widget_accent_minimal
    }

    private fun openAppIntent(context: Context): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(
            context,
            2001,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun refreshIntent(context: Context): PendingIntent {
        val intent = Intent(context, ScheduleWidgetProvider::class.java).apply {
            action = ScheduleWidgetProvider.ACTION_REFRESH
        }
        return PendingIntent.getBroadcast(
            context,
            2002,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }
}
