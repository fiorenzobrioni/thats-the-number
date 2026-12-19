package com.callbackdev.thatsthenumber.core.domain.riddle

import com.callbackdev.thatsthenumber.core.model.Direction
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.RiddlePuzzle
import com.callbackdev.thatsthenumber.core.model.RiddleRefusal
import com.callbackdev.thatsthenumber.core.model.RiddleState

/** The answer to an attempt: the game after it, and the direction when it was missed; or why it was refused. */
sealed interface RiddlePlay {
    /** Played: the [state] after it, and where the number is from it, null when it was the number. */
    data class Accepted(val state: RiddleState, val direction: Direction?) : RiddlePlay

    data class Refused(val refusal: RiddleRefusal) : RiddlePlay
}

/**
 * The Riddle (PLANNING.md §4.3): an immutable state, and functions from a state and an attempt to
 * the next. A game is saved as its attempts and taken up by playing them anew.
 *
 * An attempt equal to the hidden number wins; one missed is told [Direction.HIGHER] or
 * [Direction.LOWER] and brings a new clue; with the attempts spent the game is lost.
 */
object Riddle {
    fun rules(setup: GameSetup): RiddleLevel = RiddleLevel.of(setup.level)

    /**
     * A game not yet played.
     *
     * @throws IllegalArgumentException when the hidden number is outside its level's range, or a
     *   clue is not true of it.
     */
    fun start(setup: GameSetup): RiddleState {
        val puzzle = setup.puzzle as? RiddlePuzzle ?: throw IllegalArgumentException("not a riddle")
        require(puzzle.number in rules(setup).range) { "${puzzle.number} is outside ${rules(setup).range}" }
        require(puzzle.clues.all { Clues.holds(it, puzzle.number) }) { "a clue of ${puzzle.number} is not true of it" }
        return RiddleState(setup)
    }

    /**
     * One attempt. Refused, costing nothing, when the game is over, when [x] is outside the range,
     * when it was tried already, and when the directions already rule it out; played otherwise.
     */
    fun play(state: RiddleState, x: Int): RiddlePlay {
        if (state.status.finished) return RiddlePlay.Refused(RiddleRefusal.Finished)
        if (x !in rules(state.setup).range) return RiddlePlay.Refused(RiddleRefusal.OutOfRange)
        if (x in state.attempts) return RiddlePlay.Refused(RiddleRefusal.Tried)
        ruledOut(state, x)?.let { return RiddlePlay.Refused(it) }
        val next = after(state, x)
        return RiddlePlay.Accepted(next, direction(state.puzzle, x))
    }

    /** Where the hidden number is from [x]: null when [x] is it. */
    fun direction(puzzle: RiddlePuzzle, x: Int): Direction? = when {
        puzzle.number > x -> Direction.HIGHER
        puzzle.number < x -> Direction.LOWER
        else -> null
    }

    /**
     * What the directions leave (PLANNING.md §4.3): from one above the highest attempt found too
     * low to one below the lowest found too high, within the range. The page greys what is outside
     * it, folds a row of ten wholly outside, and says it on the keypad ("Between 551 and 999").
     */
    fun bounds(state: RiddleState): IntRange {
        val range = rules(state.setup).range
        var low = range.first
        var high = range.last
        for (x in state.attempts) {
            when (direction(state.puzzle, x)) {
                Direction.HIGHER -> low = maxOf(low, x + 1)
                Direction.LOWER -> high = minOf(high, x - 1)
                null -> Unit
            }
        }
        return low..high
    }

    /** How many clues are shown: the start's and one for each attempt missed; all of them once the game is over. */
    fun cluesShown(state: RiddleState): Int {
        val clues = state.puzzle.clues.size
        if (state.status.finished) return clues
        val missed = state.attempts.size
        return minOf(clues, rules(state.setup).atStart + missed)
    }

    /** The attempts still to play. */
    fun attemptsLeft(state: RiddleState): Int = rules(state.setup).attempts - state.attempts.size

    /**
     * A free game left (PLANNING.md §4.4): ended as lost while under way.
     *
     * @throws IllegalArgumentException for a daily, for a game with no attempt, for a game over.
     */
    fun leave(state: RiddleState): RiddleState {
        require(state.setup.mode == GameMode.FREE) { "a daily is never left" }
        require(state.attempts.isNotEmpty()) { "a game with no attempt gives way: it is not left" }
        require(!state.status.finished) { "a game over is not left" }
        return state.copy(status = GameStatus.LOST, left = true)
    }

    /**
     * A game taken up from its saved [attempts], played anew in their order, and left again when it
     * was [left]. An attempt is not asked again whether it was in range or ruled out: it was not
     * when it was played.
     *
     * @throws IllegalArgumentException when the attempts cannot be a game of [setup]: one tried
     *   twice, one after the game was over; and when a game said to be left could not have been.
     */
    fun resume(setup: GameSetup, attempts: List<Int>, left: Boolean): RiddleState {
        val played = attempts.fold(start(setup)) { state, x ->
            require(!state.status.finished) { "an attempt after the game was over" }
            require(x !in state.attempts) { "$x tried twice" }
            after(state, x)
        }
        return if (left) leave(played) else played
    }

    private fun ruledOut(state: RiddleState, x: Int): RiddleRefusal.RuledOut? {
        val bounds = bounds(state)
        return when {
            x < bounds.first -> RiddleRefusal.RuledOut(bounds.first - 1, Direction.HIGHER)
            x > bounds.last -> RiddleRefusal.RuledOut(bounds.last + 1, Direction.LOWER)
            else -> null
        }
    }

    private fun after(state: RiddleState, x: Int): RiddleState {
        val attempts = state.attempts + x
        val status = when {
            x == state.puzzle.number -> GameStatus.WON
            attempts.size >= rules(state.setup).attempts -> GameStatus.LOST
            else -> GameStatus.PLAYING
        }
        return state.copy(attempts = attempts, status = status)
    }
}
