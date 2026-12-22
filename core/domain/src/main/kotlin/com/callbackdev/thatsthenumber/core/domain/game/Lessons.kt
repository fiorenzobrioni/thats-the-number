package com.callbackdev.thatsthenumber.core.domain.game

import com.callbackdev.thatsthenumber.core.domain.lattice.Lattices
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddleLevel
import com.callbackdev.thatsthenumber.core.domain.target.Solver
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Relation
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideState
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

/** A rule of Slide's said in a first game of its kind (PLANNING.md §4.17, §7.21), two for each rule. */
enum class SlideLesson {
    /** The classic and Make the 256, before the first push: how the tiles are pushed. */
    PUSH,

    /** Then, until two tiles have met: equal ones make their sum, and a new one enters. */
    JOIN,

    /** A Problem, before the first push: the next tile, and where it would enter. */
    ENTERS,

    /** Then: one push more than the fewest, and undo as often as one likes. */
    MOVES,

    /** Quotients, before the first push: what vanishes, and what a divisor leaves. */
    PAIR,

    /** Then: what stays side by side, and that only an empty board counts. */
    APART,
}

/** A rule of the Lattice's said in a first grid (PLANNING.md §4.17, §7.21). */
enum class LatticeLesson {
    /** Nothing set and no cell chosen: a cell, then a number, each once a row and a column. */
    CELL,

    /** Nothing set, a cell chosen: what a sign looks at, and where to start. */
    SIGN,

    /** A first grid with a border that has no sign: neither of the two divides the other. */
    SILENT,

    /** Numbers set: what the help does, and that a mistake costs nothing. */
    HELP,

    /** While Notes is on: what a note is. */
    NOTE,
}

/**
 * Which of the Lattice's lessons a phone has still to say (PLANNING.md §4.17), from the numbers it has
 * a grid solved of.
 *
 * @property first no grid is solved yet.
 * @property silent none is of a number with two divisors that neither divides the other: on 8, a
 *   chain, every border has its sign, so the silent one is still to be met.
 */
data class LatticeLinesDue(val first: Boolean, val silent: Boolean) {
    companion object {
        /** Nothing left to say: a practice, or a phone past them. */
        val NONE = LatticeLinesDue(first = false, silent = false)

        fun of(solved: Set<Int>): LatticeLinesDue = LatticeLinesDue(
            first = solved.isEmpty(),
            silent = solved.all { number ->
                Lattices.of(number).divisors.zipWithNext().all { (smaller, larger) -> larger % smaller == 0 }
            },
        )
    }
}

/**
 * Which lessons a moment asks for (PLANNING.md §4.17): one, or at the guided game's win two, the
 * last said last. A pure function of the game and of what the page holds, so a game taken up shows
 * its moment's line at rest, and nothing is stored. A game over says none: its end card says how.
 *
 * Slide's and the Lattice's are said only in a first game of their kind, which the data tells; and a
 * line that answers a move goes before them, which is the page's.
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

    /** The lesson of a first game of [game]'s kind; none once the classic's or the day's tiles have met. */
    fun slide(game: SlideState): SlideLesson? {
        if (game.status.finished) return null
        val begun = game.moves > 0
        return when (game.setup.mode) {
            SlideMode.CLASSIC, SlideMode.DAY -> when {
                !begun -> SlideLesson.PUSH

                // Every join adds the tile it makes to the score: none yet, no two have met.
                game.score == 0 -> SlideLesson.JOIN

                else -> null
            }

            SlideMode.PROBLEM -> if (begun) SlideLesson.MOVES else SlideLesson.ENTERS

            SlideMode.QUOTIENTS -> if (begun) SlideLesson.APART else SlideLesson.PAIR
        }
    }

    /**
     * The Lattice's lesson at [game], with [chosen] (a cell chosen, or none) and Notes on or not
     * ([notesOn]), of those still [due]. The silent border's comes first on its grid for a player who
     * has solved a grid of 8, and after the first number for one who has solved none.
     */
    fun lattice(game: LatticeState, chosen: Int?, notesOn: Boolean, due: LatticeLinesDue): LatticeLesson? {
        if (game.status.finished) return null
        val set = game.numbers.indices.count { game.numbers[it] != 0 && it !in game.grid.given }
        val silent = due.silent && Relation.NEITHER in Lattices.of(game.grid).relations(game.grid)
        return when {
            !due.first -> LatticeLesson.SILENT.takeIf { silent && set == 0 }
            notesOn -> LatticeLesson.NOTE
            set == 0 -> if (chosen == null) LatticeLesson.CELL else LatticeLesson.SIGN
            silent && set <= SILENT_UP_TO -> LatticeLesson.SILENT
            else -> LatticeLesson.HELP
        }
    }

    /** Up to how many numbers set a first grid says what a border with no sign means. */
    private const val SILENT_UP_TO = 3

    /** Whether one step from the table as it stands makes the target. */
    private fun oneStepAway(game: TargetState): Boolean = game.table.size >= 2 &&
        Solver.reaches(game.table, game.puzzle.target, 1, Target.rules(game.setup).operations)
}
