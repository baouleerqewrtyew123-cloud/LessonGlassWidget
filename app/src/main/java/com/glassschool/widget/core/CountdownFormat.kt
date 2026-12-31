package com.glassschool.widget.core

import com.glassschool.widget.data.pluralDays
import java.util.Locale

/**
 * Long countdown in days and hours, e.g. "15 дней 8 ч" instead of "368:15:20".
 * Used for widget text and for the big countdown card when the target is more than a day away.
 */
fun formatDaysHours(milliseconds: Long): String {
    val totalMinutes = milliseconds.coerceAtLeast(0L) / 60_000L
    val days = (totalMinutes / (24 * 60)).toInt()
    val hours = ((totalMinutes % (24 * 60)) / 60).toInt()
    val minutes = (totalMinutes % 60).toInt()
    return when {
        days > 0 -> "${pluralDays(days)} $hours ч"
        hours > 0 -> "$hours ч $minutes мин"
        else -> "$minutes мин"
    }
}

/** Live clock format for short countdowns: H:MM:SS or MM:SS. */
fun formatShortClock(milliseconds: Long): String {
    val totalSeconds = milliseconds.coerceAtLeast(0L) / 1000L
    val hours = totalSeconds / 3600
    val minutes = (totalSeconds % 3600) / 60
    val seconds = totalSeconds % 60
    return if (hours > 0) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

/** Human-readable countdown for reminders, e.g. "1 ч" or "45 мин". */
fun formatReminderOffset(minutes: Int): String = when {
    minutes <= 0 -> "в начале урока"
    minutes < 60 -> "$minutes мин"
    minutes % 60 == 0 -> "${minutes / 60} ч"
    else -> "${minutes / 60} ч ${minutes % 60} мин"
}
