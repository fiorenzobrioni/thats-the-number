package com.callbackdev.thatsthenumber.feature.slide

import androidx.compose.runtime.Immutable
import com.callbackdev.thatsthenumber.core.designsystem.page.WhatNext
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.facts.primeFactors
import com.callbackdev.thatsthenumber.core.domain.game.Lessons
import com.callbackdev.thatsthenumber.core.domain.game.SlideLesson
import com.callbackdev.thatsthenumber.core.domain.slide.Entered
import com.callbackdev.thatsthenumber.core.domain.slide.Join
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.QuotientsBoard
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideProblem
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.SlideStatus

/**
 * Slide's page (PLANNING.md §7.25), whole and immutable, for the four modes: what is drawn, what the
 * line says and what the last touch did. Made by [of] from the engine's state alone, so a test draws
 * any moment of a game without a database.
 *
 * @property cells the sixteen, in reading order: what TalkBack reads of the board.
 * @property tiles the tiles on it, each followed by what it is, and [leaving] the ones the last push
 *   took away; of these [made] and [entered] have just come.
 * @property entries where a Problem's next tile would enter, a label a cell.
 * @property moment what the last touch did, moved, said and felt once; null on a game taken up.
 * @property note a milestone reached in the middle of the game, said in the line's place.
 * @property milestones every milestone this page's pushes reached, for the end card.
 * @property end what the end card says, once the game is over (§7.26).
 * @property levels the levels the day's segments offer; none for a game of no level or of no day.
 * @property teaching a first game of its kind, which says its rules as they happen (§4.17), and
 *   [lesson] the one its moment asks for, in the rule's place: none while anything answers a push there.
 */
@Immutable
data class SlideUiState(
    val game: SlideState,
    val practice: Boolean,
    val counts: SlideCounts,
    val cells: List<CellUi>,
    val tiles: List<TileUi>,
    val leaving: List<TileUi>,
    val made: Set<Int>,
    val entered: Int?,
    val entries: List<EntryUi>,
    val line: SlideLine?,
    val moment: SlideMoment?,
    val note: Milestone?,
    val milestones: List<Milestone>,
    val levels: List<Level>,
    val asking: Boolean,
    val end: SlideEnd? = null,
    val teaching: Boolean = false,
    val lesson: SlideLesson? = null,
) {
    val mode: SlideMode get() = game.setup.mode
    val level: Level? get() = game.setup.level
    val status: SlideStatus get() = game.status
    val finished: Boolean get() = status.finished

    /** The day's number, #n; null for the classic and a free one. */
    val number: Int? get() = game.setup.date?.let(Dailies::number)

    /** Whether there is a push to take back. */
    val hasMoves: Boolean get() = game.moves > 0

    /** "Share the result": a counted game over, never a practice, nor the classic (Open 74). */
    val shareable: Boolean get() = finished && !practice && mode != SlideMode.CLASSIC

    companion object {
        /** The page of [game]; [dayToPlay] is the day's nearest level still to play once this one is over. */
        fun of(
            game: SlideState,
            pieces: Pieces = Pieces.of(game.board),
            practice: Boolean = false,
            moment: SlideMoment? = null,
            note: Milestone? = null,
            milestones: List<Milestone> = emptyList(),
            levels: List<Level> = if (game.setup.level != null &&
                game.setup.date != null
            ) {
                Level.entries
            } else {
                emptyList()
            },
            asking: Boolean = false,
            dayToPlay: Level? = null,
            teaching: Boolean = false,
        ): SlideUiState {
            val line = SlideLine.of(game, moment)
            val entering = Slide.entering(game)
            val next = game.next
            return SlideUiState(
                game = game,
                practice = practice,
                counts = SlideCounts.of(game),
                cells = game.board.cells.mapIndexed { cell, value ->
                    CellUi(cell, value, entering.filterValues { it == cell }.keys.sortedBy { it.ordinal }, next)
                },
                tiles = pieces.standing.map(TileUi::of),
                leaving = pieces.leaving.map(TileUi::of),
                made = pieces.made,
                entered = pieces.entered,
                entries = if (next == null) {
                    emptyList()
                } else {
                    entering.entries.groupBy({ it.value }, { it.key }).map { (cell, pushes) ->
                        EntryUi(cell, pushes.sortedBy { it.ordinal }, next, empty = game.board[cell] == 0)
                    }
                },
                line = line,
                moment = moment,
                note = note.takeUnless { game.status.finished },
                milestones = milestones,
                levels = levels,
                asking = asking && !game.status.finished,
                end = SlideEnd.of(game, dayToPlay),
                teaching = teaching,
                lesson = if (teaching && line == null && note == null && !asking) Lessons.slide(game) else null,
            )
        }
    }
}

/**
 * What counts, over the board (PLANNING.md §7.25), each mode its own.
 */
@Immutable
sealed interface SlideCounts {
    data class Classic(val score: Int, val highest: Int) : SlideCounts

    data class Day(val moves: Int, val highest: Int) : SlideCounts

    /**
     * A Problem's panel: the [goal], the [moves] of the [allowed] and the [fewest]; the tiles to come,
     * [played] of them already on the board, the [next] one marked; null once the game is over.
     */
    data class Problem(
        val goal: Int,
        val moves: Int,
        val allowed: Int,
        val fewest: Int,
        val queue: List<TileUi>,
        val next: Int?,
    ) : SlideCounts {
        val played: Int get() = moves
    }

    data class Quotients(val tiles: Int, val moves: Int, val fewest: Int) : SlideCounts

    companion object {
        fun of(game: SlideState): SlideCounts = when (val puzzle = game.setup.puzzle) {
            is SlideProblem -> Problem(
                goal = puzzle.goal,
                moves = game.moves,
                allowed = puzzle.allowed,
                fewest = puzzle.fewest,
                queue = puzzle.queue.mapIndexed { place, value -> TileUi(place, 0, value, toneOf(value)) },
                next = game.moves.takeIf { !game.status.finished && it < puzzle.queue.size },
            )

            is QuotientsBoard -> Quotients(game.board.tiles, game.moves, puzzle.fewest)

            else -> if (game.setup.mode == SlideMode.DAY) {
                Day(game.moves, game.top)
            } else {
                Classic(game.score, game.top)
            }
        }
    }
}

/** A cell as it is read: its tile or none, and the pushes that would bring [next], a Problem's next tile, here. */
@Immutable
data class CellUi(val cell: Int, val value: Int, val pushes: List<Push>, val next: Int?)

/** A tile: what it is ([id], its key across pushes), where it stands, its number, and its tone's step (§7.2). */
@Immutable
data class TileUi(val id: Int, val cell: Int, val value: Int, val tone: Int) {
    companion object {
        fun of(piece: Piece) = TileUi(piece.id, piece.cell, piece.value, toneOf(piece.value))
    }
}

/** Where a Problem's next tile, of [value], would enter: after any of [pushes], on a cell [empty] or not. */
@Immutable
data class EntryUi(val cell: Int, val pushes: List<Push>, val value: Int, val empty: Boolean)

/**
 * A tile's tone, a step from the lightest (PLANNING.md §7.2): by how many primes multiply to make it,
 * so a power of two climbs a step at a time and in Quotients a divisor is lighter than its multiple.
 * A 1, which no prime makes, is as light as a prime.
 */
internal fun toneOf(value: Int): Int = (primeFactors(value.toLong()).size - 1).coerceAtLeast(0)

/** What the line says in the rule's place (PLANNING.md §7.25). */
@Immutable
sealed interface SlideLine {
    /** A Problem's moves are spent, and no [goal]. */
    data class Spent(val goal: Int) : SlideLine

    /** A Problem or a board that no push changes, still under way. */
    data object Stuck : SlideLine

    /** A Quotients board that can no longer be emptied, said at the push that made it so (Open 76). */
    data object Hopeless : SlideLine

    /** A power past 2048, greeted at the push that made it. */
    data class Summit(val value: Int) : SlideLine

    companion object {
        /** The summit: past it, a tile is greeted by the line and is no milestone. */
        private const val SUMMIT = 2048

        /** The line of [game], after [moment]: the board's own state, but the summit, which is said as it is passed. */
        fun of(game: SlideState, moment: SlideMoment? = null): SlideLine? {
            if (game.status.finished) return null
            val puzzle = game.setup.puzzle
            val passed = (moment?.what as? SlideMoment.Moved)?.top
            return when {
                puzzle is SlideProblem && Slide.spent(game) -> Spent(puzzle.goal)
                game.setup.mode.leveled && Slide.blocked(game) -> Stuck
                game.setup.mode == SlideMode.QUOTIENTS && justHopeless(game) -> Hopeless
                passed != null && passed > SUMMIT -> Summit(passed)
                else -> null
            }
        }

        /** Whether the last push made the board hopeless: the push before it, it was not. */
        private fun justHopeless(game: SlideState): Boolean =
            Slide.hopeless(game) && (game.moves == 0 || !Slide.hopeless(Slide.undo(game)))
    }
}

/**
 * What the last touch did, moved, felt, heard and told to TalkBack once (PLANNING.md §7.25): [id]
 * tells it from the one before, so the same push that moves nothing, twice, nudges twice.
 */
@Immutable
data class SlideMoment(val id: Int, val what: What) {
    sealed interface What

    /**
     * A push that changed the board: what met, what entered, and the game's highest tile when this
     * push made it ([top], null when it did not rise).
     */
    data class Moved(val push: Push, val joins: List<Join>, val entered: Entered?, val top: Int?) : What {
        /** The highest tile this push made by a join, 0 when every pair vanished; null when nothing met. */
        val highest: Int? get() = joins.maxOfOrNull { it.made }
    }

    /** A push that moves nothing. */
    data class Still(val push: Push) : What

    /** A push asked of a Problem whose moves are spent: refused, the line said again. */
    data class Refused(val push: Push) : What

    /** The last push, [push], taken back. */
    data class Undone(val push: Push) : What

    data object StartedAgain : What
}

/**
 * The end of a game (PLANNING.md §7.26): its [line], in the pavone when [won]; the [number] it ends
 * on, none for a board to empty, and whether its card stands under it ([carded]: the highest tile's,
 * never a Problem's goal, which was given); the fewest [way] when the player's was longer or was
 * asked to be seen; what comes [next].
 */
@Immutable
data class SlideEnd(
    val line: EndLine,
    val won: Boolean,
    val number: Int?,
    val carded: Boolean,
    val way: List<Push>?,
    val next: WhatNext,
) {
    companion object {
        /** The end of [game]; null while it is under way. */
        fun of(game: SlideState, dayToPlay: Level? = null): SlideEnd? {
            if (!game.status.finished) return null
            val setup = game.setup
            val won = game.status == SlideStatus.WON
            val day = setup.date != null
            val drawn = !setup.mode.leveled
            return SlideEnd(
                line = EndLine.of(game),
                won = won,
                number = if (drawn) game.top else (setup.puzzle as? SlideProblem)?.goal,
                carded = drawn,
                way = setup.way?.takeIf { !won || game.moves > it.size },
                next = WhatNext(practice = day, level = dayToPlay.takeIf { day }, another = !day),
            )
        }
    }
}

/** What the end card opens with (PLANNING.md §7.26). */
@Immutable
sealed interface EndLine {
    /** Make the 256, made. */
    data class Made(val moves: Int) : EndLine

    /** Make the 256, blocked before it. */
    data class Blocked(val moves: Int) : EndLine

    /** The classic, which is never won or lost. */
    data object Over : EndLine

    /** A Problem in its fewest. */
    data object Perfect : EndLine

    /** A Problem in the push more. */
    data class Solved(val moves: Int, val fewest: Int) : EndLine

    /** A board emptied in its fewest. */
    data object Empty : EndLine

    data class Emptied(val moves: Int, val fewest: Int) : EndLine

    /** A Problem's or a board's way, seen, or shown to who left a free one: it follows, in [moves]. */
    data class TheWay(val moves: Int) : EndLine

    companion object {
        fun of(game: SlideState): EndLine {
            val won = game.status == SlideStatus.WON
            val fewest = game.setup.fewest
            return when {
                game.setup.mode == SlideMode.CLASSIC -> Over

                fewest == null -> if (won) Made(game.moves) else Blocked(game.moves)

                !won -> TheWay(fewest)

                game.setup.mode == SlideMode.PROBLEM -> if (game.moves <=
                    fewest
                ) {
                    Perfect
                } else {
                    Solved(game.moves, fewest)
                }

                else -> if (game.moves <= fewest) Empty else Emptied(game.moves, fewest)
            }
        }
    }
}
