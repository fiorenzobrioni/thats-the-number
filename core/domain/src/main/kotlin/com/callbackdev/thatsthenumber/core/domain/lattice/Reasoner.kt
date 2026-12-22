package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.model.LatticeGrid
import com.callbackdev.thatsthenumber.core.model.LatticeHint
import com.callbackdev.thatsthenumber.core.model.LatticeLine
import com.callbackdev.thatsthenumber.core.model.LatticeReason
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Relation

/**
 * The reasoning that finishes a grid (PLANNING.md §4.11), from the [numbers] on it (0 for an open
 * cell) and its borders, never from its solution. It keeps for each open cell the divisors it may still
 * be and takes the easiest step there is, over and over; none guesses, so a grid it finishes has one
 * solution. It holds only while the numbers on the grid are the solution's.
 *
 * 1. **A number told by itself**: the first cell in reading order with one divisor left; else, row by
 *    row and then column by column, the first divisor with one cell left. The base level's step.
 * 2. **A border between two open cells**: what one may be narrows the other. The intermediate's.
 * 3. **A group in a line**: two or three cells that share as many divisors, or two divisors that share
 *    two cells. The advanced's.
 */
class Reasoner(grid: LatticeGrid, numbers: List<Int>) {
    private val frame = Lattices.of(grid)
    private val divisors = frame.divisors

    /** Every border read from each of its cells to the other. */
    private val readings: List<Reading> = frame.borders.zip(frame.relations(grid)).flatMap { (border, relation) ->
        listOf(
            Reading(border.first, border.second, leaves(relation)),
            Reading(border.second, border.first, leaves(relation.flipped())),
        )
    }
    private val from: List<List<Reading>> = readings.groupBy { it.from }.let { by ->
        frame.cells.map { by[it].orEmpty() }
    }

    /** What each open cell may still be, a bit a divisor by its place among them; a filled cell's own. */
    private val may = IntArray(frame.cells.count()) { (1 shl divisors.size) - 1 }
    private val open = BooleanArray(may.size) { true }

    init {
        require(numbers.size == may.size) { "a number, or none, for each cell" }
        // What a border alone forbids: a cell that divides another is not the number itself. Whatever the
        // other side is: what it may still be is step 2's to follow.
        for (reading in readings) may[reading.to] = may[reading.to] and reading.leaves((1 shl divisors.size) - 1)
        numbers.forEachIndexed { cell, number -> if (number != 0) put(cell, number) }
    }

    private class Reading(val from: Int, val to: Int, private val table: IntArray) {
        /** What the other side may be, when this side is one of [mask]'s divisors. */
        fun leaves(mask: Int): Int = table.foldIndexed(0) { i, out, bits ->
            if (mask shr i and 1 == 1) out or bits else out
        }
    }

    /** How many cells are still open. */
    val left: Int get() = open.count { it }

    /** What [cell] may still be, the smallest first; none for a cell that holds a number. */
    fun left(cell: Int): Set<Int> = if (open[cell]) divisorsOf(may[cell]).toSet() else emptySet()

    /** [number] set in [cell], and what that leaves the open cells of its lines and beside it. */
    fun put(cell: Int, number: Int) {
        val bit = 1 shl divisors.indexOf(number).also { require(it >= 0) { "$number is not of this grid" } }
        open[cell] = false
        may[cell] = bit
        for (mate in frame.mates[cell]) if (open[mate]) may[mate] = may[mate] and bit.inv()
        for (reading in from[cell]) if (open[reading.to]) may[reading.to] = may[reading.to] and reading.leaves(bit)
    }

    /** Every cell whose number is told by itself now (step 1), one reason a cell, the easiest first. */
    fun told(): List<LatticeHint.Next> {
        val told = LinkedHashMap<Int, LatticeHint.Next>()
        for (cell in frame.cells) {
            if (open[cell] && may[cell].countOneBits() == 1) {
                val divisor = divisorsOf(may[cell]).single()
                told[cell] = LatticeHint.Next(cell, divisor, LatticeReason.OnlyHereFits, after = null)
            }
        }
        for ((line, cells) in frame.lines) {
            divisors.forEachIndexed { i, divisor ->
                val cell = cells.filter { open[it] && may[it] shr i and 1 == 1 }.singleOrNull()
                if (cell != null && cell !in told) {
                    told[cell] = LatticeHint.Next(cell, divisor, LatticeReason.OnlyPlace(line), after = null)
                }
            }
        }
        return told.values.toList()
    }

    /**
     * The next number to be told with the steps up to [most]'s, and the hardest step it took to see it.
     * Of several groups the last is said: the ones before it were not enough. Null when those steps tell
     * nothing more.
     */
    fun next(most: Level = Level.ADVANCED): LatticeHint.Next? {
        var after: LatticeReason.Leading? = null
        while (true) {
            told().firstOrNull()?.let { return it.copy(after = after) }
            after = when {
                most >= Level.INTERMEDIATE && byBorder() -> after ?: LatticeReason.Borders
                most >= Level.ADVANCED -> byGroup() ?: return null
                else -> return null
            }
        }
    }

    /** Whether the steps up to [most]'s fill every open cell. The cells they tell are filled. */
    fun finishes(most: Level): Boolean {
        while (left > 0) {
            val next = next(most) ?: return false
            put(next.cell, next.divisor)
        }
        return true
    }

    /** Step 2: the first border between two open cells that narrows its other side. */
    private fun byBorder(): Boolean = readings.any { reading ->
        open[reading.from] && open[reading.to] && keep(listOf(reading.to), reading.leaves(may[reading.from]))
    }

    /** Step 3: the first line with a group that takes something away, and the group. */
    private fun byGroup(): LatticeReason.Group? {
        for ((line, cells) in frame.lines) {
            val still = cells.filter { open[it] }
            for (size in 2..3) {
                for (group in groups(still.filter { may[it].countOneBits() <= size }, size)) {
                    val shared = group.fold(0) { mask, cell -> mask or may[cell] }
                    if (shared.countOneBits() == size && keep(still - group.toSet(), shared.inv())) {
                        return LatticeReason.Group(line, group.toSet())
                    }
                }
            }
            val places = divisors.indices.map { i -> still.filter { may[it] shr i and 1 == 1 } }
            for ((i, j) in groups(divisors.indices.toList(), 2)) {
                if (places[i].size == 2 && places[i] == places[j] && keep(places[i], (1 shl i) or (1 shl j))) {
                    return LatticeReason.Group(line, places[i].toSet())
                }
            }
        }
        return null
    }

    /** Leaves [cells] only [mask]'s divisors: whether that took anything away. */
    private fun keep(cells: List<Int>, mask: Int): Boolean {
        val narrowed = cells.filter { may[it] and mask != may[it] }
        for (cell in narrowed) may[cell] = may[cell] and mask
        return narrowed.isNotEmpty()
    }

    private fun divisorsOf(mask: Int): List<Int> = divisors.filterIndexed { i, _ -> mask shr i and 1 == 1 }

    /** For each divisor on one side of a border that says [relation], what the other side may be. */
    private fun leaves(relation: Relation): IntArray = IntArray(divisors.size) { i ->
        divisors.foldIndexed(0) { j, mask, other ->
            if (i != j && Lattices.relation(divisors[i], other) == relation) mask or (1 shl j) else mask
        }
    }

    private fun Relation.flipped(): Relation = when (this) {
        Relation.DIVIDES -> Relation.DIVIDED
        Relation.DIVIDED -> Relation.DIVIDES
        Relation.NEITHER -> Relation.NEITHER
    }

    /** Every [size] of [items], in their order. */
    private fun groups(items: List<Int>, size: Int): Sequence<List<Int>> = sequence {
        if (size == 0) {
            yield(emptyList())
        } else {
            for (k in items.indices) {
                yieldAll(groups(items.subList(k + 1, items.size), size - 1).map { listOf(items[k]) + it })
            }
        }
    }
}
