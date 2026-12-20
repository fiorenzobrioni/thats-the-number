package com.callbackdev.thatsthenumber.core.domain.daily

import com.callbackdev.thatsthenumber.core.model.GameSetup
import java.time.Clock
import java.time.Duration
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId

/**
 * Which day it is (PLANNING.md §3, §4.5): the one place that reads the time, from an injected
 * [clock] and its zone, so that a test sets the hour, the zone, the change of the clocks.
 *
 * The daily changes at local midnight. The phone's clock is taken at its word and checked against
 * nothing: nobody is competing. A clock set back gives an earlier day's puzzles again, a clock set
 * before the first daily gives none, and a game already begun keeps the date it was begun for.
 */
class DailyCalendar(private val clock: Clock) {
    /** The instant it is now: when a game is begun, when it ends. */
    fun now(): Instant = Instant.now(clock)

    /** The local date now. */
    fun today(): LocalDate = LocalDate.now(clock)

    /** The zone the phone is in now: a backup file says where its dates were read (PLANNING.md §4.15). */
    fun zone(): ZoneId = clock.zone

    /** The local date of an [instant], in the clock's zone. */
    fun dateOf(instant: Instant): LocalDate = instant.atZone(clock.zone).toLocalDate()

    /**
     * Today's six games, Target's three levels then the Riddle's; none while the clock says a day
     * before the first daily.
     */
    fun dailies(): List<GameSetup> = Dailies.on(today())

    /**
     * How long until the next local date begins: what a page on screen waits for to show the new
     * day's puzzles. A day of a change of the clocks is 23 or 25 hours long, and a zone whose
     * clocks change at midnight starts its day at 01:00: the zone's own start of the next day,
     * never now and 24 hours.
     */
    fun untilNextDay(): Duration {
        val now = Instant.now(clock)
        val next = today().plusDays(1).atStartOfDay(clock.zone).toInstant()
        return Duration.between(now, next)
    }
}
