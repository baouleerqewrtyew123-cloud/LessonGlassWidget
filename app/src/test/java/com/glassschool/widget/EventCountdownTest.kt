package com.glassschool.widget

import com.glassschool.widget.data.EventCountdown
import com.glassschool.widget.data.EventCountdownJson
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class EventCountdownTest {
    private val today = LocalDate.of(2026, 12, 31)

    @Test
    fun futureDate_countsDaysLeft() {
        val event = EventCountdown(title = "День рождения", date = LocalDate.of(2027, 1, 12))
        assertEquals("ДЕНЬ РОЖДЕНИЯ · 12 ДН.", event.chipText(today))
        assertTrue(event.isShownOn(today))
    }

    @Test
    fun today_showsTodayInsteadOfZeroDays() {
        val event = EventCountdown(title = "Новый год", date = today)
        assertEquals("НОВЫЙ ГОД · СЕГОДНЯ", event.chipText(today))
    }

    @Test
    fun pastDate_isHidden() {
        val event = EventCountdown(title = "Старый год", date = LocalDate.of(2026, 12, 30))
        assertEquals("", event.chipText(today))
        assertFalse(event.isShownOn(today))
    }

    @Test
    fun blankTitleOrMissingDate_isHidden() {
        assertEquals("", EventCountdown(title = "", date = today.plusDays(3)).chipText(today))
        assertEquals("", EventCountdown(title = "Отпуск", date = null).chipText(today))
        assertFalse(EventCountdown(title = "  ", date = today.plusDays(1)).isSet)
    }

    @Test
    fun sanitize_trimsAndCapsTitle() {
        val long = EventCountdown(title = "  Очень длинное название события  ", date = today)
        val clean = long.sanitize()
        assertEquals(EventCountdown.MAX_TITLE_LENGTH, clean.title.length)
        assertEquals("Очень длинное назв", clean.title)
    }

    @Test
    fun json_roundTrip_keepsTitleAndDate() {
        val event = EventCountdown(title = "Экзамен", date = LocalDate.of(2027, 6, 10))
        assertEquals(event, EventCountdownJson.decode(EventCountdownJson.encode(event)))
    }

    @Test
    fun json_decode_toleratesBrokenPayload() {
        assertEquals(EventCountdown(), EventCountdownJson.decode(null))
        assertEquals(EventCountdown(), EventCountdownJson.decode("not json"))
        assertEquals(EventCountdown(title = "X"), EventCountdownJson.decode("""{"title":"X","date":"2027-99-99"}"""))
    }
}
