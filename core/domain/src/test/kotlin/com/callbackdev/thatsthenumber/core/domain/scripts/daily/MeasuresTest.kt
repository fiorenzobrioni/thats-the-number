package com.callbackdev.thatsthenumber.core.domain.scripts.daily

import com.callbackdev.thatsthenumber.core.domain.scripts.game.Feedback
import com.callbackdev.thatsthenumber.core.domain.scripts.level.Levels
import com.callbackdev.thatsthenumber.core.domain.scripts.script.DigitsScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.FactorsScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumeralsScript
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.Mark
import com.callbackdev.thatsthenumber.core.model.scripts.Script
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
 *
 * The levels (PLANNING.md §4.9's levels table, Phase 2) are measured the same way, every pool of
 * every level, and then again with the solver held to Hard's rule (§4.4): it plays the best row Hard
 * allows, and says how many numbers it needs more attempts for than the level gives, and the fewest
 * rows Hard ever left it (never none: the hidden number always keeps the rule).
 */
class MeasuresTest {
    /**
     * How a pool went: its numbers, the attempts on average, the most a number took, how many took
     * more than [given] (when one is given), and in Hard the fewest rows the rule left the solver.
     */
    private data class Measure(
        val numbers: Int,
        val average: Double,
        val most: Int,
        val beyond: Int = 0,
        val fewest: Int = Int.MAX_VALUE,
    )

    /** What §4.9's levels table says of a pool, as it comes and in Hard. */
    private data class Line(
        val numbers: Int,
        val average: Double,
        val most: Int,
        val hardAverage: Double,
        val hardMost: Int,
        val hardBeyond: Int = 0,
    )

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

    @Test
    fun `Factors at each level is found in the attempts the level gives, and in Hard as the plan measured`() {
        for (level in Level.entries) {
            val rules = Levels.of(Script.FACTORS, level)
            val pool = rules.pools.single().pool
            val rows = pool.numbers.map(rules.numberScript::spell)
            assertLevel("Factors, $level", rows, rules.attempts, FACTORS_LEVELS.getValue(level))
        }
    }

    @Test
    fun `every family of Digits at each level is found in six attempts, and in Hard as the plan measured`() {
        for (level in Level.entries) {
            val rules = Levels.of(Script.DIGITS, level)
            for ((family, pool) in rules.pools) {
                val tiles = rules.tiles.single()
                val line = (if (tiles == 3) DIGITS_BASE else DIGITS_FOUR).getValue(checkNotNull(family))
                val rows = pool.numbers.map(DigitsScript::spell)
                assertLevel("Digits, $level, $family", rows, rules.attempts, line)
            }
        }
    }

    @Test
    fun `a numeral of every length of every level is found in its attempts, and in Hard as the plan measured`() {
        for (level in Level.entries) {
            val rules = Levels.of(Script.NUMERALS, level)
            val byLength = rules.pools.single().pool.numbers.map(NumeralsScript::spell).groupBy { it.size }

            assertWithMessage("$level, lengths").that(byLength.keys).containsExactlyElementsIn(rules.tiles)
            for ((letters, rows) in byLength.toSortedMap()) {
                assertLevel(
                    "Numerals, $level, $letters letters",
                    rows,
                    rules.attempts,
                    NUMERALS_LEVELS.getValue(letters),
                )
            }
        }
    }

    /**
     * A level's pool measured as it comes and in Hard, against its line of §4.9's levels table: as
     * it comes, no number beyond the attempts [given]; in Hard, the numbers beyond them the plan
     * counted, and never a position without two rows to play.
     */
    private fun assertLevel(name: String, rows: List<List<Int>>, given: Int, line: Line) {
        val marks = table(rows)
        val plain = measure(name, rows, marks, given, hard = false)
        val hard = measure("$name, in Hard", rows, marks, given, hard = true)

        assertWithMessage("$name, numbers").that(plain.numbers).isEqualTo(line.numbers)
        assertWithMessage("$name, average").that(plain.average).isWithin(NEAR).of(line.average)
        assertWithMessage("$name, the most").that(plain.most).isEqualTo(line.most)
        assertWithMessage("$name, beyond the attempts").that(plain.beyond).isEqualTo(0)
        assertWithMessage("$name, in Hard, average").that(hard.average).isWithin(NEAR).of(line.hardAverage)
        assertWithMessage("$name, in Hard, the most").that(hard.most).isEqualTo(line.hardMost)
        assertWithMessage("$name, in Hard, beyond the attempts").that(hard.beyond).isEqualTo(line.hardBeyond)
        assertWithMessage("$name, in Hard, the fewest rows left").that(hard.fewest).isEqualTo(HARD_FEWEST)
    }

    /** Every row of [rows] hidden in turn and found by the solver; the line goes to the test's report. */
    private fun measure(name: String, rows: List<List<Int>>): Measure =
        measure(name, rows, table(rows), given = null, hard = false)

    /** Every row's marks against every hidden row, each as one number. */
    private fun table(rows: List<List<Int>>): Array<IntArray> =
        Array(rows.size) { row -> IntArray(rows.size) { hidden -> code(rows[row], rows[hidden]) } }

    private fun measure(
        name: String,
        rows: List<List<Int>>,
        marks: Array<IntArray>,
        given: Int?,
        hard: Boolean,
    ): Measure {
        val found = IntArray(rows.size)
        val solver = Solver(rows, marks, found, hard)
        solver.solve(rows.indices.toList(), attempt = 1, Rule(IntArray(rows.first().size) { NONE }, emptyMap()))

        check(found.all { it > 0 }) { "$name: a number was never found" }
        val spread = found.groupBy { it }.toSortedMap().map { (attempts, numbers) -> "$attempts: ${numbers.size}" }
        val measure = Measure(
            numbers = rows.size,
            average = found.average(),
            most = found.max(),
            beyond = given?.let { g -> found.count { it > g } } ?: 0,
            fewest = solver.fewest,
        )
        println(
            String.format(Locale.ROOT, "%s: %d numbers, %.2f on average, %s", name, rows.size, measure.average, spread),
        )
        return measure
    }

    /**
     * What Hard asks of the solver's next row (PLANNING.md §4.4): the tile [fixed] in each place
     * ([NONE] where nothing is), and how many times each symbol found must be [held].
     */
    private class Rule(val fixed: IntArray, val held: Map<Int, Int>)

    /** The solver over one pool; in [hard], held to Hard's rule by what its own rows found. */
    private inner class Solver(
        private val rows: List<List<Int>>,
        private val marks: Array<IntArray>,
        private val found: IntArray,
        private val hard: Boolean,
    ) {
        private val counts = rows.map { row -> row.groupingBy { it }.eachCount() }

        /** The fewest rows Hard ever left the solver. */
        var fewest = Int.MAX_VALUE
            private set

        /**
         * The solver's turn with the numbers [standing]: it plays its row, and goes on with each
         * group of numbers the marks leave. [found] takes the attempt each number was found at.
         */
        fun solve(standing: List<Int>, attempt: Int, rule: Rule) {
            check(attempt <= GIVE_UP) { "the solver goes round in circles" }
            val legal = if (hard) rows.indices.filter { allowed(it, rule) } else rows.indices.toList()
            if (hard) fewest = minOf(fewest, legal.size)
            val row = if (standing.size == 1) standing.single() else best(marks, standing, legal)
            for ((code, group) in standing.groupBy { marks[row][it] }) {
                if (code == allRight(marks, row)) {
                    found[row] = attempt
                } else {
                    solve(group, attempt + 1, if (hard) after(rule, row, group.first()) else rule)
                }
            }
        }

        private fun allowed(row: Int, rule: Rule): Boolean =
            rule.fixed.indices.all { rule.fixed[it] == NONE || rows[row][it] == rule.fixed[it] } &&
                rule.held.all { (tile, times) -> (counts[row][tile] ?: 0) >= times }

        /** The rule once [row] is played against [hidden]: its rights fixed, its symbols found held. */
        private fun after(rule: Rule, row: Int, hidden: Int): Rule {
            val rowMarks = Feedback.marks(rows[row], rows[hidden])
            val fixed = rule.fixed.copyOf()
            val here = HashMap<Int, Int>()
            for (i in rowMarks.indices) {
                if (rowMarks[i] == Mark.RIGHT) fixed[i] = rows[row][i]
                if (rowMarks[i].found) here.merge(rows[row][i], 1, Int::plus)
            }
            val held = HashMap(rule.held)
            for ((tile, times) in here) held.merge(tile, times, ::maxOf)
            return Rule(fixed, held)
        }
    }

    /**
     * The row among [legal] that leaves the fewest numbers standing on average; one still standing
     * before one that is not.
     */
    private fun best(marks: Array<IntArray>, standing: List<Int>, legal: List<Int>): Int {
        val isStanding = BooleanArray(marks.size).also { for (i in standing) it[i] = true }
        var best = -1
        var least = Long.MAX_VALUE
        val counts = HashMap<Int, Int>()
        for (row in legal) {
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

        /** A place Hard fixes nothing in. No tile of any script is negative. */
        const val NONE = -1

        /** The fewest rows Hard ever left the solver, in every pool of every level (PLANNING.md §4.4). */
        const val HARD_FEWEST = 2

        /** §4.9's levels table: Factors. */
        val FACTORS_LEVELS: Map<Level, Line> = mapOf(
            Level.BASE to Line(70, 2.43, 3, 2.43, 3),
            Level.INTERMEDIATE to Line(803, 3.01, 4, 3.10, 5),
            Level.ADVANCED to Line(1855, 4.16, 7, 4.81, 11, hardBeyond = 156),
        )

        /** §4.9's levels table: Digits' base level, the three-digit multiples. */
        val DIGITS_BASE: Map<Family, Line> = mapOf(
            Family.MULTIPLES_OF_9 to Line(100, 3.30, 5, 3.38, 5),
            Family.MULTIPLES_OF_11 to Line(81, 3.07, 4, 3.16, 5),
            Family.MULTIPLES_OF_7 to Line(128, 3.27, 5, 3.30, 5),
            Family.MULTIPLES_OF_13 to Line(69, 2.96, 4, 2.97, 4),
        )

        /** §4.9's levels table: the four-digit families, the intermediate level's and the advanced level's. */
        val DIGITS_FOUR: Map<Family, Line> = mapOf(
            Family.MULTIPLES_OF_9 to Line(1000, 3.48, 5, 3.55, 5),
            Family.MULTIPLES_OF_11 to Line(819, 3.34, 4, 3.37, 6),
            Family.MULTIPLES_OF_7 to Line(1286, 3.44, 4, 3.51, 6),
            Family.TRIANGULAR to Line(96, 2.66, 4, 2.66, 4),
            Family.SQUARES to Line(68, 2.50, 3, 2.50, 4),
            Family.MULTIPLES_OF_13 to Line(693, 3.21, 4, 3.26, 5),
            Family.PRIMES to Line(1061, 3.43, 5, 3.58, 6),
        )

        /** §4.9's levels table: Numerals, by the numeral's length. */
        val NUMERALS_LEVELS: Map<Int, Line> = mapOf(
            4 to Line(215, 2.81, 4, 2.82, 4),
            5 to Line(389, 2.67, 3, 2.69, 5, hardBeyond = 3),
            6 to Line(573, 2.51, 3, 2.51, 3),
            7 to Line(691, 2.34, 3, 2.34, 3),
            8 to Line(691, 2.22, 3, 2.22, 3),
            9 to Line(573, 2.07, 3, 2.07, 3),
        )
    }
}
