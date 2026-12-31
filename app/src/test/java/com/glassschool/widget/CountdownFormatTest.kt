package com.glassschool.widget

import com.glassschool.widget.core.formatDaysHours
import com.glassschool.widget.core.formatReminderOffset
import com.glassschool.widget.core.formatShortClock
import org.junit.Assert.assertEquals
import org.junit.Test

class CountdownFormatTest {
    private fun hours(value: Long): Long = value * 60L * 60L * 1000L

    @Test
    fun longCountdownIsShownInDaysAndHours() {
        assertEquals("15 дней 8 ч", formatDaysHours(hours(368)))
        assertEquals("1 день 1 ч", formatDaysHours(hours(25)))
        assertEquals("2 дня 0 ч", formatDaysHours(hours(48)))
    }

    @Test
    fun shortCountdownUsesHoursOrMinutes() {
        assertEquals("2 ч 5 мин", formatDaysHours(hours(2) + 5 * 60_000L))
        assertEquals("45 мин", formatDaysHours(45 * 60_000L))
    }

    @Test
    fun liveClockFormatKeepsSeconds() {
        assertEquals("1:01:01", formatShortClock(3_661_000L))
        assertEquals("01:05", formatShortClock(65_000L))
    }

    @Test
    fun reminderOffsetIsHumanReadable() {
        assertEquals("в начале урока", formatReminderOffset(0))
        assertEquals("45 мин", formatReminderOffset(45))
        assertEquals("1 ч", formatReminderOffset(60))
        assertEquals("1 ч 30 мин", formatReminderOffset(90))
        assertEquals("2 ч", formatReminderOffset(120))
    }
}
