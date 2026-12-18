package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.take
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.currentTime
import kotlinx.coroutines.test.runTest
import org.junit.Test
import java.time.Clock
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime

/** The change of day seen live (PLANNING.md §4.6, §9): one wait until midnight, the new date then. */
@OptIn(ExperimentalCoroutinesApi::class)
class DayTickerTest {
    private val rome = ZoneId.of("Europe/Rome")

    /** A clock that runs with the test's virtual time, from [start]. */
    private fun TestScope.clockFrom(start: ZonedDateTime): Clock = object : Clock() {
        override fun getZone(): ZoneId = start.zone

        override fun withZone(zone: ZoneId): Clock = this

        override fun instant(): Instant = start.toInstant().plusMillis(currentTime)
    }

    private fun TestScope.tickerFrom(start: ZonedDateTime): DayTicker {
        val clock = clockFrom(start)
        return DayTicker { DailyCalendar(clock) }
    }

    @Test
    fun `today, then the next day at midnight, and nothing between`() = runTest {
        val dates = tickerFrom(ZonedDateTime.of(2026, 12, 20, 23, 59, 0, 0, rome)).dates.take(3).toList()
        assertThat(dates).containsExactly(
            LocalDate.of(2026, 12, 20),
            LocalDate.of(2026, 12, 21),
            LocalDate.of(2026, 12, 22),
        ).inOrder()
        // Two midnights waited for, a minute and a day: no wake between them.
        assertThat(currentTime).isAtLeast(MINUTE + DAY)
        assertThat(currentTime).isLessThan(MINUTE + DAY + 2_000L)
    }

    @Test
    fun `the night the clocks go forward the day is an hour shorter, and the wait with it`() = runTest {
        // In Rome the clocks go from 02:00 to 03:00 on 28 March 2027: that date lasts 23 hours.
        val dates = tickerFrom(ZonedDateTime.of(2027, 3, 27, 23, 59, 0, 0, rome)).dates.take(3).toList()
        assertThat(dates).containsExactly(
            LocalDate.of(2027, 3, 27),
            LocalDate.of(2027, 3, 28),
            LocalDate.of(2027, 3, 29),
        ).inOrder()
        assertThat(currentTime).isAtLeast(MINUTE + DAY - HOUR)
        assertThat(currentTime).isLessThan(MINUTE + DAY - HOUR + 2_000L)
    }

    @Test
    fun `collected again, it reads the time afresh`() = runTest {
        val ticker = tickerFrom(ZonedDateTime.of(2026, 12, 20, 12, 0, 0, 0, rome))
        assertThat(ticker.dates.take(1).toList()).containsExactly(LocalDate.of(2026, 12, 20))
        // The page left the screen for two days; nothing ran meanwhile.
        testScheduler.advanceTimeBy(2 * DAY)
        assertThat(ticker.dates.take(1).toList()).containsExactly(LocalDate.of(2026, 12, 22))
    }

    private companion object {
        const val MINUTE = 60_000L
        const val HOUR = 3_600_000L
        const val DAY = 86_400_000L
    }
}
