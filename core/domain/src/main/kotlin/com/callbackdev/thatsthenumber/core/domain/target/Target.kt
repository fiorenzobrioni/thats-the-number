package com.callbackdev.thatsthenumber.core.domain.target

import com.callbackdev.thatsthenumber.core.model.Equation
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetPuzzle
import com.callbackdev.thatsthenumber.core.model.TargetRefusal
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.TargetStep

/** The answer to a step: the game after it and what the step made, or why it was refused. */
sealed interface TargetPlay {
    data class Accepted(val state: TargetState, val equation: Equation) : TargetPlay

    data class Refused(val refusal: TargetRefusal) : TargetPlay
}

/** What the help says (PLANNING.md §4.2). */
sealed interface TargetHelp {
    /**
     * The first step of a shortest way from the table as it stands: its [equation], and a [step]
     * that plays it, the larger number's place first.
     */
    data class Next(val step: TargetStep, val equation: Equation) : TargetHelp

    /** No way from the table as it stands reaches the target: undo, or start again. */
    data object Unreachable : TargetHelp
}

/**
 * Target (PLANNING.md §4.2): an immutable state, and functions from a state and a move to the next.
 * Nothing here remembers anything: a game is saved as its steps and its helps, and taken up by
 * playing them anew.
 *
 * The table is the numbers in play, in their order: after each step the result stands in the place
 * of the second number touched, and the first leaves. Won the moment a result equals the target.
 * A table of one number that is not the target is a game still under way.
 */
object Target {
    /** The level's rules for [setup]. */
    fun rules(setup: GameSetup): TargetLevel = TargetLevel.of(setup.level)

    /**
     * A game not yet played.
     *
     * @throws IllegalArgumentException when the puzzle is not one of its level's: another count of
     *   numbers, or a target already among them.
     */
    fun start(setup: GameSetup): TargetState {
        val puzzle = setup.puzzle as? TargetPuzzle ?: throw IllegalArgumentException("not a puzzle of Target")
        require(puzzle.numbers.size == rules(setup).count) { "${puzzle.numbers} is not a puzzle of ${setup.level}" }
        require(puzzle.target !in puzzle.numbers) { "the target is not on the table at the start" }
        return TargetState(setup)
    }

    /**
     * One step played. Refused, costing nothing, when the game is over, when the two places are one,
     * when the operation is not the level's, when a subtraction would make zero or a division is not
     * exact; played otherwise, a multiplication or a division by 1 included.
     *
     * @throws IllegalArgumentException for a place that is not on the table: the page cannot touch one.
     */
    fun play(state: TargetState, step: TargetStep): TargetPlay {
        if (state.status.finished) return TargetPlay.Refused(TargetRefusal.Finished)
        require(step.first in state.table.indices && step.second in state.table.indices) {
            "$step is off a table of ${state.table.size}"
        }
        if (step.first == step.second) return TargetPlay.Refused(TargetRefusal.SamePlace)
        if (step.operation !in rules(state.setup).operations) return TargetPlay.Refused(TargetRefusal.NotAtThisLevel)
        val a = state.table[step.first]
        val b = state.table[step.second]
        val equation = equationOf(a, step.operation, b)
            ?: return TargetPlay.Refused(
                if (step.operation == Operation.MINUS) {
                    TargetRefusal.MakesZero
                } else {
                    TargetRefusal.NotWhole(maxOf(a, b), minOf(a, b))
                },
            )
        return TargetPlay.Accepted(after(state, step, equation), equation)
    }

    /** The last step taken away. Nothing to undo at the start, or once the game is over. */
    fun undo(state: TargetState): TargetState {
        if (state.status.finished || state.steps.isEmpty()) return state
        return replay(state.setup, state.steps.dropLast(1), state.helps)
    }

    /** Every step taken away; the helps asked stay counted. Nothing to do once the game is over. */
    fun startAgain(state: TargetState): TargetState {
        if (state.status.finished || state.steps.isEmpty()) return state
        return TargetState(state.setup, helps = state.helps)
    }

    /** The game given up: lost, by the player's own touch, with whatever steps were made. */
    fun giveUp(state: TargetState): TargetState {
        require(!state.status.finished) { "a game over is not given up" }
        return state.copy(status = GameStatus.LOST)
    }

    /**
     * The help (PLANNING.md §4.2): the first step of a shortest way from the table as it stands, or
     * [TargetHelp.Unreachable]. It plays nothing; it is counted, and the game it is asked in is
     * marked as won with help.
     *
     * @return the game with the help counted, and what the help says.
     */
    fun help(state: TargetState): Pair<TargetState, TargetHelp> {
        require(!state.status.finished) { "a game over has no help" }
        val rules = rules(state.setup)
        val way = Solver.shortest(state.table, state.puzzle.target, state.table.size - 1, rules.operations)
        val counted = state.copy(helps = state.helps + 1)
        val first = way?.firstOrNull() ?: return counted to TargetHelp.Unreachable
        val larger = state.table.indexOf(first.larger)
        val smaller = state.table.indices.first { it != larger && state.table[it] == first.smaller }
        return counted to TargetHelp.Next(TargetStep(larger, first.operation, smaller), first)
    }

    /** A shortest way from the puzzle's numbers, what the end card shows; null when none reaches it. */
    fun shortestWay(setup: GameSetup): List<Equation>? {
        val puzzle = setup.puzzle as TargetPuzzle
        val rules = rules(setup)
        return Solver.shortest(puzzle.numbers, puzzle.target, puzzle.numbers.size - 1, rules.operations)
    }

    /**
     * A free game left (PLANNING.md §4.4): ended as lost while under way. Its steps cannot say so,
     * so it is kept as a fact of its own and given back to [resume].
     *
     * @throws IllegalArgumentException for a daily, which is never left; for a game with no step,
     *   which gives way instead and leaves no trace; for a game already over.
     */
    fun leave(state: TargetState): TargetState {
        require(state.setup.mode == GameMode.FREE) { "a daily is never left" }
        require(state.steps.isNotEmpty()) { "a game with no step gives way: it is not left" }
        require(!state.status.finished) { "a game over is not left" }
        return state.copy(status = GameStatus.LOST, left = true)
    }

    /**
     * A game taken up from what was saved: its [steps] played anew in their order, its [helps], and
     * whether it was [givenUp] or [left], the two facts its steps cannot say. A step is not asked
     * again whether the level allows it: it did when it was played.
     *
     * @throws IllegalArgumentException when the steps cannot be a game of [setup]: a place off the
     *   table, the same place twice, a step that would make zero or is not exact, a step after the
     *   game was won; and when a game said to be left could not have been ([leave]).
     */
    fun resume(setup: GameSetup, steps: List<TargetStep>, helps: Int, givenUp: Boolean, left: Boolean): TargetState {
        require(!(givenUp && left)) { "a game is given up or left, not both" }
        val played = replay(setup, steps, helps)
        return when {
            left -> leave(played)
            givenUp -> giveUp(played)
            else -> played
        }
    }

    private fun replay(setup: GameSetup, steps: List<TargetStep>, helps: Int): TargetState =
        steps.fold(start(setup).copy(helps = helps)) { state, step ->
            require(!state.status.finished) { "a step after the game was over" }
            require(step.first in state.table.indices && step.second in state.table.indices) {
                "$step is off the table"
            }
            require(step.first != step.second) { "$step touches one place twice" }
            val equation =
                requireNotNull(equationOf(state.table[step.first], step.operation, state.table[step.second])) {
                    "$step cannot be played on ${state.table}"
                }
            after(state, step, equation)
        }

    private fun after(state: TargetState, step: TargetStep, equation: Equation): TargetState {
        val table = state.table.toMutableList()
        table[step.second] = equation.result
        table.removeAt(step.first)
        val status = if (equation.result == state.puzzle.target) GameStatus.WON else GameStatus.PLAYING
        return state.copy(
            steps = state.steps + step,
            table = table,
            equations = state.equations + equation,
            status = status,
        )
    }
}
