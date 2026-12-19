package com.callbackdev.thatsthenumber.core.domain.scripts.daily

import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumberScript
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.GameSetup
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.ChronoUnit

/**
 * Today's number (VISION §8, PLANNING.md §4.6): one hidden number a day for each script, the same
 * for everyone, from the date alone. No server, no file: a date's place in each pool's order.
 *
 * Everything here is a pure function of a local date. Which date is today is the calendar's to say
 * ([DailyCalendar]); a game keeps the date it was begun for.
 */
object Dailies {
    /** The first daily: the day the game was decided. It is #1, and no date before it can be played. */
    val FIRST: LocalDate = LocalDate.of(2026, 12, 18)

    /** Six attempts in Factors and in Digits, four in Numerals, whose grammar says a great deal. */
    const val ATTEMPTS: Int = 6
    const val NUMERALS_ATTEMPTS: Int = 4

    /** Whether [date] has a daily: the first daily's date and every one after it. */
    fun has(date: LocalDate): Boolean = !date.isBefore(FIRST)

    /** How many days [date] is after the first daily: 0 on its date, negative before it. */
    fun day(date: LocalDate): Long = ChronoUnit.DAYS.between(FIRST, date)

    /**
     * The number the daily of [date] is shown with, #n: 1 on the first daily's date.
     *
     * @throws IllegalArgumentException for a date before the first daily, which has none.
     */
    fun number(date: LocalDate): Int {
        require(has(date)) { "$date is before the first daily" }
        return Math.toIntExact(day(date) + 1)
    }

    /**
     * The family of Digits on a day of the week (PLANNING.md §6.2), the easy ones first and the
     * hard at the weekend: Monday the multiples of 9, then of 11, of 7, the triangular numbers, the
     * squares, the multiples of 13, and on Sunday the primes.
     */
    fun family(day: DayOfWeek): Family = when (day) {
        DayOfWeek.MONDAY -> Family.MULTIPLES_OF_9
        DayOfWeek.TUESDAY -> Family.MULTIPLES_OF_11
        DayOfWeek.WEDNESDAY -> Family.MULTIPLES_OF_7
        DayOfWeek.THURSDAY -> Family.TRIANGULAR
        DayOfWeek.FRIDAY -> Family.SQUARES
        DayOfWeek.SATURDAY -> Family.MULTIPLES_OF_13
        DayOfWeek.SUNDAY -> Family.PRIMES
    }

    /**
     * The game a [script] hides on [date], or null before the first daily.
     *
     * Factors and Numerals take their order's next number every day, and begin the order again when
     * it ends. Digits takes its family from the day of the week and that family's next number every
     * week, so each family moves on once in seven days.
     */
    fun of(script: Script, date: LocalDate): GameSetup? {
        if (!has(date)) return null
        val day = day(date)
        val family = if (script == Script.DIGITS) family(date.dayOfWeek) else null
        val hidden = when (script) {
            Script.FACTORS -> Pools.factors.at(day)
            Script.DIGITS -> Pools.digits(checkNotNull(family)).at(day / DAYS_IN_A_WEEK)
            Script.NUMERALS -> Pools.numerals.at(day)
        }
        return GameSetup(
            script = script,
            mode = GameMode.DAILY,
            date = date,
            dailyNumber = number(date),
            hidden = hidden,
            // A numeral has its own length; the other two always have their pool's.
            tiles = NumberScript.daily(script).spell(hidden).size,
            attempts = if (script == Script.NUMERALS) NUMERALS_ATTEMPTS else ATTEMPTS,
            family = family,
        )
    }

    /** The three games of [date], Factors, Digits and Numerals in this order; none before the first daily. */
    fun on(date: LocalDate): List<GameSetup> = Script.entries.mapNotNull { of(it, date) }

    private const val DAYS_IN_A_WEEK = 7
}
