package com.callbackdev.thatsthenumber.core.domain.scripts.daily

import com.callbackdev.thatsthenumber.core.model.scripts.Script
import java.time.LocalDate
import java.time.YearMonth

/** Where a day stands in the archive (PLANNING.md §4.15, §7.13). */
enum class DayPlace {
    /** Before the first daily: it has no number. */
    BEFORE_FIRST,

    /** A day gone by since the first daily: playable from the archive. */
    PAST,

    /** Today: playable, and ringed. */
    TODAY,

    /** A day to come: never played, the phone's clock taken at its word. */
    AHEAD,
    ;

    val playable: Boolean get() = this == PAST || this == TODAY
}

/** One script's result on a day, and whether its game was caught up later, from the archive. */
data class ScriptDay(val script: Script, val result: DayResult, val caughtUp: Boolean)

/**
 * A day of the calendar.
 *
 * @property number the daily's number (#n) on a day that has one; null before the first daily.
 * @property scripts the three scripts' results, Factors, Digits and Numerals in this order, on a
 *   playable day; empty on any other.
 */
data class ArchiveDay(val date: LocalDate, val place: DayPlace, val number: Int?, val scripts: List<ScriptDay>) {
    val playable: Boolean get() = place.playable

    /** Whether a game of the day was caught up later: the small dot beside its date. */
    val caughtUp: Boolean get() = scripts.any { it.caughtUp }
}

/**
 * A month of the dailies (PLANNING.md §4.15): every day with its three results, and the counts its
 * sentence says. The months run from the first daily's to today's; which day a week starts on is
 * the page's, from the locale.
 *
 * @property previous the month before, or null at the first daily's month.
 * @property next the month after, or null at today's.
 */
data class ArchiveMonth(
    val month: YearMonth,
    val days: List<ArchiveDay>,
    val previous: YearMonth?,
    val next: YearMonth?,
) {
    private val results: List<ScriptDay> get() = days.flatMap { it.scripts }

    /** The numbers found this month, on their day or later. */
    val found: Int get() = results.count { it.result == DayResult.FOUND }

    /** The numbers missed this month, on their day or later. */
    val missed: Int get() = results.count { it.result == DayResult.MISSED }

    /** The numbers under way. */
    val underWay: Int get() = results.count { it.result == DayResult.UNDER_WAY }

    /** Of the numbers found or missed, those caught up later, from the archive. */
    val caughtUp: Int get() = results.count { it.caughtUp && it.result != DayResult.UNDER_WAY }

    companion object {
        /** The first daily's month: the archive's first page. */
        val FIRST: YearMonth = YearMonth.from(Dailies.FIRST)

        /** Today's month, the archive's last page; the first daily's while the clock says a day before it. */
        fun last(today: LocalDate): YearMonth = maxOf(FIRST, YearMonth.from(today))

        /** Every month of the archive, the first daily's to today's. */
        fun months(today: LocalDate): List<YearMonth> =
            generateSequence(FIRST) { it.plusMonths(1) }.takeWhile { it <= last(today) }.toList()

        /**
         * The archive's page of [month], brought back to the nearest month of the archive when it is
         * outside them, with the counted [results] of every script (those of other months are
         * passed over) as they stand [today].
         *
         * @throws IllegalArgumentException when a script has two counted games of one date.
         */
        fun of(month: YearMonth, results: Collection<CountedGame>, today: LocalDate): ArchiveMonth {
            val last = last(today)
            val shown = month.coerceIn(FIRST, last)
            val inMonth = results.filter { YearMonth.from(it.date) == shown }
            val byDay = inMonth.associateBy { it.script to it.date }
            require(byDay.size == inMonth.size) { "a date has one counted game a script" }
            val days = (1..shown.lengthOfMonth()).map { dayOfMonth ->
                val date = shown.atDay(dayOfMonth)
                val place = when {
                    !Dailies.has(date) -> DayPlace.BEFORE_FIRST
                    date.isAfter(today) -> DayPlace.AHEAD
                    date == today -> DayPlace.TODAY
                    else -> DayPlace.PAST
                }
                val scripts = if (!place.playable) {
                    emptyList()
                } else {
                    Script.entries.map { script ->
                        val game = byDay[script to date]
                        ScriptDay(script, game?.result ?: DayResult.NOT_PLAYED, game?.caughtUp ?: false)
                    }
                }
                ArchiveDay(date, place, if (Dailies.has(date)) Dailies.number(date) else null, scripts)
            }
            return ArchiveMonth(
                month = shown,
                days = days,
                previous = shown.minusMonths(1).takeIf { it >= FIRST },
                next = shown.plusMonths(1).takeIf { it <= last },
            )
        }
    }
}
