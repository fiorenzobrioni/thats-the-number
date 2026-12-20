package com.callbackdev.thatsthenumber.core.domain.riddle

import com.callbackdev.thatsthenumber.core.domain.daily.Seeds
import com.callbackdev.thatsthenumber.core.domain.writeClues
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.Level
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class RiddleGeneratorTest {
    private fun daily(level: Level, day: Long) =
        RiddleGenerator.make(RiddleLevel.of(level), Seeds.puzzle(GameKind.RIDDLE, GameMode.DAILY, level, day))

    @Test
    fun `the first day's riddles are the reference's`() {
        assertThat(daily(Level.BASE, 0).puzzle.number).isEqualTo(50)
        assertThat(writeClues(daily(Level.BASE, 0).puzzle.clues))
            .isEqualTo("even above:40 multiple:5 not_multiple:3 digits:2 sum:5")
        assertThat(writeClues(daily(Level.ADVANCED, 0).puzzle.clues))
            .isEqualTo("above:770 divisors:2 hundreds:9 last:7 sum:22")
    }

    /**
     * A year of days at every level (PLANNING.md §12; ten years in MeasuresTest): all the clues
     * together leave the number alone, every clue before the last leaves two numbers at least and
     * keeps no more than 85% of what stood, the groups' limits are kept, and every clue is one the level gives.
     */
    @Test
    fun `a year of riddles at every level - the clues leave the number alone, the last attempt can always be right`() {
        for (level in Level.entries) {
            val rules = RiddleLevel.of(level)
            for (day in 0L until 365) {
                val puzzle = daily(level, day).puzzle
                assertThat(puzzle.number).isIn(rules.range)
                assertThat(puzzle.clues).hasSize(rules.clues)
                assertThat(puzzle.clues.toSet()).hasSize(rules.clues)
                var candidates = rules.range.toList()
                puzzle.clues.forEachIndexed { i, clue ->
                    assertThat(Clues.givenAt(clue, rules)).isTrue()
                    assertThat(Clues.holds(clue, puzzle.number)).isTrue()
                    val kept = candidates.filter { Clues.holds(clue, it) }
                    if (i == puzzle.clues.lastIndex) {
                        assertThat(kept).containsExactly(puzzle.number)
                    } else {
                        assertThat(kept.size).isAtLeast(2)
                        assertThat(20 * kept.size).isAtMost(17 * candidates.size)
                    }
                    candidates = kept
                }
                val groups = puzzle.clues.groupingBy(Clues::group).eachCount()
                for ((group, count) in groups) assertThat(count).isAtMost(group.most)
            }
        }
    }

    @Test
    fun `the same seed makes the same riddle`() {
        assertThat(daily(Level.INTERMEDIATE, 77)).isEqualTo(daily(Level.INTERMEDIATE, 77))
    }
}
