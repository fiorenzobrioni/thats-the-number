package com.callbackdev.thatsthenumber.feature.game.target

import com.callbackdev.thatsthenumber.core.designsystem.page.WhatNext
import com.callbackdev.thatsthenumber.core.domain.facts.primeFactors
import com.callbackdev.thatsthenumber.core.domain.game.Lesson
import com.callbackdev.thatsthenumber.core.domain.game.Lessons
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.Equation
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetRefusal
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.feature.game.Said

/**
 * What the line under the operations says (PLANNING.md §7.3, §7.9), when something happened: a
 * step refused, a touch out of order, the help. "One number left" is the table's to say, not a
 * moment's: [TargetUiState.line] says it whenever no moment speaks.
 */
sealed interface TargetLine {
    /** "That would make zero." */
    data object MakesZero : TargetLine

    /** "[larger] ÷ [smaller] is not a whole number." */
    data class NotWhole(val larger: Int, val smaller: Int) : TargetLine

    /** "Choose a number first.": an operation touched with no number chosen. */
    data object ChooseFirst : TargetLine

    /** "One number left. Undo a step, or start again." */
    data object OneLeft : TargetLine

    /** "Try 25 + 6.": the help's step, which the player plays. */
    data class Help(val equation: Equation) : TargetLine

    /** "From here the target cannot be reached. Undo a step." */
    data object Unreachable : TargetLine

    companion object {
        /** What a refusal says; null for the ones the page cannot send, which say nothing. */
        fun of(refusal: TargetRefusal): TargetLine? = when (refusal) {
            TargetRefusal.MakesZero -> MakesZero
            is TargetRefusal.NotWhole -> NotWhole(refusal.larger, refusal.smaller)
            TargetRefusal.SamePlace, TargetRefusal.NotAtThisLevel, TargetRefusal.Finished -> null
        }
    }
}

/**
 * A number on the table (PLANNING.md §7.3, §7.6): its value, and [key], what it is, which a page
 * follows it by from one place to another: a number of the puzzle is its place among the puzzle's
 * numbers ("n2"), a result the step that made it ("s1"). Every tile of the table takes its key
 * from here, so a number keeps its tile wherever the table moves it.
 */
data class TileUi(val key: String, val value: Int, val chosen: Boolean, val found: Boolean)

/** The end card (PLANNING.md §7.5). */
data class TargetEnd(
    val won: Boolean,
    val left: Boolean,
    val target: Int,
    /** The target's prime factors, under it; empty for a prime, which is its own. */
    val factors: List<Long>,
    val steps: Int,
    val helps: Int,
    /** A shortest way, shown when the game was lost or the player's way was longer; else null. */
    val way: List<Equation>?,
    val next: WhatNext,
)

/**
 * Target's page at one moment (PLANNING.md §7.3, §7.5), drawn from one immutable state: a test
 * draws any moment of a game without a database.
 *
 * @property chosen the place of the number chosen on the table, if one is.
 * @property operation the operation chosen, held until the next number is touched.
 * @property said the moment the line speaks for, if one does; [line] is what it says now.
 * @property practice a day's replay: its line says so, and its end card.
 * @property asking whether the page asks if this free game is to be left (PLANNING.md §7.5).
 * @property dayToPlay the day's nearest level still to play, for the end card; null for a free game.
 * @property game the game itself: what a shared result is made of (PLANNING.md §4.16).
 * @property milestones what this page's moves unlocked, said on the end card (§7.5).
 * @property lessons the guided game's lines (PLANNING.md §4.17, §7.21), said in the rule's place:
 *   the moment's, or at the win two; none in any other game.
 */
data class TargetUiState(
    val game: TargetState,
    val setup: GameSetup,
    val target: Int,
    val tiles: List<TileUi>,
    val operations: List<Operation>,
    val chosen: Int?,
    val operation: Operation?,
    val said: Said<TargetLine>?,
    val equations: List<Equation>,
    val status: GameStatus,
    val left: Boolean,
    val helps: Int,
    val practice: Boolean,
    val asking: Boolean,
    val end: TargetEnd?,
    val milestones: List<Milestone> = emptyList(),
    val lessons: List<Lesson> = emptyList(),
) {
    /**
     * Whether the end card offers to share it: a counted game, a day's or a free one, never a
     * practice nor the guided game.
     */
    val shareable: Boolean get() = finished && !practice && !guided

    /** The guided first game (PLANNING.md §4.17): its lines, its top bar, its end. */
    val guided: Boolean get() = setup.mode == GameMode.GUIDED

    val finished: Boolean get() = status.finished
    val daily: Boolean get() = setup.mode == GameMode.DAILY
    val level: Level get() = setup.level

    /** The line as it reads: the moment's, else "One number left" while the table says so, else nothing. */
    val line: TargetLine?
        get() = said?.line ?: TargetLine.OneLeft.takeIf { !finished && tiles.size == 1 }

    /** Undo and Start again do something: a step is on the line. */
    val hasSteps: Boolean get() = equations.isNotEmpty()

    /** The tile the last step made, the number found: it lifts with the target's panel. */
    val foundKey: String? get() = tiles.firstOrNull { it.found }?.key

    companion object {
        /**
         * The page of [game], with the number [chosen] and the [operation] held, and the moment
         * [said]. A place off the table (a choice kept from before an undo) chooses nothing.
         * [refused] is the guided game's: the last touch was a step refused, and nothing was touched
         * since (PLANNING.md §4.17).
         */
        fun of(
            game: TargetState,
            chosen: Int? = null,
            operation: Operation? = null,
            said: Said<TargetLine>? = null,
            practice: Boolean = false,
            asking: Boolean = false,
            dayToPlay: Level? = null,
            milestones: List<Milestone> = emptyList(),
            refused: Boolean = false,
        ): TargetUiState {
            val finished = game.status.finished
            val place = chosen?.takeIf { !finished && it in game.table.indices }
            val won = game.status == GameStatus.WON
            val keys = keysOf(game)
            val made = if (won) keys.getOrNull(madeAt(game)) else null
            return TargetUiState(
                game = game,
                setup = game.setup,
                target = game.puzzle.target,
                tiles = game.table.mapIndexed { index, value ->
                    TileUi(keys[index], value, chosen = index == place, found = keys[index] == made)
                },
                operations = Target.rules(game.setup).operations,
                chosen = place,
                operation = operation?.takeIf { place != null },
                said = said?.takeIf { !finished },
                equations = game.equations,
                status = game.status,
                left = game.left,
                helps = game.helps,
                practice = practice,
                asking = asking && !finished,
                end = if (finished) endOf(game, practice, dayToPlay) else null,
                milestones = if (finished) milestones else emptyList(),
                lessons = if (game.setup.mode == GameMode.GUIDED) {
                    Lessons.target(game, place, refused && !finished)
                } else {
                    emptyList()
                },
            )
        }

        /**
         * Each number's key, by what it is: the puzzle's numbers by their places, a result by the
         * step that made it. Played again from the steps, as the table was made.
         */
        internal fun keysOf(game: TargetState): List<String> {
            val keys = game.puzzle.numbers.indices.map { "n$it" }.toMutableList()
            game.steps.forEachIndexed { index, step ->
                keys[step.second] = "s$index"
                keys.removeAt(step.first)
            }
            return keys
        }

        /** Where the last step's result stands on the table. */
        private fun madeAt(game: TargetState): Int {
            val last = game.steps.last()
            return if (last.first < last.second) last.second - 1 else last.second
        }

        private fun endOf(game: TargetState, practice: Boolean, dayToPlay: Level?): TargetEnd {
            val won = game.status == GameStatus.WON
            val shortest = Target.shortestWay(game.setup)
            val factors = primeFactors(game.puzzle.target.toLong())
            return TargetEnd(
                won = won,
                left = game.left,
                target = game.puzzle.target,
                factors = factors.takeIf { it.size > 1 }.orEmpty(),
                steps = game.steps.size,
                helps = game.helps,
                way = shortest?.takeIf { !won || game.steps.size > it.size },
                next = WhatNext(
                    practice = game.setup.mode == GameMode.DAILY,
                    level = dayToPlay.takeIf { game.setup.mode == GameMode.DAILY },
                    another = game.setup.mode == GameMode.FREE,
                    startPlaying = game.setup.mode == GameMode.GUIDED,
                ),
            )
        }
    }
}
