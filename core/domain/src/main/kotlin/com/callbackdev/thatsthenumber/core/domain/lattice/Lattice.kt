package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.model.LatticeGrid
import com.callbackdev.thatsthenumber.core.model.LatticeHint
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeRefusal
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.LatticeStatus

/** The answer to a move. */
sealed interface LatticePlay {
    data class Moved(val state: LatticeState) : LatticePlay

    /** No move: nothing is played, and nothing is kept. */
    data class Refused(val refusal: LatticeRefusal) : LatticePlay
}

/**
 * The Lattice (PLANNING.md §4.11): an immutable state, and functions from a state and a move to the
 * next. Nothing here remembers anything: a game is saved as its grid, its moves and its helps, and taken
 * up by playing them anew.
 *
 * A grid is under way until it is full with no clash, and then it is its solution, since there is only
 * one: solved at that move. It is never lost, and there is no clock.
 */
object Lattice {
    /**
     * A grid not yet played, its given numbers in their cells.
     *
     * @throws IllegalArgumentException for one that does not hold each divisor once in every row and
     *   every column.
     */
    fun start(grid: LatticeGrid): LatticeState {
        require(Lattices.of(grid).holds(grid)) { "each divisor of ${grid.number} once a row and once a column" }
        val nothing = List(grid.cells) { emptySet<Int>() }
        return LatticeState(
            grid = grid,
            numbers = grid.solution.mapIndexed { cell, divisor -> if (cell in grid.given) divisor else 0 },
            notes = nothing,
            strikes = nothing,
        )
    }

    /**
     * One move, or why it is none.
     *
     * @throws IllegalArgumentException for a cell off the grid, or a number that does not divide the
     *   grid's: the page cannot touch one.
     */
    fun play(state: LatticeState, move: LatticeMove): LatticePlay {
        val cell = move.cell
        require(cell in state.numbers.indices) { "$move is off a grid of ${state.grid.cells} cells" }
        val refusal = when {
            state.status.finished -> LatticeRefusal.SOLVED
            cell in state.grid.given -> LatticeRefusal.GIVEN
            else -> null
        }
        if (refusal != null) return LatticePlay.Refused(refusal)
        return when (move) {
            is LatticeMove.Put -> put(state, move)

            is LatticeMove.Clear -> when {
                state.numbers[cell] != 0 -> moved(state, move, numbers = state.numbers.with(cell, 0))

                state.notes[cell].isNotEmpty() || state.strikes[cell].isNotEmpty() -> moved(
                    state,
                    move,
                    notes = state.notes.with(cell, emptySet()),
                    strikes = state.strikes.with(cell, emptySet()),
                )

                else -> LatticePlay.Refused(LatticeRefusal.NOTHING_TO_CLEAR)
            }

            is LatticeMove.Note -> {
                requireDivisor(state, move.divisor)
                if (state.numbers[cell] != 0) return LatticePlay.Refused(LatticeRefusal.HOLDS_A_NUMBER)
                moved(state, move, notes = state.notes.with(cell, state.notes[cell].turned(move.divisor)))
            }

            is LatticeMove.Strike -> {
                requireDivisor(state, move.divisor)
                when {
                    state.numbers[cell] != 0 -> LatticePlay.Refused(LatticeRefusal.HOLDS_A_NUMBER)

                    // Crossed out or brought back, it would change nothing the player can see.
                    move.divisor !in LatticeNotesOf.left(state)[cell] ->
                        LatticePlay.Refused(LatticeRefusal.NO_SUCH_NOTE)

                    else -> moved(
                        state,
                        move,
                        strikes = state.strikes.with(cell, state.strikes[cell].turned(move.divisor)),
                    )
                }
            }
        }
    }

    /**
     * The last move taken back, whichever it is, the notes it took away brought back with it; the helps
     * stay counted. Nothing to undo at the start, or once the grid is solved.
     */
    fun undo(state: LatticeState): LatticeState {
        if (state.status.finished || state.moves.isEmpty()) return state
        return resume(state.grid, state.moves.dropLast(1), state.helps)
    }

    /** Every move taken back; the helps stay counted. Nothing to do at the start, or once it is solved. */
    fun startAgain(state: LatticeState): LatticeState {
        if (state.status.finished || state.moves.isEmpty()) return state
        return start(state.grid).copy(helps = state.helps)
    }

    /**
     * The help (PLANNING.md §4.11; Open 90, 94), as the state's `hint`: the numbers that are wrong, when
     * there are any; else the next number that can be told, where it is and why. It plays nothing: a
     * second touch sets the number, a [LatticeMove.Put] like any other.
     *
     * Counted when it tells something new: asked again with nothing played since, it says the same and
     * costs nothing.
     */
    fun help(state: LatticeState): LatticeState {
        require(!state.status.finished) { "a grid solved has no help" }
        if (state.hint != null) return state
        val wrong = wrong(state)
        val hint = if (wrong.isEmpty()) {
            checkNotNull(Reasoner(state.grid, state.numbers).next()) { "the reasoning finishes every grid" }
        } else {
            LatticeHint.Wrong(wrong)
        }
        return state.copy(helps = state.helps + 1, hint = hint)
    }

    /**
     * The check (PLANNING.md §4.11; Open 90, 94): the numbers that are not the solution's, as the state's
     * `hint`, a [LatticeHint.Wrong] counted as a help is; the state as it was when all is right so far.
     */
    fun check(state: LatticeState): LatticeState {
        require(!state.status.finished) { "a grid solved has nothing to check" }
        return if (wrong(state).isEmpty()) state else help(state)
    }

    /** The cells that hold a number that is not the solution's, whether it clashes or not. */
    fun wrong(state: LatticeState): Set<Int> =
        state.numbers.indices.filter { state.numbers[it] != 0 && state.numbers[it] != state.grid.solution[it] }.toSet()

    /**
     * A grid taken up from what was saved: its [moves] played anew in their order, and its [helps].
     *
     * @throws IllegalArgumentException when the moves cannot be a game of [grid]: one that is no move, or
     *   one after the grid was solved.
     */
    fun resume(grid: LatticeGrid, moves: List<LatticeMove>, helps: Int): LatticeState =
        moves.fold(start(grid).copy(helps = helps)) { state, move ->
            when (val play = play(state, move)) {
                is LatticePlay.Moved -> play.state
                is LatticePlay.Refused -> throw IllegalArgumentException("$move is no move: ${play.refusal}")
            }
        }

    private fun put(state: LatticeState, move: LatticeMove.Put): LatticePlay {
        val (cell, divisor) = move
        requireDivisor(state, divisor)
        if (state.numbers[cell] == divisor) return moved(state, move, numbers = state.numbers.with(cell, 0))
        val mates = Lattices.of(state.grid).mates[cell]
        return moved(
            state,
            move,
            numbers = state.numbers.with(cell, divisor),
            notes = state.notes.mapIndexed { at, notes ->
                when (at) {
                    cell -> emptySet()
                    in mates -> notes - divisor
                    else -> notes
                }
            },
        )
    }

    private fun moved(
        state: LatticeState,
        move: LatticeMove,
        numbers: List<Int> = state.numbers,
        notes: List<Set<Int>> = state.notes,
        strikes: List<Set<Int>> = state.strikes,
    ): LatticePlay {
        val solved = numbers.none { it == 0 } && Clashes.of(state.grid, numbers).isEmpty()
        return LatticePlay.Moved(
            state.copy(
                numbers = numbers,
                notes = notes,
                strikes = strikes,
                moves = state.moves + move,
                status = if (solved) LatticeStatus.SOLVED else LatticeStatus.PLAYING,
                hint = null,
            ),
        )
    }

    private fun requireDivisor(state: LatticeState, divisor: Int) {
        require(divisor >= 1 && state.grid.number % divisor == 0) { "$divisor does not divide ${state.grid.number}" }
    }

    private fun <T> List<T>.with(at: Int, value: T): List<T> = toMutableList().also { it[at] = value }

    private fun Set<Int>.turned(divisor: Int): Set<Int> = if (divisor in this) this - divisor else this + divisor
}
