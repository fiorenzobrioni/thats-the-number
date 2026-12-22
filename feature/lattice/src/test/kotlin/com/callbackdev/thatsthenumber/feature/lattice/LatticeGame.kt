package com.callbackdev.thatsthenumber.feature.lattice

import com.callbackdev.thatsthenumber.core.domain.lattice.Clashes
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeGrids
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeNotesOf
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticePlay
import com.callbackdev.thatsthenumber.core.model.Clash
import com.callbackdev.thatsthenumber.core.model.LatticeHint
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Level

/** The ladder's grids played by the real engine, for the page's tests. */
internal object LatticeGame {
    fun grid(number: Int = 12, level: Level = Level.INTERMEDIATE, place: Int = 6): LatticeState =
        Lattice.start(LatticeGrids.at(number, level, place))

    /** One that asks for no given number, as most do; and one that has some. */
    fun withGiven(): LatticeState = grid(36, Level.ADVANCED, 6)

    fun LatticeState.play(move: LatticeMove): LatticeState = (Lattice.play(this, move) as LatticePlay.Moved).state

    fun LatticeState.put(cell: Int, divisor: Int): LatticeState = play(LatticeMove.Put(cell, divisor))

    fun LatticeState.open(): List<Int> = numbers.indices.filter { numbers[it] == 0 }

    /** [count] open cells filled with their own numbers, in reading order. */
    fun LatticeState.filled(count: Int): LatticeState =
        open().take(count).fold(this) { state, cell -> state.put(cell, grid.solution[cell]) }

    /** Every open cell filled but one. */
    fun LatticeState.almost(): LatticeState = filled(open().size - 1)

    fun LatticeState.solved(): LatticeState = filled(open().size)

    /** A cell and a number that, set there, make a first clash of kind [T] and no clash of another kind. */
    inline fun <reified T : Clash> LatticeState.clashing(): Pair<Int, Int> = open().flatMap { cell ->
        numbers().map { cell to it }
    }.first { (cell, divisor) ->
        val clashes = Clashes.of(put(cell, divisor))
        clashes.isNotEmpty() && clashes.all { it is T }
    }

    /** A number set that is wrong and clashes with nothing yet. */
    fun LatticeState.quietlyWrong(): LatticeState = open().firstNotNullOf { cell ->
        numbers().filter { it != grid.solution[cell] }.map { put(cell, it) }.firstOrNull { Clashes.of(it).isEmpty() }
    }

    fun LatticeState.numbers(): List<Int> = grid.solution.distinct().sorted()

    /** Notes by hand in the first [cells] open cells: what the app would write there. */
    fun LatticeState.noted(cells: Int): LatticeState {
        val app = LatticeNotesOf.app(this)
        return open().take(cells).fold(this) { state, cell ->
            app[cell].fold(state) { noting, divisor -> noting.play(LatticeMove.Note(cell, divisor)) }
        }
    }

    /** The first grid of [number], played by the help alone, whose help asks for what [found] looks for. */
    fun helped(number: Int, level: Level, found: (LatticeState) -> Boolean): LatticeState {
        for (grid in LatticeGrids.all(number, level)) {
            var state = Lattice.start(grid)
            while (!state.status.finished) {
                val told = Lattice.help(state)
                if (found(told)) return told
                val hint = told.hint as LatticeHint.Next
                state = told.put(hint.cell, hint.divisor)
            }
        }
        error("no grid of $number asks for it")
    }
}
