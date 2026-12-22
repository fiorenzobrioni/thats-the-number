package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.model.Clash
import com.callbackdev.thatsthenumber.core.model.LatticeGrid
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Relation

/**
 * The numbers that cannot stand together (PLANNING.md §4.11; Open 90): seen at once, since they are
 * there to be seen, and costing nothing.
 */
object Clashes {
    fun of(state: LatticeState): List<Clash> = of(state.grid, state.numbers)

    /**
     * Every clash of [numbers] on [grid] (0 for an open cell): the rows' from the top, the columns' from
     * the left, then the borders'. Two neighbours that hold the same number clash in their line alone:
     * their border's sign would say that a number does not divide itself, and it does.
     */
    fun of(grid: LatticeGrid, numbers: List<Int>): List<Clash> {
        val frame = Lattices.of(grid)
        val twice = frame.lines.flatMap { (line, cells) ->
            cells.filter { numbers[it] != 0 }.groupBy { numbers[it] }.toSortedMap()
                .filterValues { it.size > 1 }
                .map { (divisor, at) -> Clash.Twice(line, divisor, at.toSet()) }
        }
        val borders = frame.borders.zip(frame.relations(grid)).mapNotNull { (border, said) ->
            val (first, second) = border
            val a = numbers[first]
            val b = numbers[second]
            if (a == 0 || b == 0 || a == b) return@mapNotNull null
            val stands = Lattices.relation(a, b)
            when {
                stands == said -> null
                said == Relation.DIVIDES -> Clash.Sign(divisor = first, multiple = second)
                said == Relation.DIVIDED -> Clash.Sign(divisor = second, multiple = first)
                stands == Relation.DIVIDES -> Clash.NoSign(divisor = first, multiple = second)
                else -> Clash.NoSign(divisor = second, multiple = first)
            }
        }
        return twice + borders
    }
}
