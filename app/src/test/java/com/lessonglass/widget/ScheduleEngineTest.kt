package com.lessonglass.widget

import com.lessonglass.widget.core.ScheduleEngine
import com.lessonglass.widget.core.WidgetPhase
import com.lessonglass.widget.data.Lesson
import com.lessonglass.widget.data.Schedule
import com.lessonglass.widget.data.TimeFormat
import com.lessonglass.widget.data.Weekday
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class ScheduleEngineTest {
    private val zone = ZoneId.of("Europe/Moscow")
    private val schedule = Schedule(
        mapOf(
            Weekday.MONDAY to listOf(
                Lesson(8 * 60 + 30, 9 * 60 + 15, "Математика", "204", "Иванова"),
                Lesson(9 * 60 + 25, 10 * 60 + 10, "Физика", "305", "Петров"),
            ),
            Weekday.TUESDAY to listOf(
                Lesson(8 * 60, 8 * 60 + 45, "История", "101"),
            ),
        ),
    )

    private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int, second: Int = 0): ZonedDateTime =
        ZonedDateTime.of(year, month, day, hour, minute, second, 0, zone)

    private fun epoch(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        at(year, month, day, hour, minute).toInstant().toEpochMilli()

    @Test
    fun beforeSchool_showsFirstSubjectAndCountdownToStart() {
        val state = ScheduleEngine.stateAt(schedule, at(2026, 11, 30, 8, 0))
        assertEquals(WidgetPhase.BEFORE_SCHOOL, state.phase)
        assertEquals("СЕГОДНЯ · ПОНЕДЕЛЬНИК", state.dayLabel)
        assertEquals("Математика", state.hero)
        assertEquals("ДО НАЧАЛА УРОКОВ", state.countdownLabel)
        assertEquals("09:25 · Физика · каб. 305", state.nextText)
        assertEquals(epoch(2026, 11, 30, 8, 30), state.targetAtMillis)
        assertTrue(state.details.contains("каб. 204"))
        assertTrue(state.details.contains("Иванова"))
    }

    @Test
    fun inLesson_showsCurrentAndCountdownToBreak() {
        val state = ScheduleEngine.stateAt(schedule, at(2026, 11, 30, 8, 40))
        assertEquals(WidgetPhase.IN_LESSON, state.phase)
        assertEquals("Математика", state.hero)
        assertEquals("ДО ПЕРЕМЕНЫ", state.countdownLabel)
        assertEquals("ДАЛЕЕ", state.nextLabel)
        assertTrue(state.nextText.contains("09:25"))
        assertTrue(state.nextText.contains("Физика"))
        assertEquals(epoch(2026, 11, 30, 9, 15), state.targetAtMillis)
        assertTrue(state.details.contains("08:30–09:15"))
        assertTrue(state.details.contains("каб. 204"))
    }

    @Test
    fun break_showsNextLessonAndCountdownToBell() {
        val state = ScheduleEngine.stateAt(schedule, at(2026, 11, 30, 9, 20))
        assertEquals(WidgetPhase.IN_BREAK, state.phase)
        assertEquals("Перемена", state.hero)
        assertEquals("ДО ЗВОНКА", state.countdownLabel)
        assertEquals("СЛЕДУЮЩИЙ УРОК", state.nextLabel)
        assertTrue(state.nextText.startsWith("09:25 · Физика"))
        assertEquals(epoch(2026, 11, 30, 9, 25), state.targetAtMillis)
        assertTrue(state.details.contains("перемена 10 мин"))
    }

    @Test
    fun lastLesson_countsDownToEndOfSchoolAndNamesTomorrowSubject() {
        val state = ScheduleEngine.stateAt(schedule, at(2026, 11, 30, 9, 30))
        assertEquals(WidgetPhase.IN_LESSON, state.phase)
        assertEquals("Физика", state.hero)
        assertEquals("ДО КОНЦА УРОКОВ", state.countdownLabel)
        assertEquals("ДАЛЕЕ", state.nextLabel)
        assertEquals("Завтра · История", state.nextText)
        assertEquals(epoch(2026, 11, 30, 10, 10), state.targetAtMillis)
    }

    @Test
    fun afterSchool_showsTomorrowAndCountdownToFirstLesson() {
        val state = ScheduleEngine.stateAt(schedule, at(2026, 11, 30, 11, 0))
        assertEquals(WidgetPhase.AFTER_SCHOOL, state.phase)
        assertEquals("ЗАВТРА · ВТОРНИК", state.dayLabel)
        assertEquals("История", state.hero)
        assertEquals("ДО НАЧАЛА УРОКОВ", state.countdownLabel)
        assertEquals("ВСЕГО", state.nextLabel)
        assertEquals("1 урок", state.nextText)
        assertEquals(epoch(2026, 12, 1, 8, 0), state.targetAtMillis)
    }

    @Test
    fun weekend_showsNextSchoolDay() {
        val state = ScheduleEngine.stateAt(schedule, at(2026, 12, 5, 12, 0))
        assertEquals(WidgetPhase.DAY_OFF, state.phase)
        assertEquals("СЛЕДУЮЩИЙ ДЕНЬ · ПОНЕДЕЛЬНИК", state.dayLabel)
        assertEquals("Математика", state.hero)
        assertEquals(epoch(2026, 12, 7, 8, 30), state.targetAtMillis)
    }

    @Test
    fun exactBoundaries_switchPhasesImmediately() {
        assertEquals(
            WidgetPhase.IN_BREAK,
            ScheduleEngine.stateAt(schedule, at(2026, 11, 30, 9, 15, 0)).phase,
        )
        assertEquals(
            "Физика",
            ScheduleEngine.stateAt(schedule, at(2026, 11, 30, 9, 25, 0)).hero,
        )
        assertEquals(
            WidgetPhase.AFTER_SCHOOL,
            ScheduleEngine.stateAt(schedule, at(2026, 11, 30, 10, 10, 0)).phase,
        )
    }

    @Test
    fun emptySchedule_returnsNoScheduleState() {
        val state = ScheduleEngine.stateAt(Schedule(), at(2026, 11, 30, 9, 0))
        assertEquals(WidgetPhase.NO_SCHEDULE, state.phase)
        assertNull(state.targetAtMillis)
        assertEquals("Добавьте расписание", state.hero)
    }

    @Test
    fun twelveHourFormat_isUsedForWidgetText() {
        val state = ScheduleEngine.stateAt(
            schedule,
            at(2026, 11, 30, 8, 0),
            TimeFormat.H12,
        )
        assertTrue(state.details.contains("8:30 AM"))
        assertEquals("9:25 AM · Физика · каб. 305", state.nextText)

        val inLesson = ScheduleEngine.stateAt(
            schedule,
            at(2026, 11, 30, 8, 40),
            TimeFormat.H12,
        )
        assertTrue(inLesson.details.contains("8:30–9:15 AM"))
    }

    @Test
    fun nextTransitionMillis_matchesStateTarget() {
        val now = at(2026, 11, 30, 9, 20)
        assertEquals(
            ScheduleEngine.stateAt(schedule, now).targetAtMillis,
            ScheduleEngine.nextTransitionMillis(schedule, now),
        )
    }
}
