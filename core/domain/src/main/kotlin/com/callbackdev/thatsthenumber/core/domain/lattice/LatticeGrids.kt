package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.model.LatticeGrid
import com.callbackdev.thatsthenumber.core.model.Level

/**
 * The Lattice's frozen files (PLANNING.md §6.5): `lattice/<number>.txt` in `:core:domain`'s resources,
 * written by `tools/make_lattice.py`, a line a grid: its level, its solution (a digit a cell, the
 * divisor's place among the number's) and its given cells, or `-` with none. Read whole at the first ask
 * and kept; the first ask is the caller's to make off the main thread.
 */
object LatticeGrids {
    private val read: Map<Int, Lazy<Map<Level, List<LatticeGrid>>>> =
        LatticeLadder.NUMBERS.associateWith { number -> lazy { load(number) } }

    /** Every grid of [number] at [level], in the ladder's order; none at a level it has not. */
    fun all(number: Int, level: Level): List<LatticeGrid> =
        requireNotNull(read[number]) { "$number is not on the ladder" }.value[level].orEmpty()

    /** The grid at [place] among [number]'s of [level], from 0. */
    fun at(number: Int, level: Level, place: Int): LatticeGrid {
        val grids = all(number, level)
        require(place in grids.indices) { "$number has no grid ${place + 1} at $level" }
        return grids[place]
    }

    /** The lines of [number]'s file as written, for the tests that pin them. */
    fun lines(number: Int): List<String> {
        val path = "/lattice/$number.txt"
        val stream = checkNotNull(LatticeGrids::class.java.getResourceAsStream(path)) {
            "$path is not in the resources"
        }
        return stream.bufferedReader(Charsets.US_ASCII).use { reader -> reader.readLines().filter { it.isNotBlank() } }
    }

    private fun load(number: Int): Map<Level, List<LatticeGrid>> {
        val byLevel = lines(number).map { it.split(' ') }.groupBy { it.first() }
        return LatticeLadder.levels(number).associateWith { level ->
            byLevel["${level.ordinal + 1}"].orEmpty().mapIndexed { place, fields ->
                try {
                    parse(number, level, place, fields)
                } catch (e: IllegalArgumentException) {
                    throw IllegalStateException("$number at $level, grid ${place + 1}: ${e.message}", e)
                }
            }
        }
    }

    private fun parse(number: Int, level: Level, place: Int, fields: List<String>): LatticeGrid {
        require(fields.size >= 3) { "a grid has its level, its solution and its given cells" }
        val divisors = Lattices.of(number).divisors
        return LatticeGrid(
            number = number,
            level = level,
            place = place,
            solution = fields[1].map { digit ->
                requireNotNull(divisors.getOrNull(digit - '0')) { "'$digit' is no divisor's place" }
            },
            given = if (fields.drop(2) == listOf("-")) emptySet() else fields.drop(2).map { it.toInt() }.toSet(),
        )
    }
}
