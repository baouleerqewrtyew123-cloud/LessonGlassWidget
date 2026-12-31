package com.glassschool.widget.data

import org.json.JSONObject
import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * User-defined countdown to a date of their choice (birthday, exam, trip…).
 * Shown as a small chip in the corner of the home-screen widget and hidden
 * automatically once the date has passed.
 */
data class EventCountdown(
    val title: String = "",
    val date: LocalDate? = null,
) {
    val isSet: Boolean get() = title.isNotBlank() && date != null

    fun sanitize(): EventCountdown = copy(title = title.trim().take(MAX_TITLE_LENGTH))

    /** Chip text for the widget corner; blank when nothing is set or the date has passed. */
    fun chipText(today: LocalDate): String {
        val target = date ?: return ""
        val clean = title.trim()
        if (clean.isEmpty()) return ""
        val days = ChronoUnit.DAYS.between(today, target)
        val label = clean.uppercase(Locale.ROOT)
        return when {
            days > 0 -> "$label · $days ДН."
            days == 0L -> "$label · СЕГОДНЯ"
            else -> ""
        }
    }

    fun isShownOn(today: LocalDate): Boolean = chipText(today).isNotBlank()

    companion object {
        const val MAX_TITLE_LENGTH = 18
    }
}

object EventCountdownJson {
    fun encode(event: EventCountdown): String {
        val clean = event.sanitize()
        return JSONObject()
            .put("title", clean.title)
            .put("date", clean.date?.toString() ?: "")
            .toString()
    }

    fun decode(raw: String?): EventCountdown {
        if (raw.isNullOrBlank()) return EventCountdown()
        return runCatching {
            val root = JSONObject(raw)
            val date = root.optString("date")
                .takeIf { it.isNotBlank() }
                ?.let { runCatching { LocalDate.parse(it) }.getOrNull() }
            EventCountdown(title = root.optString("title", ""), date = date).sanitize()
        }.getOrDefault(EventCountdown())
    }
}
