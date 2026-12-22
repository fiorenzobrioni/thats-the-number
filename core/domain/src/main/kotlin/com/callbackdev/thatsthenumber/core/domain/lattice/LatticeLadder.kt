package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.model.Level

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

    private fun rung(number: Int): Map<Level, Int> = requireNotNull(RUNGS[number]) { "$number is not on the ladder" }

    /** The small grids have few that are different (PLANNING.md §4.11, measured). */
    private const val FEW = 10
    private const val MANY = 50

    private fun everyLevel(): Map<Level, Int> = Level.entries.associateWith { MANY }
}
