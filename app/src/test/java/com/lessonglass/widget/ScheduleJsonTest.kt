package com.lessonglass.widget

import com.lessonglass.widget.data.Lesson
import com.lessonglass.widget.data.Schedule
import com.lessonglass.widget.data.ScheduleJson
import com.lessonglass.widget.data.TimeFormat
import com.lessonglass.widget.data.Weekday
import com.lessonglass.widget.data.formatMinutes
import com.lessonglass.widget.data.formatRoom
import com.lessonglass.widget.data.formatTimeRange
import com.lessonglass.widget.data.parseTimeRange
import com.lessonglass.widget.data.parseTimeToMinutes
import com.lessonglass.widget.data.pluralLessons
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScheduleJsonTest {
    @Test
    fun encodeDecode_roundTrip() {
        val original = Schedule(
            mapOf(
                Weekday.MONDAY to listOf(
                    Lesson(9 * 60 + 25, 10 * 60 + 10, "Физика", "305", "Петров"),
                    Lesson(8 * 60 + 30, 9 * 60 + 15, "Математика", "204", "Иванова"),
                ),
                Weekday.FRIDAY to listOf(
                    Lesson(8 * 60, 8 * 60 + 45, "История", "101", ""),
                ),
            ),
        )
        val encoded = ScheduleJson.encode(original)
        val decoded = ScheduleJson.decode(encoded)
        assertEquals(original.sanitized(), decoded)
        assertEquals("Математика", decoded.lessonsFor(Weekday.MONDAY).first().subject)
    }

    @Test
    fun decodeInvalidOrEmpty_returnsEmptySchedule() {
        assertTrue(ScheduleJson.decode(null).days.isEmpty())
        assertTrue(ScheduleJson.decode("not json").days.isEmpty())
        assertTrue(ScheduleJson.decode("""{"days":[{"day":"monday","lessons":[{"start":"10:00","end":"09:00","subject":"X"}]}]}""").days.isEmpty())
    }

    @Test
    fun weekdayParsing_handlesRussianEnglishAndNumbers() {
        assertEquals(Weekday.MONDAY, Weekday.parse("понедельник"))
        assertEquals(Weekday.MONDAY, Weekday.parse("Пн"))
        assertEquals(Weekday.WEDNESDAY, Weekday.parse("ср"))
        assertEquals(Weekday.THURSDAY, Weekday.parse("thursday"))
        assertEquals(Weekday.FRIDAY, Weekday.parse("5"))
        assertEquals(Weekday.SUNDAY, Weekday.parse("воскресенье"))
        assertNull(Weekday.parse("иногда"))
    }

    @Test
    fun timeAndRoomHelpers() {
        assertEquals(510, parseTimeToMinutes("8.30"))
        assertEquals(555, parseTimeToMinutes("09:15:00"))
        assertNull(parseTimeToMinutes("25:00"))
        assertEquals(510 to 555, parseTimeRange("08:30–09:15"))
        assertEquals(510 to 555, parseTimeRange("8.30 - 9.15"))
        assertEquals("каб. 204", formatRoom("204"))
        assertEquals("каб. 12А", formatRoom("12А"))
        assertEquals("Спортзал", formatRoom("Спортзал"))
        assertEquals("1 урок", pluralLessons(1))
        assertEquals("2 урока", pluralLessons(2))
        assertEquals("5 уроков", pluralLessons(5))
        assertEquals("11 уроков", pluralLessons(11))
    }

    @Test
    fun twelveHourFormattingAndParsing() {
        assertEquals("8:30 AM", formatMinutes(8 * 60 + 30, TimeFormat.H12))
        assertEquals("12:00 AM", formatMinutes(0, TimeFormat.H12))
        assertEquals("12:30 PM", formatMinutes(12 * 60 + 30, TimeFormat.H12))
        assertEquals("1:45 PM", formatMinutes(13 * 60 + 45, TimeFormat.H12))
        assertEquals("8:30–9:15 AM", formatTimeRange(510, 555, TimeFormat.H12))
        assertEquals("11:30 AM – 12:15 PM", formatTimeRange(690, 735, TimeFormat.H12))

        assertEquals(510, parseTimeToMinutes("8:30 AM"))
        assertEquals(510, parseTimeToMinutes("8:30 a.m."))
        assertEquals(12 * 60 + 30, parseTimeToMinutes("12:30 PM"))
        assertEquals(15, parseTimeToMinutes("12:15 AM"))
        assertEquals(13 * 60 + 45, parseTimeToMinutes("1:45 p.m."))
        assertEquals("13:45", formatMinutes(13 * 60 + 45, TimeFormat.H24))
    }
}
