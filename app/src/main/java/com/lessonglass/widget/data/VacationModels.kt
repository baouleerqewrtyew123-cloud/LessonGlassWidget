package com.lessonglass.widget.data

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.time.temporal.ChronoUnit
import java.util.Locale

/**
 * Vacation dates are entered by the user because every school has its own schedule.
 * Both [start] and [end] are inclusive.
 */
data class VacationPeriod(
    val start: LocalDate,
    val end: LocalDate,
    val title: String = "",
) {
    val normalizedTitle: String get() = title.trim().ifEmpty { DEFAULT_TITLE }
    val isValid: Boolean get() = !end.isBefore(start)

    fun contains(date: LocalDate): Boolean = !date.isBefore(start) && !date.isAfter(end)

    companion object {
        const val DEFAULT_TITLE = "Каникулы"
    }
}

enum class VacationPhase { UPCOMING, ACTIVE }

data class VacationStatus(
    val period: VacationPeriod,
    val phase: VacationPhase,
    /** Days until the start for [VacationPhase.UPCOMING], inclusive days left for [VacationPhase.ACTIVE]. */
    val days: Int,
) {
    /** Compact text for the home-screen widget chip. */
    fun chipText(): String = when (phase) {
        VacationPhase.UPCOMING -> "ДО КАНИКУЛ · $days ДН."
        VacationPhase.ACTIVE -> "КАНИКУЛЫ · $days ДН."
    }
}

object VacationCalendar {
    fun sanitize(periods: List<VacationPeriod>): List<VacationPeriod> =
        periods.asSequence()
            .filter { it.isValid }
            .map { it.copy(title = it.title.trim()) }
            .sortedWith(compareBy<VacationPeriod> { it.start }.thenBy { it.end })
            .toList()

    fun statusAt(periods: List<VacationPeriod>, today: LocalDate): VacationStatus? {
        val sorted = sanitize(periods)
        sorted.firstOrNull { it.contains(today) }?.let { period ->
            return VacationStatus(
                period = period,
                phase = VacationPhase.ACTIVE,
                days = (ChronoUnit.DAYS.between(today, period.end) + 1L).toInt(),
            )
        }
        sorted.firstOrNull { it.start.isAfter(today) }?.let { period ->
            return VacationStatus(
                period = period,
                phase = VacationPhase.UPCOMING,
                days = ChronoUnit.DAYS.between(today, period.start).toInt(),
            )
        }
        return null
    }
}

fun pluralDays(count: Int): String {
    val mod100 = count % 100
    val mod10 = count % 10
    val word = when {
        mod100 in 11..14 -> "дней"
        mod10 == 1 -> "день"
        mod10 in 2..4 -> "дня"
        else -> "дней"
    }
    return "$count $word"
}

private val vacationDayMonthFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMMM", Locale.forLanguageTag("ru"))

private val vacationShortDateFormatter: DateTimeFormatter =
    DateTimeFormatter.ofPattern("d MMM yyyy", Locale.forLanguageTag("ru"))

fun formatVacationDayMonth(date: LocalDate): String = date.format(vacationDayMonthFormatter)

fun formatVacationShortDate(date: LocalDate): String = date.format(vacationShortDateFormatter)

fun formatVacationRange(period: VacationPeriod): String =
    "${formatVacationShortDate(period.start)} — ${formatVacationShortDate(period.end)}"
