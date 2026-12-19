package com.callbackdev.thatsthenumber.core.domain.target

import com.callbackdev.thatsthenumber.core.domain.daily.SeededRandom
import com.callbackdev.thatsthenumber.core.domain.daily.Seeds
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.TargetPuzzle

/**
 * Target's base level (PLANNING.md §4.2, §6.2; Open 39): not generated, since two steps among four
 * numbers from 1 to 9 are few and a generator would give a puzzle again on 1095 days of ten years,
 * but a frozen pool taken in a frozen order, seventeen years long.
 *
 * The pool is every four numbers from 1 to 9 (repeats allowed, ascending) with every target from 11
 * to 60 that is not one of them, reached in two steps and not in one: 6334 puzzles, ordered by the
 * numbers and then the target. Computed at the first ask and kept.
 */
object TargetPool {
    val puzzles: List<TargetPuzzle> by lazy { build() }

    /** The places of [puzzles] in the daily's order (seeded with 401). */
    val dailyOrder: List<Int> by lazy { order(GameMode.DAILY) }

    /** The places of [puzzles] in free play's order (seeded with 411). */
    val freeOrder: List<Int> by lazy { order(GameMode.FREE) }

    /** The base puzzle of the day or the free game [index], round and round its order. */
    fun at(mode: GameMode, index: Long): TargetPuzzle {
        require(index >= 0) { "a day or a count is from 0" }
        val order = if (mode == GameMode.DAILY) dailyOrder else freeOrder
        return puzzles[order[(index % order.size).toInt()]]
    }

    private fun order(mode: GameMode): List<Int> =
        SeededRandom(Seeds.base(GameKind.TARGET, mode, Level.BASE)).shuffled(puzzles.indices.toList())

    private fun build(): List<TargetPuzzle> {
        val rules = TargetLevel.BASE
        val out = ArrayList<TargetPuzzle>()
        for (numbers in ascending(rules.small, rules.smallLow, rules.smallHigh)) {
            for (target in rules.targets) {
                if (target in numbers) continue
                if (Solver.reaches(numbers, target, 1, rules.operations)) continue
                if (Solver.reaches(numbers, target, 2, rules.operations)) out += TargetPuzzle(numbers, target)
            }
        }
        return out
    }

    /** Every list of [count] numbers from [low] to [high], repeats allowed, ascending, in order. */
    private fun ascending(count: Int, low: Int, high: Int): List<List<Int>> = if (count == 0) {
        listOf(emptyList())
    } else {
        (low..high).flatMap { first -> ascending(count - 1, first, high).map { listOf(first) + it } }
    }
}
