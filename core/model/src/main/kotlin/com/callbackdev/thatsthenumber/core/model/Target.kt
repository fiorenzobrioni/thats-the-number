package com.callbackdev.thatsthenumber.core.model

/**
 * One of the four operations (PLANNING.md §4.2), in the order the search tries them. A subtraction
 * and a division take the larger number first. Saved as its own sign, never its name here.
 */
enum class Operation {
    PLUS,
    MINUS,
    TIMES,
    DIVIDED,
}

/**
 * Target's puzzle (PLANNING.md §4.2): the [numbers], in the order they are shown, and the [target]
 * to reach with them.
 */
data class TargetPuzzle(val numbers: List<Int>, val target: Int) : Puzzle {
    init {
        require(numbers.size >= 2) { "a step needs two numbers" }
        require(numbers.all { it >= 1 }) { "every number is above zero" }
        require(target >= 1) { "a target is above zero" }
    }
}

/**
 * A step as the player makes it (PLANNING.md §4.2): two places on the table as it stands, counted
 * from 0, and an [operation]. The result stands in the place of [second], and [first] leaves.
 * Which of the two numbers comes first in a subtraction or a division is the larger's, whichever
 * was touched first.
 */
data class TargetStep(val first: Int, val operation: Operation, val second: Int)

/**
 * What a step made, written as the end card and the line of steps write it (PLANNING.md §4.2):
 * the [larger] number first, the [smaller], and the [result]. "7 × 8 = 56" is (8, TIMES, 7, 56).
 */
data class Equation(val larger: Int, val operation: Operation, val smaller: Int, val result: Int) {
    init {
        require(smaller in 1..larger) { "an equation writes its larger number first, both above zero" }
        require(result >= 1) { "a result is above zero" }
    }
}

/**
 * A game of Target at one moment (PLANNING.md §4.2, §4.4).
 *
 * @property steps the steps on the line, in order: undo takes the last away, start again all.
 * @property table the numbers in play, in their order, after the steps.
 * @property equations what each step made, one for each of [steps].
 * @property helps how many times the help was asked: a game won with help is marked.
 */
data class TargetState(
    override val setup: GameSetup,
    val steps: List<TargetStep> = emptyList(),
    val table: List<Int> = (setup.puzzle as? TargetPuzzle)?.numbers.orEmpty(),
    val equations: List<Equation> = emptyList(),
    val helps: Int = 0,
    override val status: GameStatus = GameStatus.PLAYING,
    override val left: Boolean = false,
) : GameState {
    init {
        require(setup.kind == GameKind.TARGET) { "a game of Target" }
        require(equations.size == steps.size) { "an equation for each step" }
        require(table.size == puzzle.numbers.size - steps.size) { "each step takes a number off the table" }
        require(helps >= 0) { "helps are counted from none" }
        require(!left || status == GameStatus.LOST) { "a game left is lost" }
    }

    val puzzle: TargetPuzzle get() = setup.puzzle as TargetPuzzle

    override val moves: Int get() = steps.size

    /** Given up by the player (PLANNING.md §4.2): lost, and not left. */
    val givenUp: Boolean get() = status == GameStatus.LOST && !left
}

/** Why a step was not played (PLANNING.md §4.2). A refused step costs nothing. */
sealed interface TargetRefusal {
    /** The two places are one. The page cannot send it; the engine refuses it all the same. */
    data object SamePlace : TargetRefusal

    /** The operation is not the level's: a division at the base level. The page has no such key. */
    data object NotAtThisLevel : TargetRefusal

    /** A subtraction of two equal numbers: "That would make zero." */
    data object MakesZero : TargetRefusal

    /** A division that is not exact: "[larger] ÷ [smaller] is not a whole number." */
    data class NotWhole(val larger: Int, val smaller: Int) : TargetRefusal

    /** The game is over: it takes nothing more. */
    data object Finished : TargetRefusal
}
