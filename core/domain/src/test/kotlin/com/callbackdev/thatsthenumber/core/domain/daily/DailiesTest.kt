package com.callbackdev.thatsthenumber.core.domain.daily

import com.callbackdev.thatsthenumber.core.domain.Reference
import com.callbackdev.thatsthenumber.core.domain.game.Games
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.write
import com.callbackdev.thatsthenumber.core.domain.writeClues
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddlePuzzle
import com.callbackdev.thatsthenumber.core.model.TargetPuzzle
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

/**
 * The daily (PLANNING.md §4.5, §6.1): the first day, the seeds, and six puzzles a date.
 * From 1.0.0 what is pinned here is fixed for good (PLANNING.md §6.3): see `ContractTest`.
 */
class DailiesTest {
    @Test
    fun `the six puzzles of seven dates are the reference's, each Target with its shortest way`() {
        for (day in Reference.DAYS) {
            val setups = Dailies.on(day.date)
            assertThat(setups.map { it.kind to it.level }).containsExactly(
                GameKind.TARGET to Level.BASE,
                GameKind.TARGET to Level.INTERMEDIATE,
                GameKind.TARGET to Level.ADVANCED,
                GameKind.RIDDLE to Level.BASE,
                GameKind.RIDDLE to Level.INTERMEDIATE,
                GameKind.RIDDLE to Level.ADVANCED,
            ).inOrder()
            assertThat(setups.map { it.dailyNumber }.distinct()).containsExactly(day.number)
            assertThat(setups.all { it.mode == GameMode.DAILY && it.date == day.date }).isTrue()
            setups.take(3).zip(day.targets).forEach { (setup, expected) ->
                val puzzle = setup.puzzle as TargetPuzzle
                assertThat(puzzle.numbers).isEqualTo(expected.numbers)
                assertThat(puzzle.target).isEqualTo(expected.target)
                assertThat(Target.shortestWay(setup)?.let(::write)).isEqualTo(expected.way)
            }
            setups.drop(3).zip(day.riddles).forEach { (setup, expected) ->
                val puzzle = setup.puzzle as RiddlePuzzle
                assertThat(puzzle.number).isEqualTo(expected.number)
                assertThat(writeClues(puzzle.clues)).isEqualTo(expected.clues)
            }
            setups.forEach { Games.start(it) }
        }
    }

    @Test
    fun `the first daily is the 18th of December 2026, number 1, and the day before has none`() {
        assertThat(Dailies.FIRST).isEqualTo(LocalDate.of(2026, 12, 18))
        assertThat(Dailies.number(Dailies.FIRST)).isEqualTo(1)
        assertThat(Dailies.number(LocalDate.of(2029, 9, 13))).isEqualTo(1001)
        val before = Dailies.FIRST.minusDays(1)
        assertThat(Dailies.has(before)).isFalse()
        assertThat(Dailies.on(before)).isEmpty()
        assertThat(Dailies.of(GameKind.RIDDLE, Level.BASE, before)).isNull()
        assertThrows(IllegalArgumentException::class.java) { Dailies.number(before) }
    }

    @Test
    fun `a date's six setups are the same at every call and in every order of asking`() {
        val date = LocalDate.of(2027, 3, 9)
        val backwards = (GameKind.entries.reversed()).flatMap { kind ->
            Level.entries.reversed().map { Dailies.of(kind, it, date) }
        }
        assertThat(Dailies.on(date)).containsExactlyElementsIn(backwards)
        assertThat(Dailies.on(date)).isEqualTo(Dailies.on(date))
    }

    @Test
    fun `the seeds are the plan's - 401 to 413 for Target, 501 to 513 for the Riddle`() {
        val bases = GameKind.entries.flatMap { kind ->
            listOf(GameMode.DAILY, GameMode.FREE).flatMap { mode -> Level.entries.map { Seeds.base(kind, mode, it) } }
        }
        assertThat(
            bases,
        ).containsExactly(401L, 402L, 403L, 411L, 412L, 413L, 501L, 502L, 503L, 511L, 512L, 513L).inOrder()
        assertThat(Seeds.puzzle(GameKind.RIDDLE, GameMode.DAILY, Level.BASE, 14)).isEqualTo((501L shl 32) + 14)
    }
}
