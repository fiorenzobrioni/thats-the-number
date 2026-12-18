package com.callbackdev.thatsthenumber.core.domain.daily

import com.callbackdev.thatsthenumber.core.domain.game.Game
import com.callbackdev.thatsthenumber.core.domain.game.Play
import com.callbackdev.thatsthenumber.core.domain.numeral
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Script
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.Clock
import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.ZonedDateTime

class DailyCalendarTest {
    private val rome = ZoneId.of("Europe/Rome")
    private val london = ZoneId.of("Europe/London")
    private val tokyo = ZoneId.of("Asia/Tokyo")

    private fun at(text: String, zone: ZoneId = rome): ZonedDateTime = LocalDateTime.parse(text).atZone(zone)

    private fun calendarAt(time: ZonedDateTime) = DailyCalendar(Clock.fixed(time.toInstant(), time.zone))

    private fun numerals(calendar: DailyCalendar) = calendar.dailies().single { it.script == Script.NUMERALS }

    @Test
    fun `now is the clock's instant, the same in every zone`() {
        val time = at("2026-12-18T23:30")
        assertThat(calendarAt(time).now()).isEqualTo(time.toInstant())
        assertThat(calendarAt(time.withZoneSameInstant(tokyo)).now()).isEqualTo(time.toInstant())
    }

    @Test
    fun `today is the clock's local date, and its dailies are that date's`() {
        val calendar = calendarAt(at("2026-12-20T09:30"))
        assertThat(calendar.today()).isEqualTo(LocalDate.of(2026, 12, 20))
        assertThat(calendar.dailies()).isEqualTo(Dailies.on(LocalDate.of(2026, 12, 20)))
        assertThat(calendar.dailies().map { it.dailyNumber }).containsExactly(3, 3, 3)
    }

    @Test
    fun `the day changes at midnight with a game open - the game stays its own day's and can be finished`() {
        // Begun at 23:58 on the 18th: DCCXVII, daily number 1.
        val before = calendarAt(at("2026-12-18T23:58"))
        val setup = numerals(before)
        val begun = (Game.play(Game.start(setup), numeral("DCCCXVI")) as Play.Accepted).state

        // At 00:03 the calendar names the next day and gives its numbers.
        val after = calendarAt(at("2026-12-19T00:03"))
        assertThat(after.today()).isEqualTo(LocalDate.of(2026, 12, 19))
        assertThat(numerals(after).dailyNumber).isEqualTo(2)
        assertThat(numerals(after).hidden).isEqualTo(3519)

        // The game begun reads no clock: it is still the 18th's, and its number is found after midnight.
        assertThat(begun.setup.date).isEqualTo(LocalDate.of(2026, 12, 18))
        assertThat(begun.setup.dailyNumber).isEqualTo(1)
        val finished = (Game.play(begun, numeral("DCCXVII")) as Play.Accepted).state
        assertThat(finished.status).isEqualTo(GameStatus.WON)
        assertThat(finished.setup).isEqualTo(setup)
    }

    @Test
    fun `a time zone crossed - each local date has its own numbers, and the game begun keeps its date`() {
        // 23:59 in Rome on the 20th; a day and a flight later, 00:01 in London on the 22nd.
        val inRome = calendarAt(at("2026-12-20T23:59", rome))
        val inLondon = calendarAt(at("2026-12-22T00:01", london))
        assertThat(inRome.dailies()).isEqualTo(Dailies.on(LocalDate.of(2026, 12, 20)))
        assertThat(inLondon.dailies()).isEqualTo(Dailies.on(LocalDate.of(2026, 12, 22)))

        // One instant is two dates in two zones: 23:30 in London is already the next day in Rome
        // and in Tokyo, and each phone plays its own date's numbers.
        val instant = at("2026-12-20T23:30", london).toInstant()
        assertThat(DailyCalendar(Clock.fixed(instant, london)).today()).isEqualTo(LocalDate.of(2026, 12, 20))
        assertThat(DailyCalendar(Clock.fixed(instant, rome)).today()).isEqualTo(LocalDate.of(2026, 12, 21))
        assertThat(DailyCalendar(Clock.fixed(instant, tokyo)).today()).isEqualTo(LocalDate.of(2026, 12, 21))
        assertThat(inRome.dateOf(instant)).isEqualTo(LocalDate.of(2026, 12, 21))
        assertThat(inLondon.dateOf(instant)).isEqualTo(LocalDate.of(2026, 12, 20))

        // A game begun in Rome is the 20th's wherever it is finished.
        val setup = numerals(inRome)
        assertThat(setup.date).isEqualTo(LocalDate.of(2026, 12, 20))
        assertThat(Game.start(setup).setup.dailyNumber).isEqualTo(3)
    }

    @Test
    fun `flying west over midnight gives the day before again, and the numbers it had`() {
        // 02:30 in Rome on the 21st is 20:30 on the 20th in New York: a phone that lands there is
        // given the 20th's numbers, the same Rome had the day before.
        val instant = at("2026-12-21T02:30", rome).toInstant()
        val inRome = DailyCalendar(Clock.fixed(instant, rome))
        val inNewYork = DailyCalendar(Clock.fixed(instant, ZoneId.of("America/New_York")))
        assertThat(inRome.today()).isEqualTo(LocalDate.of(2026, 12, 21))
        assertThat(inNewYork.today()).isEqualTo(LocalDate.of(2026, 12, 20))
        assertThat(inNewYork.dailies()).isEqualTo(Dailies.on(LocalDate.of(2026, 12, 20)))
    }

    @Test
    fun `the clock set back gives the earlier day's numbers again, the same as they were`() {
        val today = calendarAt(at("2027-02-10T12:00"))
        val setBack = calendarAt(at("2027-02-03T12:00"))
        assertThat(setBack.today()).isEqualTo(LocalDate.of(2027, 2, 3))
        assertThat(setBack.dailies()).isEqualTo(Dailies.on(LocalDate.of(2027, 2, 3)))
        assertThat(setBack.dailies()).isNotEqualTo(today.dailies())
        // A game begun on the 10th is still the 10th's with the clock on the 3rd.
        val begun = Game.start(numerals(today))
        assertThat(begun.setup.date).isEqualTo(LocalDate.of(2027, 2, 10))
        assertThat(begun.setup.dailyNumber).isEqualTo(Dailies.number(LocalDate.of(2027, 2, 10)))
    }

    @Test
    fun `the clock set back before the first daily gives no game, and the first daily's own date gives three`() {
        assertThat(calendarAt(at("2026-12-17T23:59")).dailies()).isEmpty()
        assertThat(calendarAt(at("2020-01-01T12:00")).dailies()).isEmpty()
        assertThat(calendarAt(at("2026-12-18T00:00")).dailies()).hasSize(3)
    }

    @Test
    fun `daylight saving's change at night - one date, one set of numbers`() {
        // Europe/Rome moves from 02:00 to 03:00 on 28 March 2027, and back from 03:00 to 02:00 on
        // 31 October 2027, when 02:30 happens twice.
        val before = calendarAt(at("2027-03-28T01:59"))
        val after = calendarAt(at("2027-03-28T03:01"))
        assertThat(before.dailies()).isEqualTo(after.dailies())

        val first = at("2027-10-31T02:30").withEarlierOffsetAtOverlap()
        val second = at("2027-10-31T02:30").withLaterOffsetAtOverlap()
        assertThat(first.toInstant()).isNotEqualTo(second.toInstant())
        assertThat(calendarAt(first).dailies()).isEqualTo(calendarAt(second).dailies())
        // The day before the change and the day after are two numbers apart, not one or three.
        val late = calendarAt(at("2027-10-30T23:59"))
        val early = calendarAt(at("2027-11-01T00:01"))
        assertThat(Dailies.number(early.today()) - Dailies.number(late.today())).isEqualTo(2)
    }

    @Test
    fun `the next day begins at the zone's own midnight`() {
        assertThat(calendarAt(at("2026-12-18T23:58")).untilNextDay()).isEqualTo(Duration.ofMinutes(2))
        assertThat(calendarAt(at("2026-12-18T00:00")).untilNextDay()).isEqualTo(Duration.ofHours(24))
        // The night the clocks go forward: 22:00 to midnight is still two hours, the day itself 23.
        assertThat(calendarAt(at("2027-03-27T22:00")).untilNextDay()).isEqualTo(Duration.ofHours(2))
        assertThat(calendarAt(at("2027-03-28T00:00")).untilNextDay()).isEqualTo(Duration.ofHours(23))
        assertThat(calendarAt(at("2027-10-31T00:00")).untilNextDay()).isEqualTo(Duration.ofHours(25))
        // Santiago's clocks go from 24:00 to 01:00: its day begins at one, an hour after 23:00.
        val santiago = ZoneId.of("America/Santiago")
        assertThat(calendarAt(at("2026-09-05T23:00", santiago)).untilNextDay()).isEqualTo(Duration.ofHours(1))
    }
}
