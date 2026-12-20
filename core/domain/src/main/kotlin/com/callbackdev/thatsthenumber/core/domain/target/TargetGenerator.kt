package com.callbackdev.thatsthenumber.core.domain.target

import com.callbackdev.thatsthenumber.core.domain.daily.SeededRandom
import com.callbackdev.thatsthenumber.core.model.Equation
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetPuzzle

/**
 * Target's generator (PLANNING.md §4.2), for the intermediate and advanced levels: from a seed, a
 * puzzle whose shortest way takes the level's steps, the same on every phone and in every version
 * until Phase 8, when it is pinned for good (§6.3).
 *
 * Draws until a draw passes, every draw from the same [SeededRandom] in this order: the small
 * numbers; the big ones (the level's list shuffled, the first taken); the order of a chain (the
 * numbers shuffled); the chain's length; the chain, from the order's end, each step an operation
 * drawn. A draw fails at a multiplication or division by 1, a subtraction of equals, an inexact
 * division or a result below 2; it passes when the chain's value is among the level's targets, is
 * not one of the numbers, and no way of fewer than the level's fewest steps reaches it.
 */
object TargetGenerator {
    /**
     * A puzzle made: the [puzzle], a [way] of the fewest steps (the search's, §4.2), and how many
     * [draws] it took.
     */
    data class Made(val puzzle: TargetPuzzle, val way: List<Equation>, val draws: Int)

    fun make(rules: TargetLevel, seed: Long): Made {
        val random = SeededRandom(seed)
        var draws = 0
        while (true) {
            draws++
            val small = List(rules.small) {
                rules.smallLow + random.nextInt(rules.smallHigh - rules.smallLow + 1)
            }.sorted()
            val big = random.shuffled(rules.bigs).take(rules.big).sorted()
            val numbers = small + big
            val order = random.shuffled(numbers).toMutableList()
            val steps = rules.fewest + random.nextInt(rules.longest - rules.fewest + 1)
            val value = chain(order, steps, rules.operations, random) ?: continue
            if (value !in rules.targets || value in numbers) continue
            if (Solver.reaches(numbers, value, rules.fewest - 1, rules.operations)) continue
            val way = checkNotNull(Solver.shortest(numbers, value, rules.longest, rules.operations)) {
                "the chain itself is a way of ${rules.longest} steps at the most"
            }
            return Made(TargetPuzzle(numbers, value), way, draws)
        }
    }

    /** The chain's value, or null when a step fails; [order] is taken from its end. */
    private fun chain(order: MutableList<Int>, steps: Int, operations: List<Operation>, random: SeededRandom): Int? {
        var value = order.removeAt(order.lastIndex)
        repeat(steps) {
            val other = order.removeAt(order.lastIndex)
            val operation = operations[random.nextInt(operations.size)]
            if ((operation == Operation.TIMES || operation == Operation.DIVIDED) &&
                minOf(value, other) == 1
            ) {
                return null
            }
            val made = equationOf(value, operation, other) ?: return null
            if (made.result < 2) return null
            value = made.result
        }
        return value
    }
}
