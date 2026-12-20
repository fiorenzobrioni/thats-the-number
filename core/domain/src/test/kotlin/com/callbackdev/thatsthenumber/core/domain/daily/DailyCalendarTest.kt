package com.callbackdev.thatsthenumber.core.domain.daily

import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddlePlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddlePuzzle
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

    private fun riddle(calendar: DailyCalendar): GameSetup =
        calendar.dailies().single { it.kind == GameKind.RIDDLE && it.level == Level.BASE }

    private fun hidden(setup: GameSetup) = (setup.puzzle as RiddlePuzzle).number

    @Test
    fun `now is the clock's instant, the same in every zone`() {
        val time = at("2026-12-18T23:30")
        assertThat(calendarAt(time).now()).isEqualTo(time.toInstant())
        assertThat(calendarAt(time.withZoneSameInstant(tokyo)).now()).isEqualTo(time.toInstant())
    }

    @Test
    fun `today is the clock's local date, and its dailies are that date's six`() {
        val calendar = calendarAt(at("2026-12-20T09:30"))
        assertThat(calendar.today()).isEqualTo(LocalDate.of(2026, 12, 20))
        assertThat(calendar.dailies()).isEqualTo(Dailies.on(LocalDate.of(2026, 12, 20)))
        assertThat(calendar.dailies().map { it.dailyNumber }).containsExactly(3, 3, 3, 3, 3, 3)
    }

    @Test
    fun `the day changes at midnight with a game open - the game stays its own day's and can be finished`() {
        // Begun at 23:58 on the 18th: the base riddle of #1 hides 50.
        val setup = riddle(calendarAt(at("2026-12-18T23:58")))
        val begun = (Riddle.play(Riddle.start(setup), 20) as RiddlePlay.Accepted).state

        // At 00:03 the calendar names the next day and gives its puzzles.
        val after = calendarAt(at("2026-12-19T00:03"))
        assertThat(after.today()).isEqualTo(LocalDate.of(2026, 12, 19))
        assertThat(riddle(after).dailyNumber).isEqualTo(2)
        assertThat(hidden(riddle(after))).isEqualTo(51)

        // The game begun reads no clock: it is still the 18th's, and its number is found after midnight.
        assertThat(begun.setup.date).isEqualTo(LocalDate.of(2026, 12, 18))
        val finished = (Riddle.play(begun, 50) as RiddlePlay.Accepted).state
        assertThat(finished.status).isEqualTo(GameStatus.WON)
    }

    @Test
    fun `a time zone crossed - each local date has its own puzzles`() {
        val instant = at("2026-12-19T22:00")
        assertThat(calendarAt(instant).today()).isEqualTo(LocalDate.of(2026, 12, 19))
        val inTokyo = calendarAt(instant.withZoneSameInstant(tokyo))
        assertThat(inTokyo.today()).isEqualTo(LocalDate.of(2026, 12, 20))
        assertThat(hidden(riddle(inTokyo))).isEqualTo(74)
    }

    @Test
    fun `flying west over midnight gives the day before again, and the puzzles it had`() {
        val inRome = calendarAt(at("2026-12-20T00:30"))
        val inLondon = calendarAt(at("2026-12-20T00:30").withZoneSameInstant(london))
        assertThat(inRome.today()).isEqualTo(LocalDate.of(2026, 12, 20))
        assertThat(inLondon.today()).isEqualTo(LocalDate.of(2026, 12, 19))
        assertThat(inLondon.dailies()).isEqualTo(Dailies.on(LocalDate.of(2026, 12, 19)))
    }

    @Test
    fun `the clock set back gives the earlier day's puzzles again, the same as they were`() {
        val later = calendarAt(at("2027-01-01T12:00"))
        val back = calendarAt(at("2026-12-31T12:00"))
        assertThat(back.dailies()).isEqualTo(Dailies.on(LocalDate.of(2026, 12, 31)))
        assertThat(hidden(riddle(back))).isEqualTo(55)
        assertThat(hidden(riddle(later))).isEqualTo(17)
    }

    @Test
    fun `the clock set back before the first daily gives no game, and the first daily's own date gives six`() {
        assertThat(calendarAt(at("2026-12-17T23:59")).dailies()).isEmpty()
        assertThat(calendarAt(at("2026-12-18T00:00")).dailies()).hasSize(6)
    }

    @Test
    fun `daylight saving's change at night - one date, one set of puzzles`() {
        val before = calendarAt(at("2027-03-28T01:30"))
        val after = calendarAt(at("2027-03-28T03:30"))
        assertThat(before.today()).isEqualTo(after.today())
        assertThat(before.dailies()).isEqualTo(after.dailies())
        assertThat(before.untilNextDay()).isEqualTo(Duration.ofHours(21).plusMinutes(30))
    }

    @Test
    fun `the next day begins at the zone's own midnight`() {
        assertThat(calendarAt(at("2026-12-18T23:58")).untilNextDay()).isEqualTo(Duration.ofMinutes(2))
        assertThat(calendarAt(at("2027-10-30T23:00")).untilNextDay()).isEqualTo(Duration.ofHours(1))
        assertThat(calendarAt(at("2027-10-31T00:00")).untilNextDay()).isEqualTo(Duration.ofHours(25))
    }
}
