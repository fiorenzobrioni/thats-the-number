package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.model.LatticeGrid
import com.callbackdev.thatsthenumber.core.model.LatticeLine
import com.callbackdev.thatsthenumber.core.model.Relation
import java.util.concurrent.ConcurrentHashMap

/** A border: the cell on its left or above it, and the one on its right or below it. */
data class LatticeBorder(val first: Int, val second: Int)

/**
 * What every grid of a number has alike (PLANNING.md §4.11): its divisors, which are its side too, its
 * cells row by row, its rows and columns, and the borders between its neighbours.
 */
class LatticeFrame internal constructor(val number: Int) {
    /** The number's divisors, the smallest first. */
    val divisors: List<Int> = (1..number).filter { number % it == 0 }

    val side: Int = divisors.size

    val cells: IntRange = 0 until side * side

    /** The rows from the top, then the columns from the left, each its cells in order. */
    val lines: List<Pair<LatticeLine, List<Int>>> =
        List(side) { r -> LatticeLine.ROW to List(side) { c -> r * side + c } } +
            List(side) { c -> LatticeLine.COLUMN to List(side) { r -> r * side + c } }

    /** For each cell, the others of its row and of its column. */
    val mates: List<Set<Int>> = cells.map { cell ->
        lines.map { it.second }.filter { cell in it }.flatten().toSet() - cell
    }

    /** The borders, by their first cell in reading order, the one on its right before the one below. */
    val borders: List<LatticeBorder> = cells.flatMap { cell ->
        listOfNotNull(
            LatticeBorder(cell, cell + 1).takeIf { column(cell) < side - 1 },
            LatticeBorder(cell, cell + side).takeIf { row(cell) < side - 1 },
        )
    }

    fun row(cell: Int): Int = cell / side

    fun column(cell: Int): Int = cell % side

    /** What each of [borders] says on [grid], in their order: its signs follow from its solution. */
    fun relations(grid: LatticeGrid): List<Relation> =
        borders.map { (first, second) -> Lattices.relation(grid.solution[first], grid.solution[second]) }

    /** Whether [grid] is one of the number's: each divisor once in every row and in every column. */
    fun holds(grid: LatticeGrid): Boolean = grid.number == number && grid.cells == side * side &&
        lines.all { (_, line) -> line.map { grid.solution[it] }.sorted() == divisors }
}

/** The numbers' frames, each made once, and what two numbers are to each other. */
object Lattices {
    private val frames = ConcurrentHashMap<Int, LatticeFrame>()

    fun of(number: Int): LatticeFrame = frames.getOrPut(number) { LatticeFrame(number) }

    fun of(grid: LatticeGrid): LatticeFrame = of(grid.number)

    /** What the border between [first] and [second], two different numbers, says. */
    fun relation(first: Int, second: Int): Relation {
        require(first >= 1 && second >= 1 && first != second) { "two different numbers above zero" }
        return when {
            second % first == 0 -> Relation.DIVIDES
            first % second == 0 -> Relation.DIVIDED
            else -> Relation.NEITHER
        }
    }
}
