package com.lessonglass.widget.data

import java.time.DayOfWeek
import java.util.Locale

enum class AppTheme(val title: String) {
    GRAPHITE("Glass Dark"),
    CRIMSON("Crimson Glass"),
    BLUE("Blue Glass"),
    PURPLE("Violet Glass"),
    GREEN("Emerald Glass"),
    ORANGE("Orange Glass"),
    YELLOW("Solar Glass"),
    TEAL("Teal Glass"),
    PINK("Rose Glass"),
    MINIMAL("Minimal"),
}

enum class Weekday(
    val iso: Int,
    val title: String,
    val short: String,
    val inPhrase: String,
) {
    MONDAY(1, "Понедельник", "Пн", "в понедельник"),
    TUESDAY(2, "Вторник", "Вт", "во вторник"),
    WEDNESDAY(3, "Среда", "Ср", "в среду"),
    THURSDAY(4, "Четверг", "Чт", "в четверг"),
    FRIDAY(5, "Пятница", "Пт", "в пятницу"),
    SATURDAY(6, "Суббота", "Сб", "в субботу"),
    SUNDAY(7, "Воскресенье", "Вс", "в воскресенье");

    companion object {
        private val aliases: Map<String, Weekday> = buildMap {
            fun add(day: Weekday, vararg names: String) {
                names.forEach { put(normalize(it), day) }
            }
            add(MONDAY, "1", "monday", "mon", "понедельник", "пн", "пон")
            add(TUESDAY, "2", "tuesday", "tue", "tues", "вторник", "вт", "вто", "втор")
            add(WEDNESDAY, "3", "wednesday", "wed", "weds", "среда", "ср", "сре", "среду", "сред")
            add(THURSDAY, "4", "thursday", "thu", "thur", "thurs", "четверг", "чт", "чет", "четв")
            add(FRIDAY, "5", "friday", "fri", "пятница", "пт", "пят", "пятн", "пятницу")
            add(SATURDAY, "6", "saturday", "sat", "суббота", "сб", "суб", "субб", "субботу")
            add(SUNDAY, "7", "sunday", "sun", "воскресенье", "вс", "вос", "воскр")
        }

        private fun normalize(value: String): String =
            value.lowercase(Locale.ROOT)
                .replace('ё', 'е')
                .replace('й', 'и')
                .filter { it.isLetterOrDigit() }

        fun fromIso(iso: Int): Weekday =
            entries.firstOrNull { it.iso == iso } ?: MONDAY

        fun fromDayOfWeek(day: DayOfWeek): Weekday = fromIso(day.value)

        fun parse(raw: String?): Weekday? {
            if (raw.isNullOrBlank()) return null
            val key = normalize(raw)
            aliases[key]?.let { return it }
            for (length in 2..4) {
                aliases[key.take(length)]?.let { return it }
            }
            return null
        }
    }
}

data class Lesson(
    val startMin: Int,
    val endMin: Int,
    val subject: String,
    val room: String = "",
    val teacher: String = "",
) {
    /** Canonical 24-hour values used for storage and default formatting. */
    val startTime: String get() = formatMinutes(startMin)
    val endTime: String get() = formatMinutes(endMin)
    val timeRange: String get() = "$startTime–$endTime"
    val durationMin: Int get() = endMin - startMin
}

fun Lesson.startText(format: TimeFormat): String = formatMinutes(startMin, format)
fun Lesson.endText(format: TimeFormat): String = formatMinutes(endMin, format)
fun Lesson.rangeText(format: TimeFormat): String = formatTimeRange(startMin, endMin, format)

data class Schedule(
    val days: Map<Weekday, List<Lesson>> = emptyMap(),
) {
    val totalLessons: Int get() = days.values.sumOf { it.size }
    val hasLessons: Boolean get() = totalLessons > 0
    val schoolDays: Int get() = days.values.count { it.isNotEmpty() }

    fun lessonsFor(day: Weekday): List<Lesson> =
        days[day].orEmpty().sortedWith(
            compareBy<Lesson> { it.startMin }.thenBy { it.endMin }.thenBy { it.subject },
        )

    fun sanitized(): Schedule {
        val result = linkedMapOf<Weekday, List<Lesson>>()
        Weekday.entries.forEach { day ->
            val clean = days[day].orEmpty().mapNotNull { lesson ->
                val subject = lesson.subject.trim().replace(Regex("\\s+"), " ")
                if (subject.isEmpty()) return@mapNotNull null
                if (lesson.startMin !in 0..1439 || lesson.endMin !in 1..1439) return@mapNotNull null
                if (lesson.endMin <= lesson.startMin) return@mapNotNull null
                Lesson(
                    startMin = lesson.startMin,
                    endMin = lesson.endMin,
                    subject = subject,
                    room = lesson.room.trim(),
                    teacher = lesson.teacher.trim(),
                )
            }.distinct().sortedWith(
                compareBy<Lesson> { it.startMin }.thenBy { it.endMin }.thenBy { it.subject },
            )
            if (clean.isNotEmpty()) result[day] = clean
        }
        return Schedule(result)
    }
}

fun formatMinutes(totalMinutes: Int, format: TimeFormat = TimeFormat.H24): String {
    return when (format) {
        TimeFormat.H24 -> {
            val safe = totalMinutes.coerceIn(0, 23 * 60 + 59)
            String.format(Locale.US, "%02d:%02d", safe / 60, safe % 60)
        }

        TimeFormat.H12 -> {
            val (clock, suffix) = splitTo12(totalMinutes)
            "$clock $suffix"
        }
    }
}

fun formatTimeRange(startMin: Int, endMin: Int, format: TimeFormat): String {
    if (format == TimeFormat.H24) {
        return "${formatMinutes(startMin)}–${formatMinutes(endMin)}"
    }
    val (startClock, startSuffix) = splitTo12(startMin)
    val (endClock, endSuffix) = splitTo12(endMin)
    return if (startSuffix == endSuffix) {
        "$startClock–$endClock $startSuffix"
    } else {
        "$startClock $startSuffix – $endClock $endSuffix"
    }
}

private fun splitTo12(totalMinutes: Int): Pair<String, String> {
    val safe = totalMinutes.coerceIn(0, 23 * 60 + 59)
    val hour24 = safe / 60
    val minute = safe % 60
    val suffix = if (hour24 < 12) "AM" else "PM"
    val hour12 = when (val mod = hour24 % 12) {
        0 -> 12
        else -> mod
    }
    return String.format(Locale.US, "%d:%02d", hour12, minute) to suffix
}

fun parseTimeToMinutes(raw: String?): Int? {
    if (raw.isNullOrBlank()) return null
    val value = raw.trim()
        .uppercase(Locale.ROOT)
        .replace("A.M.", "AM")
        .replace("P.M.", "PM")
        .replace('：', ':')
        .replace('–', '-')
        .replace('—', '-')
        .replace('−', '-')
        .replace(Regex("\\s+"), " ")
    val match = Regex("""^(\d{1,2})\s*[:.\-]\s*(\d{2})(?:\s*[:.\-]\s*\d{2})?\s*([AP]M)?$""")
        .find(value) ?: return null
    val hours = match.groupValues[1].toIntOrNull() ?: return null
    val minutes = match.groupValues[2].toIntOrNull() ?: return null
    if (minutes !in 0..59) return null
    val meridiem = match.groupValues[3]
    if (meridiem.isNotEmpty()) {
        if (hours !in 1..12) return null
        val hour24 = when {
            meridiem == "AM" -> if (hours == 12) 0 else hours
            else -> if (hours == 12) 12 else hours + 12
        }
        return hour24 * 60 + minutes
    }
    if (hours !in 0..23) return null
    return hours * 60 + minutes
}

/** Finds the first two HH:mm values in strings like "08:30–09:15", "8.30 - 9.15" or "08:30". */
fun parseTimeRange(raw: String?): Pair<Int, Int>? {
    if (raw.isNullOrBlank()) return null
    val times = Regex("""(\d{1,2})\s*[:.]\s*(\d{2})""").findAll(raw).mapNotNull { match ->
        val hours = match.groupValues[1].toIntOrNull() ?: return@mapNotNull null
        val minutes = match.groupValues[2].toIntOrNull() ?: return@mapNotNull null
        if (hours !in 0..23 || minutes !in 0..59) return@mapNotNull null
        hours * 60 + minutes
    }.take(2).toList()
    if (times.size < 2) return null
    return times[0] to times[1]
}

fun formatRoom(raw: String): String {
    val room = raw.trim().trim(',', ';')
    if (room.isEmpty()) return ""
    val looksLikeNumber = Regex("""^\d+[а-яa-z]?$""", RegexOption.IGNORE_CASE).matches(room)
    return if (looksLikeNumber) "каб. $room" else room
}

fun formatDetails(vararg parts: String): String =
    parts.map { it.trim() }.filter { it.isNotEmpty() }.joinToString(" · ")

fun pluralLessons(count: Int): String {
    val mod100 = count % 100
    val mod10 = count % 10
    val word = when {
        mod100 in 11..14 -> "уроков"
        mod10 == 1 -> "урок"
        mod10 in 2..4 -> "урока"
        else -> "уроков"
    }
    return "$count $word"
}
