package com.callbackdev.thatsthenumber.core.domain.game

import com.callbackdev.thatsthenumber.core.domain.script.NumberScript
import com.callbackdev.thatsthenumber.core.domain.script.contains
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Mark
import com.callbackdev.thatsthenumber.core.model.Refusal

/** The answer to a row: the game after it, or why it was refused (and the game as it was). */
sealed interface Play {
    /** The row was played: the [state] after it, and the row's [marks]. */
    data class Accepted(val state: GameState, val marks: List<Mark>) : Play

    /** The row was not played, and cost nothing. */
    data class Refused(val refusal: Refusal) : Play
}

/**
 * A game (PLANNING.md §4.3): an immutable state, and a function from a state and a row to the next
 * state. Nothing here remembers anything, so a game is saved as its rows and taken up by playing
 * them anew, and the same rows give the same game on every phone.
 *
 * Won when a row's marks are all right; lost when the attempts end.
 */
object Game {
    /**
     * A game not yet played.
     *
     * @throws IllegalArgumentException when the setup does not agree with itself: the hidden number
     *   is not one its script can write, has another count of tiles, or is outside its family.
     */
    fun start(setup: GameSetup): GameState {
        val tiles = hidden(setup).size
        require(tiles == setup.tiles) { "${setup.hidden} has $tiles tiles, not ${setup.tiles}" }
        val family = setup.family
        require(family == null || setup.hidden in family) { "${setup.hidden} is not in $family" }
        return GameState(setup)
    }

    /**
     * One row played. Refused when the game is over, the row is not full, or it is not well written
     * in the game's script; accepted otherwise, with its marks, and the game is won, lost or goes on.
     *
     * In Factors the tiles are put in ascending order first: two orders of typing are one row.
     *
     * @throws IllegalArgumentException when the row could not have been typed: a tile that is not a
     *   key of the script, or more tiles than the row has places.
     */
    fun play(state: GameState, row: List<Int>): Play {
        val setup = state.setup
        val script = NumberScript.of(setup)
        require(row.size <= setup.tiles) { "a row of ${row.size} tiles in a game of ${setup.tiles}" }
        require(script.keys.containsAll(row)) { "$row has a tile that is not a key of ${setup.script}" }
        if (state.status.finished) return Play.Refused(Refusal.Finished)
        val arranged = script.arrange(row)
        script.check(arranged, setup)?.let { return Play.Refused(it) }
        val next = after(state, arranged)
        return Play.Accepted(next, Feedback.marks(arranged, hidden(setup)))
    }

    /**
     * A game taken up from its saved [rows], played anew in their order: the marks and the status
     * are computed again, never read back.
     *
     * A row is not asked again whether it is well written: it was when it was played, and what was
     * played stays played even if a family or a pool has changed since.
     *
     * @throws IllegalArgumentException when the rows cannot be a game of [setup]: a row of another
     *   length or with a tile that is not a key, a row after the game was over.
     */
    fun resume(setup: GameSetup, rows: List<List<Int>>): GameState {
        val script = NumberScript.of(setup)
        return rows.fold(start(setup)) { state, row ->
            require(!state.status.finished) { "a row after the game was over" }
            require(row.size == setup.tiles) { "a saved row of ${row.size} tiles in a game of ${setup.tiles}" }
            require(script.keys.containsAll(row)) { "$row has a tile that is not a key of ${setup.script}" }
            after(state, script.arrange(row))
        }
    }

    /** The hidden number as a row of its script: what the marks are computed against. */
    fun hidden(setup: GameSetup): List<Int> = NumberScript.of(setup).spell(setup.hidden)

    /** The marks of every row played, in order. */
    fun marks(state: GameState): List<List<Mark>> {
        val hidden = hidden(state.setup)
        return state.rows.map { Feedback.marks(it, hidden) }
    }

    /** Each key's best mark so far, for the keyboard; a key never played has none. */
    fun keys(state: GameState): Map<Int, Mark> = Feedback.keys(state.rows, hidden(state.setup))

    /** The state once a well-written [row] is played after [state]. */
    private fun after(state: GameState, row: List<Int>): GameState {
        val setup = state.setup
        val rows = state.rows + listOf(row)
        val status = when {
            row == hidden(setup) -> GameStatus.WON
            rows.size >= setup.attempts -> GameStatus.LOST
            else -> GameStatus.PLAYING
        }
        return GameState(setup, rows, status)
    }
}
