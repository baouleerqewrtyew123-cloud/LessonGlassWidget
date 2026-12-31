package com.glassschool.widget

import com.glassschool.widget.core.ScheduleEngine
import com.glassschool.widget.data.DayOffSettings
import com.glassschool.widget.data.Lesson
import com.glassschool.widget.data.Schedule
import com.glassschool.widget.data.VacationPeriod
import com.glassschool.widget.data.Weekday
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class ReminderTest {
    private val zone = ZoneId.of("Europe/Moscow")
    private val monday = LocalDate.of(2026, 9, 7)

    private fun schedule() = Schedule(
        mapOf(
            Weekday.MONDAY to listOf(Lesson(8 * 60 + 30, 9 * 60 + 15, "Математика")),
            Weekday.TUESDAY to listOf(Lesson(9 * 60, 9 * 60 + 45, "Физика")),
            Weekday.WEDNESDAY to listOf(Lesson(10 * 60, 10 * 60 + 45, "Химия")),
        ),
    )

    private fun millis(day: LocalDate, hour: Int, minute: Int): Long =
        ZonedDateTime.of(day, java.time.LocalTime.of(hour, minute), zone).toInstant().toEpochMilli()

    @Test
    fun reminderFiresHourBeforeFirstLesson() {
        val now = ZonedDateTime.of(monday, java.time.LocalTime.of(7, 0), zone)
        val info = ScheduleEngine.nextReminder(schedule(), now, minutesBefore = 60)!!
        assertEquals(millis(monday, 7, 30), info.triggerAtMillis)
        assertEquals(millis(monday, 8, 30), info.lessonStartMillis)
        assertEquals(8 * 60 + 30, info.startMin)
        assertEquals("Математика", info.subject)
        assertEquals(monday, info.date)
    }

    @Test
    fun afterTodaysReminderNextSchoolDayIsUsed() {
        val now = ZonedDateTime.of(monday, java.time.LocalTime.of(7, 45), zone)
        val info = ScheduleEngine.nextReminder(schedule(), now, minutesBefore = 60)!!
        assertEquals(millis(monday.plusDays(1), 8, 0), info.triggerAtMillis)
        assertEquals("Физика", info.subject)
        assertEquals(monday.plusDays(1), info.date)
    }

    @Test
    fun dayOffsAndVacationsAreSkipped() {
        val now = ZonedDateTime.of(monday, java.time.LocalTime.of(7, 0), zone)
        val dayOffs = DayOffSettings(weeklyDays = setOf(Weekday.MONDAY))
        val info = ScheduleEngine.nextReminder(schedule(), now, dayOffs = dayOffs, minutesBefore = 60)!!
        assertEquals(monday.plusDays(1), info.date)

        val vacations = listOf(VacationPeriod(monday, monday.plusDays(1), "Каникулы"))
        val afterVacation = ScheduleEngine.nextReminder(schedule(), now, vacations = vacations, minutesBefore = 60)!!
        assertEquals(monday.plusDays(2), afterVacation.date)
        assertEquals("Химия", afterVacation.subject)
    }

    @Test
    fun emptyScheduleHasNoReminders() {
        val now = ZonedDateTime.of(monday, java.time.LocalTime.of(7, 0), zone)
        assertNull(ScheduleEngine.nextReminder(Schedule(), now, minutesBefore = 60))
    }

    @Test
    fun zeroMinutesBeforeFiresAtLessonStart() {
        val now = ZonedDateTime.of(monday, java.time.LocalTime.of(8, 0), zone)
        val info = ScheduleEngine.nextReminder(schedule(), now, minutesBefore = 0)!!
        assertEquals(millis(monday, 8, 30), info.triggerAtMillis)
    }
}
