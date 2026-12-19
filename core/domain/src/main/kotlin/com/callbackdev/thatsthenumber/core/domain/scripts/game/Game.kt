package com.callbackdev.thatsthenumber.core.domain.scripts.game

import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumberScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.contains
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.scripts.GameSetup
import com.callbackdev.thatsthenumber.core.model.scripts.GameState
import com.callbackdev.thatsthenumber.core.model.scripts.Mark
import com.callbackdev.thatsthenumber.core.model.scripts.Refusal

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
 * Won when a row's marks are all right; lost when the attempts end, or, for a free number, when it
 * is left.
 */
object Game {
    /**
     * A game not yet played.
     *
     * @throws IllegalArgumentException when the setup does not agree with itself: the hidden number
     *   is not one its script can write at the game's level, has another count of tiles, or is
     *   outside its family.
     */
    fun start(setup: GameSetup): GameState {
        val hidden = hidden(setup)
        val tiles = hidden.size
        require(tiles == setup.tiles) { "${setup.hidden} has $tiles tiles, not ${setup.tiles}" }
        require(NumberScript.of(setup).allows(hidden, setup)) { "${setup.hidden} is not a row of its level" }
        val family = setup.family
        require(family == null || setup.hidden in family) { "${setup.hidden} is not in $family" }
        return GameState(setup)
    }

    /**
     * One row played. Refused when the game is over, the row is not full, or it is not well written
     * in the game's script, and in Hard when it does not use the clues found (PLANNING.md §4.4): the
     * script's own refusal is said first. Accepted otherwise, with its marks, and the game is won,
     * lost or goes on.
     *
     * In Factors the tiles are put in ascending order first: two orders of typing are one row.
     *
     * @throws IllegalArgumentException when the row could not have been typed: a tile that is not a
     *   key of the script at the game's level, more tiles than the row has places, or a row of
     *   Factors' advanced level that could not stay below its bound.
     */
    fun play(state: GameState, row: List<Int>): Play {
        val setup = state.setup
        val script = NumberScript.of(setup)
        require(row.size <= setup.tiles) { "a row of ${row.size} tiles in a game of ${setup.tiles}" }
        require(script.keys.containsAll(row)) { "$row has a tile that is not a key of ${setup.script}" }
        if (state.status.finished) return Play.Refused(Refusal.Finished)
        val arranged = script.arrange(row)
        require(script.allows(arranged, setup)) { "$row could not have been typed at ${setup.level}" }
        script.check(arranged, setup)?.let { return Play.Refused(it) }
        if (setup.hard) Hard.check(arranged, state.rows, hidden(setup))?.let { return Play.Refused(it) }
        val next = after(state, arranged)
        return Play.Accepted(next, Feedback.marks(arranged, hidden(setup)))
    }

    /**
     * A free number left (PLANNING.md §4.3, §4.14): the game under way ends as lost, whatever
     * attempts are left. It is the one fact its rows cannot say, so it is kept as its status and
     * given back to [resume].
     *
     * @throws IllegalArgumentException for a daily, which is never left; for a game with no row,
     *   which gives way instead and leaves no trace; for a game already over.
     */
    fun leave(state: GameState): GameState {
        require(state.setup.mode == GameMode.FREE) { "a daily is never left" }
        require(state.rows.isNotEmpty()) { "a game with no row gives way: it is not left" }
        require(!state.status.finished) { "a game over is not left" }
        return state.copy(status = GameStatus.LOST)
    }

    /**
     * A game taken up from its saved [rows], played anew in their order: the marks and the status
     * are computed again, never read back. A game that was [left] is left again once its rows are
     * played.
     *
     * A row is not asked again whether it is well written, nor in Hard whether it used the clues:
     * it was when it was played, and what was played stays played even if a family or a pool has
     * changed since.
     *
     * @throws IllegalArgumentException when the rows cannot be a game of [setup]: a row of another
     *   length or with a tile that is not a key, a row after the game was over; and when a game said
     *   to be left could not have been ([leave]): a daily, no row, rows that already ended it.
     */
    fun resume(setup: GameSetup, rows: List<List<Int>>, left: Boolean = false): GameState {
        val script = NumberScript.of(setup)
        val played = rows.fold(start(setup)) { state, row ->
            require(!state.status.finished) { "a row after the game was over" }
            require(row.size == setup.tiles) { "a saved row of ${row.size} tiles in a game of ${setup.tiles}" }
            require(script.keys.containsAll(row)) { "$row has a tile that is not a key of ${setup.script}" }
            after(state, script.arrange(row))
        }
        return if (left) leave(played) else played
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
