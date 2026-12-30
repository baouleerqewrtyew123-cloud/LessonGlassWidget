package com.glassschool.widget

import com.glassschool.widget.core.ScheduleEngine
import com.glassschool.widget.core.WidgetPhase
import com.glassschool.widget.data.Lesson
import com.glassschool.widget.data.Schedule
import com.glassschool.widget.data.VacationCalendar
import com.glassschool.widget.data.VacationJson
import com.glassschool.widget.data.VacationPeriod
import com.glassschool.widget.data.VacationPhase
import com.glassschool.widget.data.Weekday
import com.glassschool.widget.data.pluralDays
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

class VacationTest {
    private val zone = ZoneId.of("Europe/Moscow")
    private val autumn = VacationPeriod(
        start = LocalDate.of(2026, 10, 26),
        end = LocalDate.of(2026, 11, 3),
        title = "Осенние",
    )
    private val schedule = Schedule(
        mapOf(
            Weekday.MONDAY to listOf(
                Lesson(8 * 60 + 30, 9 * 60 + 15, "Математика", "204", "Иванова"),
            ),
        ),
    )

    private fun at(year: Int, month: Int, day: Int, hour: Int, minute: Int): ZonedDateTime =
        ZonedDateTime.of(year, month, day, hour, minute, 0, 0, zone)

    @Test
    fun upcomingVacation_countsDaysBeforeStart() {
        val status = VacationCalendar.statusAt(listOf(autumn), LocalDate.of(2026, 10, 20))
        assertEquals(VacationPhase.UPCOMING, status?.phase)
        assertEquals(6, status?.days)
        assertEquals("ДО КАНИКУЛ · 6 ДН.", status?.chipText())
    }

    @Test
    fun activeVacation_countsInclusiveDaysLeft() {
        val firstDay = VacationCalendar.statusAt(listOf(autumn), LocalDate.of(2026, 10, 26))
        assertEquals(VacationPhase.ACTIVE, firstDay?.phase)
        assertEquals(9, firstDay?.days)

        val lastDay = VacationCalendar.statusAt(listOf(autumn), LocalDate.of(2026, 11, 3))
        assertEquals(VacationPhase.ACTIVE, lastDay?.phase)
        assertEquals(1, lastDay?.days)
    }

    @Test
    fun afterVacation_returnsNullWhenNoMoreDates() {
        assertNull(VacationCalendar.statusAt(listOf(autumn), LocalDate.of(2026, 11, 4)))
        assertNull(VacationCalendar.statusAt(emptyList(), LocalDate.of(2026, 11, 4)))
    }

    @Test
    fun sanitize_sortsAndDropsInvalidPeriods() {
        val result = VacationCalendar.sanitize(
            listOf(
                VacationPeriod(LocalDate.of(2026, 12, 28), LocalDate.of(2027, 1, 10), " Зимние "),
                VacationPeriod(LocalDate.of(2026, 11, 10), LocalDate.of(2026, 11, 1), "Сломанные"),
                autumn,
            ),
        )
        assertEquals(listOf("Осенние", "Зимние"), result.map { it.title })
        assertEquals("Зимние", result.last().title)
    }

    @Test
    fun json_roundTripAndInvalidDecode() {
        val encoded = VacationJson.encode(listOf(autumn))
        val decoded = VacationJson.decode(encoded)
        assertEquals(listOf(autumn), decoded)

        assertTrue(VacationJson.decode(null).isEmpty())
        assertTrue(VacationJson.decode("not json").isEmpty())
        assertTrue(
            VacationJson.decode(
                """{"vacations":[{"start":"2026-11-10","end":"2026-11-01"}]}""",
            ).isEmpty(),
        )
    }

    @Test
    fun engine_upcomingVacationShowsChipAndKeepsLessonPhase() {
        val winter = VacationPeriod(
            start = LocalDate.of(2026, 12, 5),
            end = LocalDate.of(2026, 12, 12),
        )
        val state = ScheduleEngine.stateAt(
            schedule = schedule,
            now = at(2026, 11, 30, 8, 0),
            vacations = listOf(winter),
        )
        assertEquals(WidgetPhase.BEFORE_SCHOOL, state.phase)
        assertEquals("Математика", state.hero)
        assertEquals("ДО КАНИКУЛ · 5 ДН.", state.vacationChip)
    }

    @Test
    fun engine_activeVacation_countsDownToNextSchoolDay() {
        val state = ScheduleEngine.stateAt(
            schedule = schedule,
            now = at(2026, 12, 2, 12, 0),
            vacations = listOf(
                VacationPeriod(
                    start = LocalDate.of(2026, 11, 30),
                    end = LocalDate.of(2026, 12, 6),
                    title = "Зимние",
                ),
            ),
        )
        assertEquals(WidgetPhase.VACATION, state.phase)
        assertEquals("Зимние", state.hero)
        assertEquals("КАНИКУЛЫ · ОСТАЛОСЬ 5 ДНЕЙ", state.dayLabel)
        assertTrue(state.details.contains("осталось 5 дней"))
        assertEquals("В ШКОЛУ", state.nextLabel)
        assertTrue(state.nextText.contains("Понедельник") || state.nextText.contains("понедельник"))
        assertTrue(state.nextText.contains("Математика"))
        assertEquals(
            at(2026, 12, 7, 8, 30).toInstant().toEpochMilli(),
            state.targetAtMillis,
        )
    }

    @Test
    fun engine_activeVacationWithoutScheduleShowsStaticDays() {
        val state = ScheduleEngine.stateAt(
            schedule = Schedule(),
            now = at(2026, 12, 2, 12, 0),
            vacations = listOf(
                VacationPeriod(
                    start = LocalDate.of(2026, 11, 30),
                    end = LocalDate.of(2026, 12, 6),
                ),
            ),
        )
        assertEquals(WidgetPhase.VACATION, state.phase)
        assertEquals("Каникулы", state.hero)
        assertNull(state.targetAtMillis)
        assertEquals("5 дней", state.vacationBigText)
    }

    @Test
    fun pluralDays_handlesRussianCases() {
        assertEquals("1 день", pluralDays(1))
        assertEquals("2 дня", pluralDays(2))
        assertEquals("5 дней", pluralDays(5))
        assertEquals("11 дней", pluralDays(11))
        assertEquals("21 день", pluralDays(21))
    }
}
