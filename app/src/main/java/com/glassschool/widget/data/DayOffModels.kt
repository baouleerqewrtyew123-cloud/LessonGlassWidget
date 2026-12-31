package com.glassschool.widget.data

import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

/** A user-marked day off (one date or an inclusive range). */
data class DayOffPeriod(
    val start: LocalDate,
    val end: LocalDate,
) {
    val isValid: Boolean get() = !end.isBefore(start)

    fun contains(date: LocalDate): Boolean = !date.isBefore(start) && !date.isAfter(end)

    fun normalized(): DayOffPeriod = if (end.isBefore(start)) copy(end = start) else this
}

data class DayOffSettings(
    /** Weekdays that are always days off (e.g. Saturday), independent of the schedule. */
    val weeklyDays: Set<Weekday> = emptySet(),
    /** Explicit dates or ranges marked as days off. */
    val periods: List<DayOffPeriod> = emptyList(),
    /** Text shown on the widget when today is a day off. */
    val message: String = DEFAULT_MESSAGE,
) {
    fun isDayOff(date: LocalDate): Boolean =
        Weekday.fromDayOfWeek(date.dayOfWeek) in weeklyDays ||
            periods.any { it.contains(date) }

    fun sanitize(): DayOffSettings = copy(
        weeklyDays = weeklyDays.toSet(),
        periods = periods
            .filter { it.isValid }
            .map { it.normalized() }
            .distinct()
            .sortedWith(compareBy<DayOffPeriod> { it.start }.thenBy { it.end }),
        message = message.trim().take(80).ifBlank { DEFAULT_MESSAGE },
    )

    companion object {
        const val DEFAULT_MESSAGE = "Сегодня выходной — отдыхай"
    }
}

fun formatDayOffRange(period: DayOffPeriod): String =
    if (period.start == period.end) {
        formatVacationShortDate(period.start)
    } else {
        "${formatVacationShortDate(period.start)} — ${formatVacationShortDate(period.end)}"
    }

object DayOffJson {
    fun encode(settings: DayOffSettings): String {
        val clean = settings.sanitize()
        val weekly = JSONArray()
        clean.weeklyDays.sortedBy { it.iso }.forEach { weekly.put(it.iso) }
        val periods = JSONArray()
        clean.periods.forEach { period ->
            periods.put(
                JSONObject()
                    .put("start", period.start.toString())
                    .put("end", period.end.toString()),
            )
        }
        return JSONObject()
            .put("weekly", weekly)
            .put("periods", periods)
            .put("message", clean.message)
            .toString()
    }

    fun decode(raw: String?): DayOffSettings {
        if (raw.isNullOrBlank()) return DayOffSettings()
        return runCatching {
            val root = JSONObject(raw)
            val weeklyArray = root.optJSONArray("weekly") ?: JSONArray()
            val weekly = buildSet {
                for (i in 0 until weeklyArray.length()) {
                    val iso = weeklyArray.optInt(i, -1)
                    if (iso in 1..7) add(Weekday.fromIso(iso))
                }
            }
            val periodsArray = root.optJSONArray("periods") ?: JSONArray()
            val periods = buildList {
                for (i in 0 until periodsArray.length()) {
                    val item = periodsArray.optJSONObject(i) ?: continue
                    val start = runCatching { LocalDate.parse(item.optString("start")) }.getOrNull()
                        ?: continue
                    val end = runCatching { LocalDate.parse(item.optString("end")) }.getOrNull()
                        ?: continue
                    add(DayOffPeriod(start = start, end = end).normalized())
                }
            }
            DayOffSettings(
                weeklyDays = weekly,
                periods = periods,
                message = root.optString("message", DayOffSettings.DEFAULT_MESSAGE),
            ).sanitize()
        }.getOrDefault(DayOffSettings())
    }
}
