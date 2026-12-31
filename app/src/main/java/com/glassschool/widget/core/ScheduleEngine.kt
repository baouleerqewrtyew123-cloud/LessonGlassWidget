package com.glassschool.widget.core

import com.glassschool.widget.data.DayOffSettings
import com.glassschool.widget.data.Lesson
import com.glassschool.widget.data.Schedule
import com.glassschool.widget.data.TimeFormat
import com.glassschool.widget.data.VacationCalendar
import com.glassschool.widget.data.VacationPeriod
import com.glassschool.widget.data.VacationPhase
import com.glassschool.widget.data.VacationStatus
import com.glassschool.widget.data.Weekday
import com.glassschool.widget.data.endText
import com.glassschool.widget.data.formatDetails
import com.glassschool.widget.data.formatRoom
import com.glassschool.widget.data.formatVacationDayMonth
import com.glassschool.widget.data.pluralDays
import com.glassschool.widget.data.pluralLessons
import com.glassschool.widget.data.rangeText
import com.glassschool.widget.data.startText
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.util.Locale

enum class WidgetPhase {
    NO_SCHEDULE,
    BEFORE_SCHOOL,
    IN_LESSON,
    IN_BREAK,
    AFTER_SCHOOL,
    DAY_OFF,
    VACATION,
}

data class WidgetState(
    val phase: WidgetPhase,
    val dayLabel: String,
    val hero: String,
    val details: String,
    val countdownLabel: String,
    val targetAtMillis: Long?,
    val nextLabel: String,
    val nextText: String,
    /** Upcoming vacation countdown shown as a small chip on the widget. */
    val vacationChip: String = "",
    /** Static big text (e.g. "5 дней") when there is no exact target to chronometer. */
    val vacationBigText: String = "",
)

/**
 * Pure time logic shared by the app UI, the home-screen widget and unit tests.
 * The widget renders [WidgetState] and uses [WidgetState.targetAtMillis] for a native Chronometer.
 */
data class ReminderInfo(
    val triggerAtMillis: Long,
    val lessonStartMillis: Long,
    val startMin: Int,
    val subject: String,
    val date: LocalDate,
)

object ScheduleEngine {
    fun stateAt(
        schedule: Schedule,
        now: ZonedDateTime,
        timeFormat: TimeFormat = TimeFormat.H24,
        vacations: List<VacationPeriod> = emptyList(),
        dayOffs: DayOffSettings = DayOffSettings(),
    ): WidgetState {
        val today = now.toLocalDate()
        val vacation = VacationCalendar.statusAt(vacations, today)
        if (vacation != null && vacation.phase == VacationPhase.ACTIVE) {
            return vacationState(schedule, now, vacation)
        }
        if (dayOffs.isDayOff(today)) {
            return dayOffState(schedule, now, dayOffs)
        }
        val base = regularStateAt(schedule, now, timeFormat)
        return if (vacation != null && vacation.phase == VacationPhase.UPCOMING) {
            base.copy(vacationChip = vacation.chipText())
        } else {
            base
        }
    }

    /**
     * Next reminder before the first lesson of a school day. Weekends without lessons,
     * marked days off and vacations are skipped.
     */
    fun nextReminder(
        schedule: Schedule,
        now: ZonedDateTime,
        vacations: List<VacationPeriod> = emptyList(),
        dayOffs: DayOffSettings = DayOffSettings(),
        minutesBefore: Int = 60,
    ): ReminderInfo? {
        if (!schedule.hasLessons) return null
        val nowMs = now.toInstant().toEpochMilli()
        val offsetMs = minutesBefore.coerceIn(0, 240) * 60_000L
        val today = now.toLocalDate()
        val cleanVacations = VacationCalendar.sanitize(vacations)
        for (offset in 0..370) {
            val date = today.plusDays(offset.toLong())
            if (cleanVacations.any { it.contains(date) }) continue
            if (dayOffs.isDayOff(date)) continue
            val lessons = schedule.lessonsFor(Weekday.fromDayOfWeek(date.dayOfWeek))
            if (lessons.isEmpty()) continue
            val first = lessons.first()
            val startMs = targetMillis(date, first.startMin, now.zone)
            val triggerMs = startMs - offsetMs
            if (triggerMs > nowMs + 1_000L) {
                return ReminderInfo(
                    triggerAtMillis = triggerMs,
                    lessonStartMillis = startMs,
                    startMin = first.startMin,
                    subject = first.subject,
                    date = date,
                )
            }
        }
        return null
    }

    private fun regularStateAt(
        schedule: Schedule,
        now: ZonedDateTime,
        timeFormat: TimeFormat,
    ): WidgetState {
        if (!schedule.hasLessons) return noSchedule()

        val today = now.toLocalDate()
        val zone = now.zone
        val nowSecond = now.toLocalTime().toSecondOfDay()
        val weekday = Weekday.fromDayOfWeek(today.dayOfWeek)
        val todays = schedule.lessonsFor(weekday)

        for ((index, lesson) in todays.withIndex()) {
            val startSecond = lesson.startMin * 60
            val endSecond = lesson.endMin * 60

            if (nowSecond < startSecond) {
                val previous = todays.getOrNull(index - 1)
                return if (previous == null) {
                    firstLessonState(
                        phase = WidgetPhase.BEFORE_SCHOOL,
                        date = today,
                        today = today,
                        lessons = todays,
                        zone = zone,
                        timeFormat = timeFormat,
                    )
                } else {
                    breakState(
                        today = today,
                        previous = previous,
                        next = lesson,
                        targetAt = targetMillis(today, lesson.startMin, zone),
                        timeFormat = timeFormat,
                    )
                }
            }

            if (nowSecond < endSecond) {
                val next = todays.getOrNull(index + 1)
                val upcoming = nextSchoolDay(schedule, today, 1)
                val (nextLabel, nextText) = when {
                    next != null -> "ДАЛЕЕ" to lessonLine(next, timeFormat)
                    upcoming != null -> "ДАЛЕЕ" to
                        "${relativeDay(upcoming.first, today)} · ${upcoming.second.first().subject}"
                    else -> "ПОСЛЕ УРОКОВ" to "Уроков больше нет"
                }
                return WidgetState(
                    phase = WidgetPhase.IN_LESSON,
                    dayLabel = labelFor(today, today),
                    hero = lesson.subject,
                    details = formatDetails(
                        lesson.rangeText(timeFormat),
                        formatRoom(lesson.room),
                        lesson.teacher,
                    ),
                    countdownLabel = if (next != null) "ДО ПЕРЕМЕНЫ" else "ДО КОНЦА УРОКОВ",
                    targetAtMillis = targetMillis(today, lesson.endMin, zone),
                    nextLabel = nextLabel,
                    nextText = nextText,
                )
            }
        }

        val phase = if (todays.isEmpty()) WidgetPhase.DAY_OFF else WidgetPhase.AFTER_SCHOOL
        val upcoming = nextSchoolDay(schedule, today, 1) ?: return noSchedule()
        return firstLessonState(
            phase = phase,
            date = upcoming.first,
            today = today,
            lessons = upcoming.second,
            zone = zone,
            timeFormat = timeFormat,
        )
    }

    fun nextTransitionMillis(
        schedule: Schedule,
        now: ZonedDateTime,
        vacations: List<VacationPeriod> = emptyList(),
        dayOffs: DayOffSettings = DayOffSettings(),
    ): Long? = stateAt(schedule, now, vacations = vacations, dayOffs = dayOffs).targetAtMillis

    private fun dayOffState(
        schedule: Schedule,
        now: ZonedDateTime,
        dayOffs: DayOffSettings,
    ): WidgetState {
        val today = now.toLocalDate()
        val nextSchool = nextSchoolDay(schedule, today, 1)
        val message = dayOffs.message.trim().ifBlank { DayOffSettings.DEFAULT_MESSAGE }
        return WidgetState(
            phase = WidgetPhase.DAY_OFF,
            dayLabel = "ВЫХОДНОЙ · ${Weekday.fromDayOfWeek(today.dayOfWeek).title.uppercase(Locale.ROOT)}",
            hero = message,
            details = if (nextSchool != null) {
                "Следующий учебный день — ${relativeDay(nextSchool.first, today).lowercase(Locale.ROOT)}"
            } else {
                "Расписание пока не добавлено"
            },
            countdownLabel = if (nextSchool != null) "ДО УЧЁБЫ" else "ВЫХОДНОЙ",
            targetAtMillis = nextSchool?.let {
                targetMillis(it.first, it.second.first().startMin, now.zone)
            },
            nextLabel = if (nextSchool != null) "В ШКОЛУ" else "РАСПИСАНИЕ",
            nextText = if (nextSchool != null) {
                "${relativeDay(nextSchool.first, today)} · ${nextSchool.second.first().subject}"
            } else {
                "Добавьте уроки в приложении"
            },
        )
    }

    private fun vacationState(
        schedule: Schedule,
        now: ZonedDateTime,
        vacation: VacationStatus,
    ): WidgetState {
        val today = now.toLocalDate()
        val period = vacation.period
        val daysText = pluralDays(vacation.days)
        val nextSchool = nextSchoolDay(schedule, period.end, 1)
        return WidgetState(
            phase = WidgetPhase.VACATION,
            dayLabel = "КАНИКУЛЫ · ОСТАЛОСЬ ${daysText.uppercase(Locale.ROOT)}",
            hero = period.normalizedTitle,
            details = "осталось $daysText · до ${formatVacationDayMonth(period.end)}",
            countdownLabel = if (nextSchool != null) "ДО НАЧАЛА УЧЁБЫ" else "ОСТАЛОСЬ",
            targetAtMillis = nextSchool?.let {
                targetMillis(it.first, it.second.first().startMin, now.zone)
            },
            nextLabel = if (nextSchool != null) "В ШКОЛУ" else "РАСПИСАНИЕ",
            nextText = if (nextSchool != null) {
                "${relativeDay(nextSchool.first, today)} · ${nextSchool.second.first().subject}"
            } else {
                "Уроки не добавлены"
            },
            vacationBigText = if (nextSchool == null) daysText else "",
        )
    }

    private fun firstLessonState(
        phase: WidgetPhase,
        date: LocalDate,
        today: LocalDate,
        lessons: List<Lesson>,
        zone: ZoneId,
        timeFormat: TimeFormat,
    ): WidgetState {
        val first = lessons.first()
        val second = lessons.getOrNull(1)
        val (nextLabel, nextText) = if (second != null) {
            "ДАЛЕЕ" to lessonLine(second, timeFormat)
        } else {
            "ВСЕГО" to pluralLessons(lessons.size)
        }
        return WidgetState(
            phase = phase,
            dayLabel = labelFor(date, today),
            hero = first.subject,
            details = formatDetails(
                "1-й урок",
                first.startText(timeFormat),
                formatRoom(first.room),
                first.teacher,
            ),
            countdownLabel = "ДО НАЧАЛА УРОКОВ",
            targetAtMillis = targetMillis(date, first.startMin, zone),
            nextLabel = nextLabel,
            nextText = nextText,
        )
    }

    private fun breakState(
        today: LocalDate,
        previous: Lesson,
        next: Lesson,
        targetAt: Long,
        timeFormat: TimeFormat,
    ): WidgetState {
        val breakMinutes = (next.startMin - previous.endMin).coerceAtLeast(0)
        return WidgetState(
            phase = WidgetPhase.IN_BREAK,
            dayLabel = labelFor(today, today),
            hero = "Перемена",
            details = formatDetails(
                "После: ${previous.subject}",
                "перемена $breakMinutes мин",
            ),
            countdownLabel = "ДО ЗВОНКА",
            targetAtMillis = targetAt,
            nextLabel = "СЛЕДУЮЩИЙ УРОК",
            nextText = lessonLine(next, timeFormat),
        )
    }

    private fun noSchedule(): WidgetState = WidgetState(
        phase = WidgetPhase.NO_SCHEDULE,
        dayLabel = "GLASSSCHOOL",
        hero = "Добавьте расписание",
        details = "Импорт фото в приложении",
        countdownLabel = "НЕТ РАСПИСАНИЯ",
        targetAtMillis = null,
        nextLabel = "AI-ИМПОРТ",
        nextText = "Фото → уроки",
    )

    private fun lessonLine(lesson: Lesson, timeFormat: TimeFormat): String =
        formatDetails(
            lesson.startText(timeFormat),
            lesson.subject,
            formatRoom(lesson.room),
        )

    private fun labelFor(date: LocalDate, today: LocalDate): String {
        val diff = ChronoUnit.DAYS.between(today, date)
        val prefix = when (diff) {
            0L -> "СЕГОДНЯ"
            1L -> "ЗАВТРА"
            else -> "СЛЕДУЮЩИЙ ДЕНЬ"
        }
        val weekday = Weekday.fromDayOfWeek(date.dayOfWeek).title.uppercase(Locale.ROOT)
        return "$prefix · $weekday"
    }

    private fun relativeDay(date: LocalDate, today: LocalDate): String {
        val diff = ChronoUnit.DAYS.between(today, date)
        val weekday = Weekday.fromDayOfWeek(date.dayOfWeek)
        return when {
            diff == 0L -> "Сегодня"
            diff == 1L -> "Завтра"
            else -> weekday.inPhrase.replaceFirstChar { it.uppercase(Locale.ROOT) }
        }
    }

    private fun nextSchoolDay(
        schedule: Schedule,
        from: LocalDate,
        startOffset: Int,
    ): Pair<LocalDate, List<Lesson>>? {
        for (offset in startOffset..(startOffset + 6)) {
            val date = from.plusDays(offset.toLong())
            val lessons = schedule.lessonsFor(Weekday.fromDayOfWeek(date.dayOfWeek))
            if (lessons.isNotEmpty()) return date to lessons
        }
        return null
    }

    private fun targetMillis(date: LocalDate, minuteOfDay: Int, zone: ZoneId): Long =
        LocalDateTime.of(
            date,
            LocalTime.of(minuteOfDay / 60, minuteOfDay % 60),
        ).atZone(zone).toInstant().toEpochMilli()
}
