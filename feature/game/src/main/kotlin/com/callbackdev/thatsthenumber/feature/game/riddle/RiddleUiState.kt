package com.callbackdev.thatsthenumber.feature.game.riddle

import com.callbackdev.thatsthenumber.core.designsystem.page.WhatNext
import com.callbackdev.thatsthenumber.core.domain.facts.primeFactors
import com.callbackdev.thatsthenumber.core.domain.game.Lesson
import com.callbackdev.thatsthenumber.core.domain.game.Lessons
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.model.Clue
import com.callbackdev.thatsthenumber.core.model.Direction
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.RiddleRefusal
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.feature.game.Said

/** What the line says when an attempt is refused (PLANNING.md §7.4, §7.9). */
sealed interface RiddleLine {
    /** "You know it is above 37.": a number at or under the highest found too low. */
    data class Above(val bound: Int) : RiddleLine

    /** "You know it is below 50.": a number at or over the lowest found too high. */
    data class Below(val bound: Int) : RiddleLine

    /** "You tried 40 already." */
    data class Tried(val number: Int) : RiddleLine

    companion object {
        /**
         * What a refusal of [number] says; null for the ones the page cannot send (a number out of
         * the range, which neither the board nor the keypad can give; a game over), which say nothing.
         */
        fun of(refusal: RiddleRefusal, number: Int): RiddleLine? = when (refusal) {
            is RiddleRefusal.RuledOut -> when (refusal.direction) {
                Direction.HIGHER -> Above(refusal.bound)
                Direction.LOWER -> Below(refusal.bound)
            }

            RiddleRefusal.Tried -> Tried(number)

            RiddleRefusal.OutOfRange, RiddleRefusal.Finished -> null
        }
    }
}

/** What a number on the board is (PLANNING.md §7.2). */
enum class CellLook {
    /** Still possible, as far as the directions say. */
    OPEN,

    /** Tried and missed: the ink blue, with its arrow. */
    TRIED,

    /** Outside what the directions leave. */
    RULED_OUT,

    /** Crossed out by the player's hand: the page's alone, never stored. */
    CROSSED,

    /** The number found. */
    FOUND,
}

/** A number on the board, and the direction it was told when it was tried. */
data class CellUi(val number: Int, val look: CellLook, val direction: Direction? = null)

/**
 * A row of ten on the board (PLANNING.md §7.4), from [first]; [folded] when the directions rule
 * out every number in it: it folds away after the attempt that did.
 */
data class RowUi(val first: Int, val cells: List<CellUi>, val folded: Boolean)

/** An attempt, and where the number is from it; null for the number found. */
data class AttemptUi(val number: Int, val direction: Direction?)

/** The end card (PLANNING.md §7.5). */
data class RiddleEnd(
    val won: Boolean,
    val left: Boolean,
    val number: Int,
    /** The number's prime factors, under it; empty for a prime, or for 1, which are their own. */
    val factors: List<Long>,
    val attempts: Int,
    /** The clues that were shown when the number was found. */
    val clues: Int,
    val next: WhatNext,
)

/**
 * The Riddle's page at one moment (PLANNING.md §7.4, §7.5), drawn from one immutable state: a test
 * draws any moment of a game without a database.
 *
 * @property rows the board, in rows of ten; empty at the level where a number is typed.
 * @property typed the digits typed on the keypad, at the level where a number is typed; else null.
 * @property crossOut whether a touch on the board crosses a number out instead of playing it.
 * @property said the refusal the line speaks for, if one does, with the number refused in its places.
 * @property bounds what the directions leave: "Between 551 and 999".
 * @property game the game itself: what a shared result is made of (PLANNING.md §4.16).
 * @property milestones what this page's moves unlocked, said on the end card (§7.5).
 * @property teaching the player's first Riddle, which says its rules as it meets them (PLANNING.md
 *   §4.17, §7.21); [lessons] the moment's, in the rule's place.
 */
data class RiddleUiState(
    val game: RiddleState,
    val setup: GameSetup,
    val range: IntRange,
    val attemptsTotal: Int,
    val attempts: List<AttemptUi>,
    val clues: List<Clue>,
    val cluesTotal: Int,
    val bounds: IntRange,
    val rows: List<RowUi>,
    val typed: String?,
    val crossOut: Boolean,
    val said: Said<RiddleLine>?,
    val status: GameStatus,
    val practice: Boolean,
    val asking: Boolean,
    val end: RiddleEnd?,
    val milestones: List<Milestone> = emptyList(),
    val teaching: Boolean = false,
    val lessons: List<Lesson> = emptyList(),
) {
    /** Whether the end card offers to share it: a counted game, a day's or a free one, never a practice. */
    val shareable: Boolean get() = finished && !practice

    val finished: Boolean get() = status.finished
    val daily: Boolean get() = setup.mode == GameMode.DAILY
    val level: Level get() = setup.level

    /** The level where a number is typed on the keypad, not touched on a board. */
    val keypad: Boolean get() = typed != null

    val attemptsLeft: Int get() = attemptsTotal - attempts.size

    /** A clue is still to come at the next attempt missed: its place is drawn, dashed. */
    val clueToCome: Boolean get() = !finished && clues.size < cluesTotal

    /** Try does something: three digits are typed. */
    val canTry: Boolean get() = typed?.length == DIGITS

    /** The number found, once it is. */
    val found: Int? get() = attempts.lastOrNull()?.takeIf { it.direction == null }?.number

    companion object {
        /** The digits of a number typed at the level that types one: 100 to 999. */
        const val DIGITS = 3

        /**
         * The page of [game], with the digits [typed] (kept only at the level that types), the
         * numbers [crossed] out by hand, the toggle [crossOut], and the refusal [said].
         */
        fun of(
            game: RiddleState,
            typed: String = "",
            crossOut: Boolean = false,
            crossed: Set<Int> = emptySet(),
            said: Said<RiddleLine>? = null,
            practice: Boolean = false,
            asking: Boolean = false,
            dayToPlay: Level? = null,
            milestones: List<Milestone> = emptyList(),
            teaching: Boolean = false,
        ): RiddleUiState {
            val rules = Riddle.rules(game.setup)
            val finished = game.status.finished
            val crossing = crossOut && !finished && !rules.typed
            val puzzle = game.puzzle
            val attempts = game.attempts.map { AttemptUi(it, Riddle.direction(puzzle, it)) }
            val bounds = Riddle.bounds(game)
            return RiddleUiState(
                game = game,
                setup = game.setup,
                range = rules.range,
                attemptsTotal = rules.attempts,
                attempts = attempts,
                clues = puzzle.clues.take(Riddle.cluesShown(game)),
                cluesTotal = puzzle.clues.size,
                bounds = bounds,
                rows = if (rules.typed) emptyList() else rowsOf(rules.range, attempts, bounds, crossed),
                typed = if (rules.typed) typed.takeIf { !finished }.orEmpty() else null,
                crossOut = crossing,
                said = said?.takeIf { !finished },
                status = game.status,
                practice = practice,
                asking = asking && !finished,
                end = if (finished) endOf(game, practice, dayToPlay) else null,
                milestones = if (finished) milestones else emptyList(),
                teaching = teaching,
                lessons = if (teaching) Lessons.riddle(game, crossing) else emptyList(),
            )
        }

        private fun rowsOf(
            range: IntRange,
            attempts: List<AttemptUi>,
            bounds: IntRange,
            crossed: Set<Int>,
        ): List<RowUi> {
            val tried = attempts.associate { it.number to it.direction }
            return range.chunked(ROW).map { numbers ->
                val cells = numbers.map { number ->
                    when {
                        number in tried && tried[number] == null -> CellUi(number, CellLook.FOUND)
                        number in tried -> CellUi(number, CellLook.TRIED, tried[number])
                        number !in bounds -> CellUi(number, CellLook.RULED_OUT)
                        number in crossed -> CellUi(number, CellLook.CROSSED)
                        else -> CellUi(number, CellLook.OPEN)
                    }
                }
                RowUi(numbers.first(), cells, folded = numbers.none { it in bounds })
            }
        }

        private fun endOf(game: RiddleState, practice: Boolean, dayToPlay: Level?): RiddleEnd {
            val won = game.status == GameStatus.WON
            val rules = Riddle.rules(game.setup)
            val number = game.puzzle.number
            val factors = primeFactors(number.toLong())
            val daily = game.setup.mode == GameMode.DAILY
            return RiddleEnd(
                won = won,
                left = game.left,
                number = number,
                factors = factors.takeIf { it.size > 1 }.orEmpty(),
                attempts = game.attempts.size,
                // The clues shown when the last attempt was made: the start's, one a miss before it.
                clues = minOf(game.puzzle.clues.size, rules.atStart + game.attempts.size - 1),
                next = WhatNext(practice = daily, level = dayToPlay.takeIf { daily }, another = !daily),
            )
        }

        /** A row of the board. */
        private const val ROW = 10
    }
}
