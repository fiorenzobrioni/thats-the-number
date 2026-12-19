package com.callbackdev.thatsthenumber.core.domain.daily

import com.callbackdev.thatsthenumber.core.model.GameKind.RIDDLE
import com.callbackdev.thatsthenumber.core.model.GameKind.TARGET
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDate
import java.time.YearMonth

class ArchiveMonthTest {
    private val today = LocalDate.of(2027, 2, 10)

    @Test
    fun `the archive runs from the first daily's month to today's, and a month outside is brought back`() {
        assertThat(
            ArchiveMonth.months(today),
        ).containsExactly(YearMonth.of(2026, 12), YearMonth.of(2027, 1), YearMonth.of(2027, 2)).inOrder()
        assertThat(ArchiveMonth.of(YearMonth.of(2026, 1), emptyList(), today).month).isEqualTo(YearMonth.of(2026, 12))
        assertThat(ArchiveMonth.of(YearMonth.of(2030, 1), emptyList(), today).month).isEqualTo(YearMonth.of(2027, 2))
        val first = ArchiveMonth.of(ArchiveMonth.FIRST, emptyList(), today)
        assertThat(first.previous).isNull()
        assertThat(first.next).isEqualTo(YearMonth.of(2027, 1))
        assertThat(ArchiveMonth.of(YearMonth.of(2027, 2), emptyList(), today).next).isNull()
        // While the clock says a day before the first daily, the archive is the first daily's month.
        assertThat(ArchiveMonth.months(LocalDate.of(2026, 11, 2))).containsExactly(YearMonth.of(2026, 12))
    }

    @Test
    fun `the days before the first daily and after today are not playable, today is ringed`() {
        val december = ArchiveMonth.of(YearMonth.of(2026, 12), emptyList(), LocalDate.of(2026, 12, 20))
        assertThat(december.days[16].place).isEqualTo(DayPlace.BEFORE_FIRST)
        assertThat(december.days[16].number).isNull()
        assertThat(december.days[16].games).isEmpty()
        assertThat(december.days[17].place).isEqualTo(DayPlace.PAST)
        assertThat(december.days[17].number).isEqualTo(1)
        assertThat(december.days[19].place).isEqualTo(DayPlace.TODAY)
        assertThat(december.days[20].place).isEqualTo(DayPlace.AHEAD)
        assertThat(december.days[20].playable).isFalse()
        assertThat(december.days[20].number).isEqualTo(4)
    }

    @Test
    fun `a day with Target won, the Riddle lost and a level caught up later - its two marks and the month's counts`() {
        val date = LocalDate.of(2027, 2, 3)
        val games = listOf(
            CountedGame(TARGET, Level.BASE, date, date, GameStatus.WON, 2),
            CountedGame(RIDDLE, Level.INTERMEDIATE, date, date, GameStatus.LOST, 5),
            CountedGame(RIDDLE, Level.BASE, date, date.plusDays(4), GameStatus.LOST, 6),
            CountedGame(TARGET, Level.ADVANCED, date.plusDays(1), date.plusDays(5), GameStatus.WON, 3),
            CountedGame(RIDDLE, Level.BASE, date.plusDays(2), date.plusDays(2), GameStatus.PLAYING, 1),
        )
        val month = ArchiveMonth.of(YearMonth.of(2027, 2), games, today)
        val day = month.days[2]
        assertThat(day.games.map { it.kind }).containsExactly(TARGET, RIDDLE).inOrder()
        assertThat(day.games.map { it.result }).containsExactly(DayResult.WON, DayResult.LOST).inOrder()
        assertThat(day.games.map { it.caughtUp }).containsExactly(false, false).inOrder()
        val next = month.days[3]
        assertThat(next.games.first().result).isEqualTo(DayResult.WON)
        assertThat(next.caughtUp).isTrue()
        assertThat(next.games.last().result).isEqualTo(DayResult.NOT_PLAYED)
        assertThat(month.won).isEqualTo(2)
        assertThat(month.lost).isEqualTo(1)
        assertThat(month.underWay).isEqualTo(1)
        assertThat(month.caughtUp).isEqualTo(1)
    }

    @Test
    fun `a month across the change of the clocks has its every day once`() {
        val march = ArchiveMonth.of(YearMonth.of(2027, 3), emptyList(), LocalDate.of(2027, 4, 1))
        assertThat(march.days.map { it.date.dayOfMonth }).isEqualTo((1..31).toList())
        assertThat(march.days.all { it.games.size == 2 }).isTrue()
    }
}
