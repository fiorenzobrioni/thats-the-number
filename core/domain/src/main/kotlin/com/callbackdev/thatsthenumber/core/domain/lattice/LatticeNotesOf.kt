package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.LatticeState

/**
 * The notes in a grid's cells (PLANNING.md §4.11; Open 88), by the player or by the app. The app's are
 * no help: they write down what anyone would, reading the numbers on the grid and the borders.
 */
object LatticeNotesOf {
    /** The notes each cell shows, when [who] writes them. */
    fun shown(state: LatticeState, who: LatticeNotes): List<Set<Int>> = when (who) {
        LatticeNotes.HAND -> state.notes
        LatticeNotes.APP -> app(state)
    }

    /** The app's: what the numbers and the borders leave each open cell, less what the player struck. */
    fun app(state: LatticeState): List<Set<Int>> = left(state).mapIndexed { cell, left -> left - state.strikes[cell] }

    /** What the numbers on the grid and the borders leave each open cell, the struck among them. */
    fun left(state: LatticeState): List<Set<Int>> {
        val reasoner = Reasoner(state.grid, state.numbers)
        return state.numbers.indices.map(reasoner::left)
    }
}
