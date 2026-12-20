package com.callbackdev.thatsthenumber.core.domain.game

import com.callbackdev.thatsthenumber.core.domain.riddle.RiddleLevel
import com.callbackdev.thatsthenumber.core.domain.target.Solver
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.TargetState

/**
 * A rule said as a game meets it (PLANNING.md §4.17, §7.21): the guided game's, in Target, and the
 * first Riddle's. Its sentence is the page's (§7.21); which one a moment asks for is decided here.
 */
enum class Lesson {
    /** Before the first step, nothing chosen: the target, and what two numbers and an operation make. */
    GOAL,

    /** Before the first step, a number chosen: an operation, then a second number. */
    OPERATION,

    /** After a step, the target one step away: the two became one, each number used once. */
    STEP,

    /** After a refusal, until the next touch: a step refused costs nothing. */
    REFUSED,

    /** After a step from which no single step reaches the target: undo, and the help. */
    FAR,

    /** At the win, a number left on the table: not every number was needed. */
    UNUSED,

    /** At the win: that is all there is to it. */
    DONE,

    /** Before the Riddle's first attempt: a number hidden, the clues, higher or lower. */
    RIDDLE_GOAL,

    /** After one attempt missed, on the board: what is ruled out is greyed, a row folds away. */
    DIRECTION,

    /** After one attempt missed, on the keypad: the numbers still possible stand above the keys. */
    RANGE,

    /** After two attempts missed or more: each brings a clue, and all of them leave one number. */
    CLUE,

    /** While "Cross out" is on: a number crossed out is a note, never an attempt. */
    CROSS,
}

/**
 * Which lessons a moment asks for (PLANNING.md §4.17): one, or at the guided game's win two, the
 * last said last. A pure function of the game and of what the page holds, so a game taken up shows
 * its moment's line at rest, and nothing is stored. A game lost says none: its end card says how.
 */
object Lessons {
    /**
     * The guided game's lesson at [game] with [chosen] (a place on the table chosen, or none) and
     * [refused] (the last touch was refused, and nothing touched since).
     */
    fun target(game: TargetState, chosen: Int?, refused: Boolean): List<Lesson> = when {
        game.status == GameStatus.WON -> listOfNotNull(Lesson.UNUSED.takeIf { game.table.size > 1 }, Lesson.DONE)
        game.status.finished -> emptyList()
        refused -> listOf(Lesson.REFUSED)
        game.steps.isEmpty() -> listOf(if (chosen == null) Lesson.GOAL else Lesson.OPERATION)
        oneStepAway(game) -> listOf(Lesson.STEP)
        else -> listOf(Lesson.FAR)
    }

    /** The first Riddle's lesson at [game], with "Cross out" on or not ([crossing]). */
    fun riddle(game: RiddleState, crossing: Boolean): List<Lesson> = when {
        game.status.finished -> emptyList()

        crossing -> listOf(Lesson.CROSS)

        game.attempts.isEmpty() -> listOf(Lesson.RIDDLE_GOAL)

        game.attempts.size == 1 ->
            listOf(if (RiddleLevel.of(game.setup.level).typed) Lesson.RANGE else Lesson.DIRECTION)

        else -> listOf(Lesson.CLUE)
    }

    /** Whether one step from the table as it stands makes the target. */
    private fun oneStepAway(game: TargetState): Boolean = game.table.size >= 2 &&
        Solver.reaches(game.table, game.puzzle.target, 1, Target.rules(game.setup).operations)
}
