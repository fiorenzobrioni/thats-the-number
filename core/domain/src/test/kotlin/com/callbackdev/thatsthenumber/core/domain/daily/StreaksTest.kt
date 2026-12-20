package com.callbackdev.thatsthenumber.core.domain.daily

import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameKind.RIDDLE
import com.callbackdev.thatsthenumber.core.model.GameKind.TARGET
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.GameStatus.LOST
import com.callbackdev.thatsthenumber.core.model.GameStatus.PLAYING
import com.callbackdev.thatsthenumber.core.model.GameStatus.WON
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Level.ADVANCED
import com.callbackdev.thatsthenumber.core.model.Level.BASE
import com.callbackdev.thatsthenumber.core.model.Level.INTERMEDIATE
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class StreaksTest {
    private val today = LocalDate.of(2027, 2, 10)

    private fun game(
        daysAgo: Long,
        status: GameStatus,
        level: Level = INTERMEDIATE,
        kind: GameKind = TARGET,
        lateBy: Long = 0,
        moves: Int = 3,
    ): CountedGame {
        val date = today.minusDays(daysAgo)
        return CountedGame(kind, level, date, date.plusDays(lateBy), status, moves)
    }

    private fun streak(vararg games: CountedGame, kind: GameKind = TARGET) =
        Streaks.current(kind, games.toList(), today)

    @Test
    fun `a day won at any level counts, whichever level`() {
        assertThat(streak(game(0, WON, BASE), game(1, WON, ADVANCED), game(2, WON))).isEqualTo(3)
    }

    @Test
    fun `a day with one level lost and another won counts`() {
        assertThat(streak(game(1, LOST, BASE), game(1, WON, ADVANCED), game(2, WON))).isEqualTo(2)
    }

    @Test
    fun `today with every level lost ends the streak at once`() {
        val run = arrayOf(game(1, WON), game(2, WON))
        assertThat(streak(*run, game(0, LOST, BASE), game(0, LOST), game(0, LOST, ADVANCED))).isEqualTo(0)
    }

    @Test
    fun `today with one level lost and two to play keeps yesterday's run, and so does today under way or to play`() {
        val run = arrayOf(game(1, WON), game(2, WON))
        assertThat(streak(*run, game(0, LOST, BASE))).isEqualTo(2)
        assertThat(streak(*run, game(0, LOST, BASE), game(0, LOST))).isEqualTo(2)
        assertThat(streak(*run, game(0, PLAYING))).isEqualTo(2)
        assertThat(streak(*run, game(0, PLAYING, moves = 0))).isEqualTo(2)
        assertThat(streak(*run)).isEqualTo(2)
    }

    @Test
    fun `today won adds to the run`() {
        assertThat(streak(game(0, WON, ADVANCED), game(1, WON), game(2, WON))).isEqualTo(3)
    }

    @Test
    fun `a day missed in between breaks the run, and a day lost at every level played too`() {
        assertThat(streak(game(1, WON), game(3, WON))).isEqualTo(1)
        assertThat(streak(game(1, WON), game(2, LOST), game(3, WON))).isEqualTo(1)
        assertThat(streak(game(2, WON))).isEqualTo(0)
    }

    @Test
    fun `a day caught up from the archive never counts, won or not`() {
        assertThat(streak(game(1, WON), game(2, WON, lateBy = 2), game(3, WON))).isEqualTo(1)
        assertThat(streak(game(1, WON, lateBy = 1))).isEqualTo(0)
    }

    @Test
    fun `a daily begun at 23-58 and won at 00-03 counts for its day`() {
        // Begun on its date: the end's date is not kept, only the start's.
        assertThat(streak(game(1, WON, lateBy = 0), game(0, PLAYING))).isEqualTo(1)
    }

    @Test
    fun `the other game's days are passed over - each game has its own`() {
        val games = listOf(game(0, WON), game(1, WON), game(0, WON, kind = RIDDLE))
        assertThat(Streaks.current(TARGET, games, today)).isEqualTo(2)
        assertThat(Streaks.current(RIDDLE, games, today)).isEqualTo(1)
    }

    @Test
    fun `a run that reaches the first daily ends there`() {
        val first = Dailies.FIRST
        val games = (0L..3).map { CountedGame(TARGET, BASE, first.plusDays(it), first.plusDays(it), WON, 2) }
        assertThat(Streaks.current(TARGET, games, first.plusDays(3))).isEqualTo(4)
        assertThat(Streaks.current(TARGET, games.take(1), first)).isEqualTo(1)
    }

    @Test
    fun `a game won with help counts - a counted game holds no helps, only whether it was won`() {
        // Target's helps are kept with its game and marked on its card (§4.8); the streak never reads them.
        assertThat(streak(game(0, WON, moves = 4), game(1, WON))).isEqualTo(2)
    }

    @Test
    fun `a practice replay won changes nothing - it is never counted, and a second game of a level is an error`() {
        assertThrows(IllegalArgumentException::class.java) { streak(game(0, WON), game(0, LOST)) }
    }

    @Test
    fun `a day's result is the best of its levels`() {
        fun day(vararg games: CountedGame) = GameDay.of(TARGET, games.toList())
        assertThat(day(game(0, LOST, BASE), game(0, WON)).result).isEqualTo(DayResult.WON)
        assertThat(day(game(0, LOST, BASE), game(0, PLAYING)).result).isEqualTo(DayResult.UNDER_WAY)
        assertThat(day(game(0, LOST, BASE), game(0, PLAYING, moves = 0)).result).isEqualTo(DayResult.LOST)
        assertThat(day(game(0, PLAYING, moves = 0)).result).isEqualTo(DayResult.NOT_PLAYED)
        assertThat(day().result).isEqualTo(DayResult.NOT_PLAYED)
        // A Target given up with no step is lost all the same.
        assertThat(day(game(0, LOST, moves = 0)).result).isEqualTo(DayResult.LOST)
    }

    @Test
    fun `a day is caught up when its result came later, from the archive`() {
        fun day(vararg games: CountedGame) = GameDay.of(TARGET, games.toList())
        assertThat(day(game(5, WON, lateBy = 2)).caughtUp).isTrue()
        assertThat(day(game(5, WON, BASE, lateBy = 2), game(5, WON)).caughtUp).isFalse()
        assertThat(day(game(5, LOST, BASE, lateBy = 2), game(5, LOST, lateBy = 3)).caughtUp).isTrue()
        assertThat(day(game(5, LOST, BASE, lateBy = 2), game(5, LOST)).caughtUp).isFalse()
        assertThat(day(game(5, PLAYING, moves = 0, lateBy = 1)).caughtUp).isFalse()
    }

    @Test
    fun `the longest run is wherever it lies - ended long ago, or running`() {
        // Twelve to eight days ago, five days; four to two days ago, three; today and yesterday.
        val games =
            (8L..12).map { game(it, WON) } + (2L..4).map { game(it, WON, BASE) } + listOf(game(0, WON), game(1, WON))
        assertThat(Streaks.longest(TARGET, games)).isEqualTo(5)
        assertThat(Streaks.current(TARGET, games, today)).isEqualTo(5)
        assertThat(Streaks.longest(TARGET, (0L..9).map { game(it, WON) })).isEqualTo(10)
        assertThat(Streaks.longest(TARGET, emptyList())).isEqualTo(0)
    }

    @Test
    fun `the longest run - a day caught up later breaks it, a day lost breaks it, the other game is its own`() {
        val broken = listOf(game(5, WON), game(4, WON, lateBy = 1), game(3, WON), game(2, WON))
        assertThat(Streaks.longest(TARGET, broken)).isEqualTo(2)
        val lost = listOf(game(3, WON), game(2, LOST), game(2, LOST, BASE), game(1, WON))
        assertThat(Streaks.longest(TARGET, lost)).isEqualTo(1)
        val riddle = (0L..3).map { game(it, WON, kind = RIDDLE) }
        assertThat(Streaks.longest(TARGET, riddle + game(9, WON))).isEqualTo(1)
        assertThat(Streaks.longest(RIDDLE, riddle)).isEqualTo(4)
    }

    @Test
    fun `the longest run reaches back to the first daily`() {
        val first = LocalDate.of(2026, 12, 18)
        val run = (0L..2).map { CountedGame(TARGET, BASE, first.plusDays(it), first.plusDays(it), WON, 2) }
        assertThat(Streaks.longest(TARGET, run)).isEqualTo(3)
    }
}
