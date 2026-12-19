package com.callbackdev.thatsthenumber.core.domain.scripts.daily

import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

/** The archive's month of PLANNING.md §4.15, and its edge cases of §4.12. */
class ArchiveMonthTest {
    private val december: YearMonth = YearMonth.of(2026, 12)
    private val today: LocalDate = LocalDate.of(2027, 2, 10)

    private fun game(
        script: Script,
        date: LocalDate,
        status: GameStatus,
        startedOn: LocalDate = date,
        attempts: Int = if (status == GameStatus.PLAYING) 0 else 3,
    ) = CountedGame(script, date, startedOn, status, attempts)

    @Test
    fun `the months run from the first daily's to today's`() {
        assertThat(ArchiveMonth.FIRST).isEqualTo(december)
        assertThat(ArchiveMonth.months(today))
            .containsExactly(december, YearMonth.of(2027, 1), YearMonth.of(2027, 2)).inOrder()
        assertThat(ArchiveMonth.months(Dailies.FIRST)).containsExactly(december)
        // A clock set before the first daily still has the first daily's month, and nothing in it to play.
        val before = LocalDate.of(2026, 10, 3)
        assertThat(ArchiveMonth.months(before)).containsExactly(december)
        assertThat(ArchiveMonth.of(december, emptyList(), before).days.none { it.playable }).isTrue()
    }

    @Test
    fun `the first daily's month`() {
        val month = ArchiveMonth.of(december, emptyList(), today)
        assertThat(month.month).isEqualTo(december)
        assertThat(month.days).hasSize(31)
        assertThat(month.previous).isNull()
        assertThat(month.next).isEqualTo(YearMonth.of(2027, 1))
        // The days before the first daily: no number, no touch.
        val before = month.days.take(17)
        assertThat(before.map { it.place }.toSet()).containsExactly(DayPlace.BEFORE_FIRST)
        assertThat(before.all { it.number == null && it.scripts.isEmpty() && !it.playable }).isTrue()
        val first = month.days[17]
        assertThat(first.date).isEqualTo(Dailies.FIRST)
        assertThat(first.place).isEqualTo(DayPlace.PAST)
        assertThat(first.number).isEqualTo(1)
        assertThat(first.scripts.map { it.script }).containsExactlyElementsIn(Script.entries).inOrder()
        assertThat(first.scripts.map { it.result }.toSet()).containsExactly(DayResult.NOT_PLAYED)
        assertThat(month.days.last().number).isEqualTo(14)
    }

    @Test
    fun `today's month - today ringed, the days after it not playable`() {
        val month = ArchiveMonth.of(YearMonth.of(2027, 2), emptyList(), today)
        assertThat(month.days).hasSize(28)
        assertThat(month.next).isNull()
        assertThat(month.previous).isEqualTo(YearMonth.of(2027, 1))
        assertThat(month.days.take(9).map { it.place }.toSet()).containsExactly(DayPlace.PAST)
        val ringed = month.days[9]
        assertThat(ringed.date).isEqualTo(today)
        assertThat(ringed.place).isEqualTo(DayPlace.TODAY)
        assertThat(ringed.playable).isTrue()
        val ahead = month.days.drop(10)
        assertThat(ahead.map { it.place }.toSet()).containsExactly(DayPlace.AHEAD)
        assertThat(ahead.none { it.playable || it.scripts.isNotEmpty() }).isTrue()
    }

    @Test
    fun `a month asked for outside the archive is brought back to the nearest`() {
        assertThat(ArchiveMonth.of(YearMonth.of(2026, 3), emptyList(), today).month).isEqualTo(december)
        assertThat(ArchiveMonth.of(YearMonth.of(2031, 5), emptyList(), today).month).isEqualTo(YearMonth.of(2027, 2))
        assertThat(ArchiveMonth.of(YearMonth.of(2027, 1), emptyList(), today).month).isEqualTo(YearMonth.of(2027, 1))
    }

    @Test
    fun `a day with one script found, one missed and one caught up later`() {
        val day = LocalDate.of(2027, 1, 5)
        val games = listOf(
            game(Script.FACTORS, day, GameStatus.WON),
            game(Script.DIGITS, day, GameStatus.LOST),
            game(Script.NUMERALS, day, GameStatus.WON, startedOn = LocalDate.of(2027, 1, 9)),
        )
        val month = ArchiveMonth.of(YearMonth.of(2027, 1), games, today)
        val shown = month.days.single { it.date == day }
        assertThat(shown.number).isEqualTo(19)
        assertThat(shown.scripts).containsExactly(
            ScriptDay(Script.FACTORS, DayResult.FOUND, caughtUp = false),
            ScriptDay(Script.DIGITS, DayResult.MISSED, caughtUp = false),
            ScriptDay(Script.NUMERALS, DayResult.FOUND, caughtUp = true),
        ).inOrder()
        assertThat(shown.caughtUp).isTrue()
        assertThat(month.found).isEqualTo(2)
        assertThat(month.missed).isEqualTo(1)
        assertThat(month.caughtUp).isEqualTo(1)
        assertThat(month.days.filter { it.date != day }.none { it.caughtUp }).isTrue()
    }

    @Test
    fun `the month counts what it holds, and nothing of the others`() {
        val games = listOf(
            game(Script.FACTORS, LocalDate.of(2027, 1, 2), GameStatus.WON),
            game(Script.FACTORS, LocalDate.of(2027, 1, 3), GameStatus.PLAYING, attempts = 2),
            game(Script.DIGITS, LocalDate.of(2027, 1, 3), GameStatus.LOST, startedOn = LocalDate.of(2027, 2, 1)),
            game(Script.DIGITS, LocalDate.of(2027, 1, 4), GameStatus.PLAYING, attempts = 0),
            game(Script.FACTORS, LocalDate.of(2026, 12, 31), GameStatus.WON),
            game(Script.FACTORS, LocalDate.of(2027, 2, 1), GameStatus.LOST),
        )
        val month = ArchiveMonth.of(YearMonth.of(2027, 1), games, today)
        assertThat(month.found).isEqualTo(1)
        assertThat(month.missed).isEqualTo(1)
        assertThat(month.underWay).isEqualTo(1)
        assertThat(month.caughtUp).isEqualTo(1)
        assertThat(month.days[3].scripts[1].result).isEqualTo(DayResult.NOT_PLAYED)

        val empty = ArchiveMonth.of(YearMonth.of(2027, 1), emptyList(), today)
        assertThat(listOf(empty.found, empty.missed, empty.underWay, empty.caughtUp)).containsExactly(0, 0, 0, 0)
    }

    @Test
    fun `a month across the change of the clocks has its days, each once`() {
        // In Europe the clocks go forward on 28 March 2027: a day is a date, and the month is whole.
        val march = ArchiveMonth.of(YearMonth.of(2027, 3), emptyList(), LocalDate.of(2027, 4, 2))
        assertThat(march.days).hasSize(31)
        assertThat(march.days.map { it.date.dayOfMonth }).isEqualTo((1..31).toList())
        assertThat(march.days.map { it.number }).isEqualTo((74..104).toList())
        assertThat(march.days.all { it.place == DayPlace.PAST }).isTrue()
    }

    @Test
    fun `a script has one counted game a date`() {
        val day = LocalDate.of(2027, 1, 5)
        val twice = listOf(game(Script.FACTORS, day, GameStatus.WON), game(Script.FACTORS, day, GameStatus.LOST))
        assertThrows(IllegalArgumentException::class.java) { ArchiveMonth.of(YearMonth.of(2027, 1), twice, today) }
    }
}
