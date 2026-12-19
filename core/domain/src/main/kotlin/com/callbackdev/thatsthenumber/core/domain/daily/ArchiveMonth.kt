package com.callbackdev.thatsthenumber.core.domain.daily

import com.callbackdev.thatsthenumber.core.model.GameKind
import java.time.LocalDate
import java.time.YearMonth

/** Where a day stands in the archive (PLANNING.md §4.13, §7.12). */
enum class DayPlace {
    /** Before the first daily: it has no puzzles. */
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

/**
 * A day of the calendar.
 *
 * @property number the daily's number (#n) on a day that has one; null before the first daily.
 * @property games the two games' results, Target then the Riddle, on a playable day; empty on any other.
 */
data class ArchiveDay(val date: LocalDate, val place: DayPlace, val number: Int?, val games: List<GameDay>) {
    val playable: Boolean get() = place.playable

    /** Whether a game of the day was caught up later: the small dot beside its mark. */
    val caughtUp: Boolean get() = games.any { it.caughtUp }
}

/**
 * A month of the dailies (PLANNING.md §4.13): every day with its two games' results, and the counts
 * its sentence says, the two games together. The months run from the first daily's to today's;
 * which day a week starts on is the page's, from the locale.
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
    private val results: List<GameDay> get() = days.flatMap { it.games }

    /** The games won this month, on their day or later. */
    val won: Int get() = results.count { it.result == DayResult.WON }

    /** The games lost this month, on their day or later. */
    val lost: Int get() = results.count { it.result == DayResult.LOST }

    /** The games under way. */
    val underWay: Int get() = results.count { it.result == DayResult.UNDER_WAY }

    /** Of the games won or lost, those caught up later, from the archive. */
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
         * outside them, with the counted [games] of both kinds and every level (those of other months
         * are passed over) as they stand [today].
         *
         * @throws IllegalArgumentException when a level of a date has two counted games.
         */
        fun of(month: YearMonth, games: Collection<CountedGame>, today: LocalDate): ArchiveMonth {
            val last = last(today)
            val shown = month.coerceIn(FIRST, last)
            val byDate = games.filter { YearMonth.from(it.date) == shown }.groupBy { it.date }
            val days = (1..shown.lengthOfMonth()).map { dayOfMonth ->
                val date = shown.atDay(dayOfMonth)
                val place = when {
                    !Dailies.has(date) -> DayPlace.BEFORE_FIRST
                    date.isAfter(today) -> DayPlace.AHEAD
                    date == today -> DayPlace.TODAY
                    else -> DayPlace.PAST
                }
                val results = if (place.playable) {
                    GameKind.entries.map { GameDay.of(it, byDate[date].orEmpty()) }
                } else {
                    emptyList()
                }
                ArchiveDay(date, place, if (Dailies.has(date)) Dailies.number(date) else null, results)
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
