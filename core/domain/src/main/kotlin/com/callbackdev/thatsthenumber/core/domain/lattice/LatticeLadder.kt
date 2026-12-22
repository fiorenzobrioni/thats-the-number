package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.model.Level

/** Where a grid stands on the ladder: its [number], its [level], its [place] from 0 among the grids there. */
data class LatticeSpot(val number: Int, val level: Level, val place: Int)

/**
 * The ladder (PLANNING.md §4.11; Open 91): the Lattice's seven numbers in their order, each at the
 * levels it can have. An order proposed, never a gate: every grid is open from the start.
 */
object LatticeLadder {
    /** The grids of each number at each of its levels, in the ladder's order. */
    private val RUNGS: Map<Int, Map<Level, Int>> = linkedMapOf(
        8 to mapOf(Level.BASE to FEW, Level.INTERMEDIATE to FEW),
        6 to mapOf(Level.BASE to FEW),
        12 to everyLevel(),
        18 to everyLevel(),
        24 to everyLevel(),
        30 to everyLevel(),
        36 to everyLevel(),
    )

    /** The numbers, in the ladder's order. */
    val NUMBERS: List<Int> = RUNGS.keys.toList()

    /** Every grid of the ladder. */
    val GRIDS: Int = RUNGS.values.sumOf { it.values.sum() }

    /** The levels [number] has, the gentlest first. */
    fun levels(number: Int): List<Level> = rung(number).keys.toList()

    /** How many grids [number] has at every level together. */
    fun grids(number: Int): Int = rung(number).values.sum()

    /** How many grids [number] has at [level]: none when it has no such level. */
    fun grids(number: Int, level: Level): Int = rung(number)[level] ?: 0

    /** Whether the ladder has a grid there: a number of its own, at a level it has, among its grids. */
    fun has(number: Int, level: Level, place: Int): Boolean = number in RUNGS && place in 0 until grids(number, level)

    /** [number]'s level for a player who was at [level]: the same where it has it, else its highest (§7.27). */
    fun nearest(number: Int, level: Level): Level = levels(number).let { if (level in it) level else it.last() }

    /**
     * The grid that comes after [from] for a player who has [solved] some (PLANNING.md §7.29): the first
     * not solved after it at its number and level, then from the start there; with none left, its number's
     * next level, then the ladder's next number, at the level nearest to the one played, then its others.
     * Past the ladder's end it goes round, so that a grid left behind is still found; null once every
     * one is solved.
     */
    fun next(from: LatticeSpot, solved: Set<LatticeSpot>): LatticeSpot? {
        require(has(from.number, from.level, from.place)) { "$from is not on the ladder" }
        fun open(number: Int, level: Level, after: Int = -1): LatticeSpot? {
            val places = 0 until grids(number, level)
            return (places.filter { it > after } + places.filter { it <= after })
                .map { LatticeSpot(number, level, it) }
                .firstOrNull { it != from && it !in solved }
        }
        val own = levels(from.number)
        val at = NUMBERS.indexOf(from.number)
        val others = (NUMBERS.drop(at + 1) + NUMBERS.take(at)).asSequence().flatMap { number ->
            val nearest = nearest(number, from.level)
            val above = levels(number).filter { it > nearest }
            val below = levels(number).filter { it < nearest }
            (listOf(nearest) + above + below).map { number to it }
        }
        return open(from.number, from.level, after = from.place)
            ?: own.filter { it > from.level }.firstNotNullOfOrNull { open(from.number, it) }
            ?: others.firstNotNullOfOrNull { (number, level) -> open(number, level) }
            ?: own.filter { it < from.level }.firstNotNullOfOrNull { open(from.number, it) }
    }

    private fun rung(number: Int): Map<Level, Int> = requireNotNull(RUNGS[number]) { "$number is not on the ladder" }

    /** The small grids have few that are different (PLANNING.md §4.11, measured). */
    private const val FEW = 10
    private const val MANY = 50

    private fun everyLevel(): Map<Level, Int> = Level.entries.associateWith { MANY }
}
