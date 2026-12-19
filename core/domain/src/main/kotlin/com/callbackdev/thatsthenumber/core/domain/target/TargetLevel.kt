package com.callbackdev.thatsthenumber.core.domain.target

import com.callbackdev.thatsthenumber.core.model.Equation
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation

/**
 * What a level of Target is (PLANNING.md §4.2; Open 25, the prototype's, which the owner found
 * right): how its numbers are drawn, its operations, its targets, and how many steps its shortest
 * way takes.
 *
 * @property small how many small numbers, each from [smallLow] to [smallHigh].
 * @property big how many big numbers, taken from [bigs] without repeats.
 * @property fewest no way of fewer steps may reach the target; [longest] the most a puzzle's
 *   shortest way may take, and the most the generator's chain draws.
 */
data class TargetLevel(
    val level: Level,
    val small: Int,
    val smallLow: Int,
    val smallHigh: Int,
    val big: Int,
    val bigs: List<Int>,
    val operations: List<Operation>,
    val targets: IntRange,
    val fewest: Int,
    val longest: Int,
) {
    /** How many numbers a puzzle of the level shows. */
    val count: Int get() = small + big

    companion object {
        private val ALL = Operation.entries.toList()

        val BASE = TargetLevel(
            level = Level.BASE,
            small = 4,
            smallLow = 1,
            smallHigh = 9,
            big = 0,
            bigs = emptyList(),
            operations = listOf(Operation.PLUS, Operation.MINUS, Operation.TIMES),
            targets = 11..60,
            fewest = 2,
            longest = 2,
        )

        val INTERMEDIATE = TargetLevel(
            level = Level.INTERMEDIATE,
            small = 4,
            smallLow = 1,
            smallHigh = 10,
            big = 1,
            bigs = listOf(10, 15, 20, 25),
            operations = ALL,
            targets = 40..200,
            fewest = 3,
            longest = 3,
        )

        val ADVANCED = TargetLevel(
            level = Level.ADVANCED,
            small = 4,
            smallLow = 1,
            smallHigh = 10,
            big = 2,
            bigs = listOf(25, 50, 75, 100),
            operations = ALL,
            targets = 101..999,
            fewest = 3,
            longest = 4,
        )

        fun of(level: Level): TargetLevel = when (level) {
            Level.BASE -> BASE
            Level.INTERMEDIATE -> INTERMEDIATE
            Level.ADVANCED -> ADVANCED
        }
    }
}

/**
 * Two numbers and an operation, as the game takes them (PLANNING.md §4.2): the larger first for a
 * subtraction and a division, whichever came first; for an addition and a multiplication too, as
 * an equation is written. Null where the game refuses the step: a subtraction that makes zero, a
 * division that is not exact. A result past an `Int` throws: no level comes near it (the largest,
 * 100 × 75 × 10⁴, is 75 000 000), and an arithmetic that is not exact is never a number shown.
 */
fun equationOf(a: Int, operation: Operation, b: Int): Equation? {
    require(a >= 1 && b >= 1) { "numbers above zero" }
    val larger = maxOf(a, b)
    val smaller = minOf(a, b)
    val result = when (operation) {
        Operation.PLUS -> Math.addExact(larger, smaller)
        Operation.TIMES -> Math.multiplyExact(larger, smaller)
        Operation.MINUS -> if (larger == smaller) return null else larger - smaller
        Operation.DIVIDED -> if (larger % smaller != 0) return null else larger / smaller
    }
    return Equation(larger, operation, smaller, result)
}
