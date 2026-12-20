package com.callbackdev.thatsthenumber.core.domain.daily

import com.callbackdev.thatsthenumber.core.domain.riddle.Clues
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddleGenerator
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddleLevel
import com.callbackdev.thatsthenumber.core.domain.target.Solver
import com.callbackdev.thatsthenumber.core.domain.target.TargetGenerator
import com.callbackdev.thatsthenumber.core.domain.target.TargetLevel
import com.callbackdev.thatsthenumber.core.domain.target.TargetPool
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddlePuzzle
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.util.Locale

/**
 * PLANNING.md §4.9's tables, measured again on ten years of days at every level, nothing sampled,
 * as `tools/measure/daily_games.py` measures them. A figure that changes here changes the plan's
 * table first: what a level asks is the owner's to feel on a phone, and a figure is never moved to
 * agree with the code.
 */
class MeasuresTest {
    private val days = 3650L

    private fun one(x: Double) = String.format(Locale.ROOT, "%.1f", x)

    private fun two(x: Double) = String.format(Locale.ROOT, "%.2f", x)

    private fun percent(part: Int) = String.format(Locale.ROOT, "%.0f%%", 100.0 * part / days)

    private data class TargetMeasure(val steps: Map<Int, String>, val draws: String, val most: Int, val repeats: Int)

    private fun target(level: Level): TargetMeasure {
        val rules = TargetLevel.of(level)
        val steps = mutableMapOf<Int, Int>()
        val draws = mutableListOf<Int>()
        val seen = mutableSetOf<Pair<List<Int>, Int>>()
        var repeats = 0
        for (day in 0 until days) {
            val (puzzle, drawn) = if (level == Level.BASE) {
                TargetPool.at(GameMode.DAILY, day) to 1
            } else {
                val made = TargetGenerator.make(rules, Seeds.puzzle(GameKind.TARGET, GameMode.DAILY, level, day))
                made.puzzle to made.draws
            }
            val way = Solver.shortest(puzzle.numbers, puzzle.target, puzzle.numbers.size - 1, rules.operations)
                ?: error("day $day's Target at $level has no way")
            steps.merge(way.size, 1, Int::plus)
            draws += drawn
            if (!seen.add(puzzle.numbers to puzzle.target)) repeats++
        }
        return TargetMeasure(
            steps = steps.toSortedMap().mapValues { percent(it.value) },
            draws = one(draws.average()),
            most = draws.max(),
            repeats = repeats,
        )
    }

    @Test
    fun `Target's base level - two steps every day, a frozen order, no puzzle repeated`() {
        assertThat(target(Level.BASE)).isEqualTo(TargetMeasure(mapOf(2 to "100%"), "1.0", 1, 0))
    }

    @Test
    fun `Target's intermediate level - three steps every day, 14,8 draws, 123 at the most, 74 days repeating`() {
        assertThat(target(Level.INTERMEDIATE)).isEqualTo(TargetMeasure(mapOf(3 to "100%"), "14.8", 123, 74))
    }

    @Test
    fun `Target's advanced level - three steps 84 percent of days, four 16, 10,4 draws, 89 at most, 14 repeating`() {
        assertThat(target(Level.ADVANCED)).isEqualTo(TargetMeasure(mapOf(3 to "84%", 4 to "16%"), "10.4", 89, 14))
    }

    @Test
    fun `the base level, generated as the others, would repeat a puzzle on 1095 days - why it is a pool`() {
        val seen = mutableSetOf<Pair<List<Int>, Int>>()
        var repeats = 0
        for (day in 0 until days) {
            val seed = Seeds.puzzle(GameKind.TARGET, GameMode.DAILY, Level.BASE, day)
            val puzzle = TargetGenerator.make(TargetLevel.BASE, seed).puzzle
            if (!seen.add(puzzle.numbers to puzzle.target)) repeats++
        }
        assertThat(repeats).isEqualTo(1095)
    }

    /**
     * A reasoner who keeps every clue shown (when [clues] are read) and every direction given, and
     * plays the middle number still standing: the attempt it wins on, or 0 when it loses.
     */
    private fun reason(rules: RiddleLevel, puzzle: RiddlePuzzle, clues: Boolean): Int {
        var low = rules.range.first
        var high = rules.range.last
        var missed = 0
        for (attempt in 1..rules.attempts) {
            val shown = if (clues) minOf(puzzle.clues.size, rules.atStart + missed) else 0
            val standing = (low..high).filter { x -> puzzle.clues.take(shown).all { Clues.holds(it, x) } }
            val guess = standing[(standing.size - 1) / 2]
            if (guess == puzzle.number) return attempt
            missed++
            if (puzzle.number > guess) low = guess + 1 else high = guess - 1
        }
        return 0
    }

    private data class RiddleMeasure(
        val average: String,
        val most: Int,
        val lost: Int,
        val alone: String,
        val draws: String,
        val mostDraws: Int,
    )

    private fun riddle(level: Level): RiddleMeasure {
        val rules = RiddleLevel.of(level)
        val won = mutableListOf<Int>()
        val draws = mutableListOf<Int>()
        var lost = 0
        var alone = 0
        for (day in 0 until days) {
            val made = RiddleGenerator.make(rules, Seeds.puzzle(GameKind.RIDDLE, GameMode.DAILY, level, day))
            draws += made.draws
            val attempt = reason(rules, made.puzzle, clues = true)
            if (attempt > 0) won += attempt else lost++
            if (reason(rules, made.puzzle, clues = false) > 0) alone++
        }
        return RiddleMeasure(two(won.average()), won.max(), lost, percent(alone), one(draws.average()), draws.max())
    }

    @Test
    fun `the Riddle's base level - 3,22 attempts, 5 at most, none lost, the directions alone 29 percent, 1,4 draws`() {
        assertThat(riddle(Level.BASE)).isEqualTo(RiddleMeasure("3.22", 5, 0, "29%", "1.4", 8))
    }

    @Test
    fun `the Riddle's base level hides 98 numbers of its 100 in ten years, where Phase 1 built it to hide 18`() {
        // Open 53 and 54: with its tier's clues alone, the base level hid the multiples of 3 from 12 to
        // 60, and 90, and no other number. `tools/measure/riddle_base.py` measures it.
        val hidden = (0 until days).map { day ->
            RiddleGenerator.make(RiddleLevel.BASE, Seeds.puzzle(GameKind.RIDDLE, GameMode.DAILY, Level.BASE, day))
                .puzzle.number
        }.toSet()
        assertThat(hidden).hasSize(98)
        assertThat((1..100).toSet() - hidden).containsExactly(4, 8)
    }

    @Test
    fun `the Riddle's intermediate level - 3,63 attempts, 5 at the most, none lost, the directions alone 16 percent`() {
        assertThat(riddle(Level.INTERMEDIATE)).isEqualTo(RiddleMeasure("3.63", 5, 0, "16%", "1.2", 6))
    }

    @Test
    fun `the Riddle's advanced level - 3,94 attempts, 5 at the most, none lost, the directions alone 4 percent`() {
        assertThat(riddle(Level.ADVANCED)).isEqualTo(RiddleMeasure("3.94", 5, 0, "4%", "1.0", 3))
    }
}
