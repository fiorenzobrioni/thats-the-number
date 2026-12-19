package com.callbackdev.thatsthenumber.core.domain.target

import com.callbackdev.thatsthenumber.core.domain.daily.Seeds
import com.callbackdev.thatsthenumber.core.domain.write
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.Level
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class TargetGeneratorTest {
    private fun daily(level: Level, day: Long) =
        TargetGenerator.make(TargetLevel.of(level), Seeds.puzzle(GameKind.TARGET, GameMode.DAILY, level, day))

    @Test
    fun `the first day's puzzles are the reference's, with their shortest ways`() {
        val intermediate = daily(Level.INTERMEDIATE, 0)
        assertThat(intermediate.puzzle.numbers).containsExactly(5, 5, 5, 7, 15).inOrder()
        assertThat(intermediate.puzzle.target).isEqualTo(93)
        assertThat(write(intermediate.way)).isEqualTo("15 + 5 = 20; 20 x 5 = 100; 100 - 7 = 93")
        val advanced = daily(Level.ADVANCED, 0)
        assertThat(advanced.puzzle.numbers).containsExactly(1, 5, 6, 10, 50, 100).inOrder()
        assertThat(advanced.puzzle.target).isEqualTo(271)
    }

    @Test
    fun `a year of puzzles at each level is of the level - numbers, target, and steps never fewer than its fewest`() {
        for (level in listOf(Level.INTERMEDIATE, Level.ADVANCED)) {
            val rules = TargetLevel.of(level)
            for (day in 0L until 365) {
                val made = daily(level, day)
                val numbers = made.puzzle.numbers
                assertThat(numbers).hasSize(rules.count)
                assertThat(numbers).isInOrder()
                assertThat(numbers.take(rules.small).all { it in rules.smallLow..rules.smallHigh }).isTrue()
                val big = numbers.drop(rules.small)
                assertThat(rules.bigs).containsAtLeastElementsIn(big)
                assertThat(big.toSet()).hasSize(rules.big)
                assertThat(made.puzzle.target).isIn(rules.targets)
                assertThat(made.puzzle.target).isNotIn(numbers)
                assertThat(made.way.size).isIn(rules.fewest..rules.longest)
                assertThat(Solver.reaches(numbers, made.puzzle.target, rules.fewest - 1, rules.operations)).isFalse()
                assertThat(made.way.last().result).isEqualTo(made.puzzle.target)
            }
        }
    }

    @Test
    fun `the same seed makes the same puzzle, and the next seed another`() {
        assertThat(daily(Level.ADVANCED, 41)).isEqualTo(daily(Level.ADVANCED, 41))
        assertThat(daily(Level.ADVANCED, 41).puzzle).isNotEqualTo(daily(Level.ADVANCED, 42).puzzle)
    }

    @Test
    fun `a draw that fails draws again from the same sequence - a puzzle can take several`() {
        // Ten years of the intermediate level take up to 123 draws a day (PLANNING.md §4.9): pinned in
        // MeasuresTest; here only that a puzzle that needed several is still of its level.
        val several = (0L until 60).map { daily(Level.INTERMEDIATE, it) }.first { it.draws > 1 }
        assertThat(several.way.size).isEqualTo(3)
    }
}
