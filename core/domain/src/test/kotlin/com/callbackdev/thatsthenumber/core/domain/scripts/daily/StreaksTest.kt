package com.callbackdev.thatsthenumber.core.domain.scripts.daily

import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

/** The streak of PLANNING.md §4.8, and its edge cases of §4.12. */
class StreaksTest {
    private val today: LocalDate = LocalDate.of(2027, 1, 10)

    /** A counted game of Factors on [date], begun on [startedOn]. */
    private fun game(
        date: LocalDate,
        status: GameStatus = GameStatus.WON,
        startedOn: LocalDate = date,
        attempts: Int = if (status == GameStatus.PLAYING) 0 else 3,
        script: Script = Script.FACTORS,
    ) = CountedGame(script, date, startedOn, status, attempts)

    /** Found on its own day, from [days] ago to [until] days ago. */
    private fun run(days: Long, until: Long = 0): List<CountedGame> = (until..days).map { game(today.minusDays(it)) }

    private fun streak(games: List<CountedGame>, script: Script = Script.FACTORS) =
        Streaks.current(script, games, today)

    @Test
    fun `no game, no streak`() {
        assertThat(streak(emptyList())).isEqualTo(0)
    }

    @Test
    fun `the days found on their own day, ending today`() {
        assertThat(streak(run(4))).isEqualTo(5)
    }

    @Test
    fun `a day not played ends the run before it`() {
        val games = run(1) + run(days = 6, until = 3)
        assertThat(streak(games)).isEqualTo(2)
    }

    @Test
    fun `today to play, opened or under way keeps yesterday's run`() {
        val yesterday = run(days = 3, until = 1)
        assertThat(streak(yesterday)).isEqualTo(3)
        assertThat(streak(yesterday + game(today, GameStatus.PLAYING, attempts = 0))).isEqualTo(3)
        assertThat(streak(yesterday + game(today, GameStatus.PLAYING, attempts = 2))).isEqualTo(3)
    }

    @Test
    fun `today missed ends the streak at once`() {
        assertThat(streak(run(days = 3, until = 1) + game(today, GameStatus.LOST))).isEqualTo(0)
    }

    @Test
    fun `a day missed ends the run before it`() {
        val games = run(1) + game(today.minusDays(2), GameStatus.LOST) + run(days = 5, until = 3)
        assertThat(streak(games)).isEqualTo(2)
    }

    @Test
    fun `a day caught up from the archive never counts, won or not`() {
        val caughtUpWon = game(today.minusDays(1), startedOn = today)
        assertThat(caughtUpWon.caughtUp).isTrue()
        assertThat(caughtUpWon.counts).isFalse()
        assertThat(streak(listOf(game(today), caughtUpWon) + run(days = 4, until = 2))).isEqualTo(1)
        val caughtUpLost = game(today.minusDays(1), GameStatus.LOST, startedOn = today)
        assertThat(streak(listOf(game(today), caughtUpLost) + run(days = 4, until = 2))).isEqualTo(1)
        // The day before yesterday missed, yesterday caught up and found, today found: a streak of one.
        val acceptance = listOf(
            game(today.minusDays(2), GameStatus.LOST),
            game(today.minusDays(1), startedOn = today),
            game(today),
        )
        assertThat(streak(acceptance)).isEqualTo(1)
    }

    @Test
    fun `a daily begun at 23 58 and found at 00 03 counts for its day`() {
        // The game keeps its date and the date it was begun on; when it was found does not matter.
        val lateFound = game(today.minusDays(1), startedOn = today.minusDays(1))
        assertThat(lateFound.counts).isTrue()
        assertThat(streak(listOf(lateFound))).isEqualTo(1)
        assertThat(streak(listOf(lateFound, game(today, GameStatus.PLAYING)))).isEqualTo(1)
    }

    @Test
    fun `a run ending the day before yesterday is over`() {
        assertThat(streak(run(days = 5, until = 2))).isEqualTo(0)
    }

    @Test
    fun `the other scripts' games are passed over`() {
        val digits = run(4).map { it.copy(script = Script.DIGITS) }
        assertThat(streak(digits)).isEqualTo(0)
        assertThat(streak(digits + run(1), Script.DIGITS)).isEqualTo(5)
        assertThat(streak(digits + run(1))).isEqualTo(2)
    }

    @Test
    fun `the first daily's date, and a run that reaches it`() {
        val first = Dailies.FIRST
        assertThat(Streaks.current(Script.FACTORS, listOf(game(first)), first)).isEqualTo(1)
        val all = generateSequence(first) { it.plusDays(1) }.takeWhile { !it.isAfter(today) }.map { game(it) }.toList()
        assertThat(all).hasSize(24)
        assertThat(streak(all)).isEqualTo(24)
    }

    @Test
    fun `a script has one counted game a date`() {
        assertThrows(IllegalArgumentException::class.java) { streak(listOf(game(today), game(today, GameStatus.LOST))) }
    }

    @Test
    fun `a day's result follows from its counted game`() {
        assertThat(game(today).result).isEqualTo(DayResult.FOUND)
        assertThat(game(today, GameStatus.LOST).result).isEqualTo(DayResult.MISSED)
        assertThat(game(today, GameStatus.PLAYING, attempts = 1).result).isEqualTo(DayResult.UNDER_WAY)
        assertThat(game(today, GameStatus.PLAYING, attempts = 0).result).isEqualTo(DayResult.NOT_PLAYED)
        // Opened later with no row is not caught up: nothing was played.
        assertThat(game(today.minusDays(3), GameStatus.PLAYING, startedOn = today).caughtUp).isFalse()
        assertThrows(IllegalArgumentException::class.java) { game(today, GameStatus.WON, attempts = 0) }
    }
}
