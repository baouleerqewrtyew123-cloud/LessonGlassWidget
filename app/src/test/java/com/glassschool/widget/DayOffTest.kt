package com.glassschool.widget

import com.glassschool.widget.core.ScheduleEngine
import com.glassschool.widget.core.WidgetPhase
import com.glassschool.widget.data.DayOffJson
import com.glassschool.widget.data.DayOffPeriod
import com.glassschool.widget.data.DayOffSettings
import com.glassschool.widget.data.Lesson
import com.glassschool.widget.data.Schedule
import com.glassschool.widget.data.VacationPeriod
import com.glassschool.widget.data.Weekday
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class DayOffTest {
    private val zone = ZoneId.of("Europe/Moscow")
    private val monday = LocalDate.of(2026, 9, 7) // Monday

    private fun schedule() = Schedule(
        mapOf(
            Weekday.MONDAY to listOf(Lesson(8 * 60 + 30, 9 * 60 + 15, "Математика", "204")),
            Weekday.TUESDAY to listOf(Lesson(9 * 60, 9 * 60 + 45, "Физика", "305")),
        ),
    )

    @Test
    fun weeklyDaysAndRangesDetectDaysOff() {
        val settings = DayOffSettings(
            weeklyDays = setOf(Weekday.SATURDAY, Weekday.SUNDAY),
            periods = listOf(DayOffPeriod(LocalDate.of(2026, 9, 10), LocalDate.of(2026, 9, 11))),
        )
        assertTrue(settings.isDayOff(LocalDate.of(2026, 9, 12))) // Saturday
        assertTrue(settings.isDayOff(LocalDate.of(2026, 9, 13))) // Sunday
        assertTrue(settings.isDayOff(LocalDate.of(2026, 9, 10)))
        assertTrue(settings.isDayOff(LocalDate.of(2026, 9, 11)))
        assertFalse(settings.isDayOff(LocalDate.of(2026, 9, 9))) // Wednesday
        assertFalse(settings.isDayOff(LocalDate.of(2026, 9, 14)))
    }

    @Test
    fun jsonRoundTripKeepsWeeklyDaysPeriodsAndMessage() {
        val original = DayOffSettings(
            weeklyDays = setOf(Weekday.SUNDAY),
            periods = listOf(
                DayOffPeriod(LocalDate.of(2026, 10, 5), LocalDate.of(2026, 10, 5)),
                DayOffPeriod(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 2)),
            ),
            message = "Отдыхай, выходной!",
        ).sanitize()
        val decoded = DayOffJson.decode(DayOffJson.encode(original))
        assertEquals(original, decoded)
        assertEquals("Отдыхай, выходной!", decoded.message)
    }

    @Test
    fun widgetShowsCustomMessageOnDayOff() {
        val now = ZonedDateTime.of(2026, 9, 7, 10, 0, 0, 0, zone)
        val settings = DayOffSettings(
            weeklyDays = setOf(Weekday.MONDAY),
            message = "Сегодня выходной — отдыхай",
        )
        val state = ScheduleEngine.stateAt(schedule(), now, dayOffs = settings)
        assertEquals(WidgetPhase.DAY_OFF, state.phase)
        assertEquals("Сегодня выходной — отдыхай", state.hero)
        val nextLesson = ZonedDateTime.of(2026, 9, 8, 9, 0, 0, 0, zone).toInstant().toEpochMilli()
        assertEquals(nextLesson, state.targetAtMillis)
    }

    @Test
    fun blankMessageFallsBackToDefault() {
        val now = ZonedDateTime.of(2026, 9, 7, 10, 0, 0, 0, zone)
        val settings = DayOffSettings(weeklyDays = setOf(Weekday.MONDAY), message = "   ")
        val state = ScheduleEngine.stateAt(schedule(), now, dayOffs = settings)
        assertEquals(DayOffSettings.DEFAULT_MESSAGE, state.hero)
    }

    @Test
    fun vacationHasPriorityOverDayOff() {
        val now = ZonedDateTime.of(2026, 9, 7, 10, 0, 0, 0, zone)
        val vacation = listOf(VacationPeriod(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 10), "Осенние"))
        val dayOffs = DayOffSettings(weeklyDays = setOf(Weekday.MONDAY), message = "Выходной")
        val state = ScheduleEngine.stateAt(schedule(), now, vacations = vacation, dayOffs = dayOffs)
        assertEquals(WidgetPhase.VACATION, state.phase)
        assertEquals("Осенние", state.hero)
    }
}
