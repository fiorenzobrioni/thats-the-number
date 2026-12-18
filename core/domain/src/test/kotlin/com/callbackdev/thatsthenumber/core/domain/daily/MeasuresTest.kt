package com.callbackdev.thatsthenumber.core.domain.daily

import com.callbackdev.thatsthenumber.core.domain.game.Feedback
import com.callbackdev.thatsthenumber.core.domain.script.DigitsScript
import com.callbackdev.thatsthenumber.core.domain.script.FactorsScript
import com.callbackdev.thatsthenumber.core.domain.script.NumeralsScript
import com.callbackdev.thatsthenumber.core.model.Family
import com.callbackdev.thatsthenumber.core.model.Mark
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import java.util.Locale

/**
 * The measures of PLANNING.md §4.9, taken again on the engine's own pools and with the engine's own
 * marks: every number of every pool of the daily is hidden in turn and found by a solver.
 *
 * The solver is greedy and near the best possible play: it plays the row of the pool that leaves
 * the fewest numbers standing on average, one still standing when two rows leave as few, the
 * smaller when they still do. It only plays rows of the pool, which no game refuses. A person needs
 * about one attempt more.
 *
 * What is pinned is what the game promises: how many numbers a pool has, and that the solver finds
 * every one of them within the attempts the daily gives. The averages are the plan's table, to two
 * places: the pools and the solver are both exact, so a figure that moves says a rule has changed.
 * The test prints each pool's line to its report, with how many numbers took each count of attempts.
 */
class MeasuresTest {
    /** How a pool went: its numbers, the attempts on average, the most a number took. */
    private data class Measure(val numbers: Int, val average: Double, val most: Int)

    @Test
    fun `Factors is found in six attempts, in three on average`() {
        val measure = measure("Factors", Pools.factors.numbers.map(FactorsScript.DAILY::spell))

        assertWithMessage("numbers").that(measure.numbers).isEqualTo(803)
        assertWithMessage("the most").that(measure.most).isAtMost(Dailies.ATTEMPTS)
        assertWithMessage("average").that(measure.average).isWithin(NEAR).of(FACTORS_AVERAGE)
    }

    @Test
    fun `every family of Digits is found in six attempts`() {
        val measures = Family.entries.associateWith { family ->
            measure("Digits, $family", Pools.digits(family).numbers.map(DigitsScript::spell))
        }
        for ((family, measure) in measures) {
            val (numbers, average) = DIGITS.getValue(family)

            assertWithMessage("$family, numbers").that(measure.numbers).isEqualTo(numbers)
            assertWithMessage("$family, the most").that(measure.most).isAtMost(Dailies.ATTEMPTS)
            assertWithMessage("$family, average").that(measure.average).isWithin(NEAR).of(average)
        }
    }

    @Test
    fun `a numeral of every length is found in four attempts`() {
        val rows = Pools.numerals.numbers.map(NumeralsScript::spell).groupBy { it.size }

        assertWithMessage("lengths").that(rows.keys).containsExactlyElementsIn(Pools.NUMERALS_TILES)
        val measures = rows.toSortedMap().mapValues { (letters, numerals) ->
            measure("Numerals, $letters letters", numerals)
        }
        for ((letters, measure) in measures) {
            val (numbers, average) = NUMERALS.getValue(letters)

            assertWithMessage("$letters letters, numbers").that(measure.numbers).isEqualTo(numbers)
            assertWithMessage("$letters letters, the most").that(measure.most).isAtMost(Dailies.NUMERALS_ATTEMPTS)
            assertWithMessage("$letters letters, average").that(measure.average).isWithin(NEAR).of(average)
        }
    }

    /** Every row of [rows] hidden in turn and found by the solver; the line goes to the test's report. */
    private fun measure(name: String, rows: List<List<Int>>): Measure {
        val marks = Array(rows.size) { row -> IntArray(rows.size) { hidden -> code(rows[row], rows[hidden]) } }
        val found = IntArray(rows.size)
        solve(marks, rows.indices.toList(), attempt = 1, found)

        check(found.all { it > 0 }) { "$name: a number was never found" }
        val spread = found.groupBy { it }.toSortedMap().map { (attempts, numbers) -> "$attempts: ${numbers.size}" }
        val measure = Measure(rows.size, found.average(), found.max())
        println(
            String.format(Locale.ROOT, "%s: %d numbers, %.2f on average, %s", name, rows.size, measure.average, spread),
        )
        return measure
    }

    /**
     * The solver's turn with the numbers [standing]: it plays its row, and goes on with each group
     * of numbers the marks leave. [found] takes the attempt each number was found at.
     */
    private fun solve(marks: Array<IntArray>, standing: List<Int>, attempt: Int, found: IntArray) {
        check(attempt <= GIVE_UP) { "the solver goes round in circles" }
        val row = if (standing.size == 1) standing.single() else best(marks, standing)
        for ((code, group) in standing.groupBy { marks[row][it] }) {
            if (code == allRight(marks, row)) found[row] = attempt else solve(marks, group, attempt + 1, found)
        }
    }

    /** The row that leaves the fewest numbers standing on average; one still standing before one that is not. */
    private fun best(marks: Array<IntArray>, standing: List<Int>): Int {
        val isStanding = BooleanArray(marks.size).also { for (i in standing) it[i] = true }
        var best = -1
        var least = Long.MAX_VALUE
        val counts = HashMap<Int, Int>()
        for (row in marks.indices) {
            counts.clear()
            for (hidden in standing) counts.merge(marks[row][hidden], 1, Int::plus)
            // Twice the sum of the squares, less one for a row that may be the number itself.
            val score = 2 * counts.values.sumOf { it.toLong() * it } - if (isStanding[row]) 1 else 0
            if (score < least) {
                least = score
                best = row
            }
        }
        return best
    }

    private fun allRight(marks: Array<IntArray>, row: Int): Int = marks[row][row]

    /** A row's marks as one number, a digit in base three a tile. */
    private fun code(row: List<Int>, hidden: List<Int>): Int = Feedback.marks(row, hidden).fold(0) { code, mark ->
        code * MARKS + when (mark) {
            Mark.ABSENT -> 0
            Mark.ELSEWHERE -> 1
            Mark.RIGHT -> 2
        }
    }

    private companion object {
        const val MARKS = 3
        const val GIVE_UP = 12

        /** Half of the last place the averages are written to. */
        const val NEAR = 0.005

        const val FACTORS_AVERAGE = 3.01

        /** Each family's numbers and the attempts on average. */
        val DIGITS: Map<Family, Pair<Int, Double>> = mapOf(
            Family.MULTIPLES_OF_9 to (1000 to 3.48),
            Family.MULTIPLES_OF_11 to (819 to 3.34),
            Family.MULTIPLES_OF_7 to (1286 to 3.44),
            Family.TRIANGULAR to (96 to 2.66),
            Family.SQUARES to (68 to 2.50),
            Family.MULTIPLES_OF_13 to (693 to 3.21),
            Family.PRIMES to (1061 to 3.43),
        )

        /** Each length's numerals and the attempts on average. */
        val NUMERALS: Map<Int, Pair<Int, Double>> = mapOf(5 to (389 to 2.67), 6 to (573 to 2.51), 7 to (691 to 2.34))
    }
}
