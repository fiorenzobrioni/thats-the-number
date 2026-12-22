package com.callbackdev.thatsthenumber.feature.lattice

import androidx.compose.runtime.Immutable
import com.callbackdev.thatsthenumber.core.domain.game.LatticeLesson
import com.callbackdev.thatsthenumber.core.domain.game.LatticeLinesDue
import com.callbackdev.thatsthenumber.core.domain.game.Lessons
import com.callbackdev.thatsthenumber.core.domain.lattice.Clashes
import com.callbackdev.thatsthenumber.core.domain.lattice.KeyShape
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeFrame
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeNotesOf
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeSpot
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattices
import com.callbackdev.thatsthenumber.core.model.Clash
import com.callbackdev.thatsthenumber.core.model.LatticeHint
import com.callbackdev.thatsthenumber.core.model.LatticeLine
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.LatticeReason
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Relation

/** One of a cell's four neighbours, in the order its borders are read (PLANNING.md §7.28). */
enum class Side { RIGHT, BELOW, LEFT, ABOVE }

/** What a cell's border on a [side] says, seen from the cell: it [Relation.DIVIDES] its neighbour, or is divided. */
data class SideUi(val side: Side, val says: Relation)

/**
 * A cell as it is drawn and read (PLANNING.md §7.2, §7.28).
 *
 * @property number what it holds; null while it is open.
 * @property notes the divisors noted in it, whoever writes them; none in a cell with a number.
 * @property inLine on the row or the column of the cell chosen.
 * @property same it holds the number of the cell chosen, itself not among them.
 * @property marked its number clashes, or the help or a check found it wrong.
 * @property named one of the cells the help names (Open 103).
 */
@Immutable
data class LatticeCellUi(
    val cell: Int,
    val row: Int,
    val column: Int,
    val number: Int?,
    val given: Boolean,
    val notes: Set<Int>,
    val sides: List<SideUi>,
    val chosen: Boolean = false,
    val inLine: Boolean = false,
    val same: Boolean = false,
    val marked: Boolean = false,
    val named: Boolean = false,
)

/**
 * A border between two cells, the one on its left or above it [first].
 *
 * @property across the two stand side by side; else one over the other.
 * @property says what the grid asks of the two.
 * @property respected both are filled, and stand as it says.
 * @property clashing both are filled, and do not.
 */
@Immutable
data class BorderUi(
    val first: Int,
    val across: Boolean,
    val says: Relation,
    val respected: Boolean,
    val clashing: Boolean,
)

/** A key: a [divisor], and how many of it are still to place. */
@Immutable
data class LatticeKeyUi(val divisor: Int, val left: Int)

/** What the line over the grid says. */
sealed interface LatticeFill {
    data class Open(val cells: Int) : LatticeFill

    /** No cell is open and the grid is not solved: something clashes (Open 104). */
    data object Full : LatticeFill
}

/** What is said under the board, in the rule's place (PLANNING.md §7.28). */
sealed interface LatticeSaying {
    /** What a touch is answered with until the next one, over whatever else there is to say. */
    sealed interface Answer : LatticeSaying

    /** A number, or a clearing, with no cell chosen. */
    data object ChooseFirst : Answer

    data object Given : Answer

    /** A note in a cell that holds a number. */
    data object ClearFirst : Answer

    data object NothingToUndo : Answer

    data object AlreadyEmpty : Answer

    /** One of the app's notes struck where it has none. */
    data class NoSuchNote(val divisor: Int) : Answer

    /** The check found nothing wrong. */
    data object RightSoFar : Answer

    /** [number] twice in a line. */
    data class Twice(val line: LatticeLine, val number: Int) : LatticeSaying

    /** The sign says that [divisor] divides [multiple], and it does not. */
    data class Sign(val divisor: Int, val multiple: Int) : LatticeSaying

    /** No sign, and [divisor] divides [multiple]. */
    data class NoSign(val divisor: Int, val multiple: Int) : LatticeSaying

    /** The help: [divisor] goes in the cell chosen, [told] by itself once [after] is seen. */
    data class Help(val divisor: Int, val told: LatticeReason.Telling, val after: LatticeReason.Leading?) :
        LatticeSaying

    /** The help or the check: [count] numbers are not the solution's. */
    data class Wrong(val count: Int) : LatticeSaying
}

/** What the last touch did, for the page to move, to sound and to tell once: [id] tells two alike apart. */
data class LatticeMoment(val id: Int, val what: What) {
    sealed interface What {
        /** A cell chosen; [stepped] to by a keyboard's arrow, with no finger on it to be told by its label. */
        data class Chosen(val cell: Int, val stepped: Boolean = false) : What

        /** A number set; [clash] the first it brought, if any. */
        data class Set(val cell: Int, val divisor: Int, val clash: LatticeSaying?) : What

        /** A cell's number, or its notes, taken away. */
        data class Cleared(val cell: Int) : What

        /** A note written, taken away, struck or brought back. */
        data class Noted(val cell: Int) : What

        /** The page answered in words ([LatticeUiState.line]) and nothing was played: [refused], or the check's yes. */
        data class Answered(val refused: Boolean) : What

        /** The help, or a check that found something, spoke. */
        data object Helped : What

        data class Undone(val move: LatticeMove) : What

        data object StartedAgain : What
    }
}

/**
 * The grid's whole page from one game (PLANNING.md §7.28): the cells as they are drawn and read, their
 * borders, the keys in the number's shape, the line over the grid and the one under it, what the last
 * touch did, and whether starting again is asked about; once solved, the milestones it reached and the
 * grid that comes [next], null with every one solved.
 *
 * @property due the first lines a grid opened now has still to say (§4.17), and [lesson] the one its
 *   moment asks for, in the rule's place: none while the line has something to say.
 */
@Immutable
data class LatticeUiState(
    val game: LatticeState,
    val practice: Boolean,
    val chosen: Int?,
    val notesOn: Boolean,
    val cells: List<LatticeCellUi>,
    val borders: List<BorderUi>,
    val keys: List<List<LatticeKeyUi>>,
    val fill: LatticeFill?,
    val line: LatticeSaying?,
    val moment: LatticeMoment?,
    val asking: Boolean,
    val milestones: List<Milestone> = emptyList(),
    val next: LatticeSpot? = null,
    val due: LatticeLinesDue = LatticeLinesDue.NONE,
    val lesson: LatticeLesson? = null,
) {
    val number: Int get() = game.grid.number
    val level: Level get() = game.grid.level
    val solved: Boolean get() = game.status.finished

    /** Solved, and not a practice: only a counted grid is shared (PLANNING.md §7.29). */
    val shareable: Boolean get() = solved && !practice
    val hasMoves: Boolean get() = game.moves.isNotEmpty()
    val side: Int get() = frame.side
    val divisors: List<Int> get() = frame.divisors

    /** The help has told a number and its cell is chosen: a second touch sets it. */
    val helpSpoken: Boolean get() = line is LatticeSaying.Help

    private val frame: LatticeFrame get() = Lattices.of(game.grid)

    companion object {
        /**
         * @param writer who writes the notes shown (`lattice_notes`, §5).
         * @param answer what the last touch was answered with, over the help's line and a clash's.
         */
        fun of(
            game: LatticeState,
            practice: Boolean = false,
            chosen: Int? = null,
            notesOn: Boolean = false,
            writer: LatticeNotes = LatticeNotes.HAND,
            answer: LatticeSaying.Answer? = null,
            moment: LatticeMoment? = null,
            asking: Boolean = false,
            milestones: List<Milestone> = emptyList(),
            next: LatticeSpot? = null,
            due: LatticeLinesDue = LatticeLinesDue.NONE,
        ): LatticeUiState {
            val frame = Lattices.of(game.grid)
            val clashes = Clashes.of(game)
            // A grid solved is seen whole: nothing on it is chosen any more.
            val at = chosen.takeIf { !game.status.finished }
            val line = if (game.status.finished) {
                null
            } else {
                answer ?: hintSaid(game.hint, at) ?: clashSaid(game, clashes)
            }
            return LatticeUiState(
                game = game,
                practice = practice,
                chosen = at,
                notesOn = notesOn,
                cells = cellsOf(game, frame, clashes, at, writer),
                borders = bordersOf(game, frame, clashes),
                keys = KeyShape.of(game.grid.number).rows.map { row -> row.map { LatticeKeyUi(it, game.toPlace(it)) } },
                fill = when {
                    game.status.finished -> null
                    game.toFill == 0 -> LatticeFill.Full
                    else -> LatticeFill.Open(game.toFill)
                },
                line = line,
                moment = moment,
                asking = asking,
                milestones = milestones,
                next = next.takeIf { game.status.finished },
                due = due,
                lesson = if (line == null && !asking) Lessons.lattice(game, at, notesOn, due) else null,
            )
        }

        private fun cellsOf(
            game: LatticeState,
            frame: LatticeFrame,
            clashes: List<Clash>,
            chosen: Int?,
            writer: LatticeNotes,
        ): List<LatticeCellUi> {
            val notes = LatticeNotesOf.shown(game, writer)
            val hint = game.hint
            val marked = clashes.flatMap { it.cells }.toSet() + (hint as? LatticeHint.Wrong)?.cells.orEmpty()
            val named = ((hint as? LatticeHint.Next)?.after as? LatticeReason.Group)?.cells.orEmpty()
            val inLine = chosen?.let { frame.mates[it] }.orEmpty()
            val same = chosen?.let { game.numbers[it] }?.takeIf { it != 0 }
            val sides = sidesOf(game, frame)
            return frame.cells.map { cell ->
                val number = game.numbers[cell].takeIf { it != 0 }
                LatticeCellUi(
                    cell = cell,
                    row = frame.row(cell),
                    column = frame.column(cell),
                    number = number,
                    given = cell in game.grid.given,
                    notes = if (number == null) notes[cell] else emptySet(),
                    sides = sides[cell],
                    chosen = cell == chosen,
                    inLine = cell in inLine,
                    same = number != null && number == same && cell != chosen,
                    marked = cell in marked,
                    named = cell in named,
                )
            }
        }

        private fun sidesOf(game: LatticeState, frame: LatticeFrame): List<List<SideUi>> {
            val sides = frame.cells.map { mutableListOf<SideUi>() }
            frame.borders.zip(frame.relations(game.grid)).forEach { (border, says) ->
                val across = frame.row(border.first) == frame.row(border.second)
                sides[border.first] += SideUi(if (across) Side.RIGHT else Side.BELOW, says)
                sides[border.second] += SideUi(if (across) Side.LEFT else Side.ABOVE, says.turned())
            }
            return sides.map { it.sortedBy(SideUi::side) }
        }

        private fun bordersOf(game: LatticeState, frame: LatticeFrame, clashes: List<Clash>): List<BorderUi> {
            val clashing = clashes.filter { it !is Clash.Twice }.map { it.cells }.toSet()
            return frame.borders.zip(frame.relations(game.grid)).map { (border, says) ->
                val (first, second) = border
                val a = game.numbers[first]
                val b = game.numbers[second]
                BorderUi(
                    first = first,
                    across = frame.row(first) == frame.row(second),
                    says = says,
                    // Two alike clash in their line, and are no answer to their border's.
                    respected = a != 0 && b != 0 && a != b && Lattices.relation(a, b) == says,
                    clashing = setOf(first, second) in clashing,
                )
            }
        }

        /**
         * What the help shows, in words. Its "here" is the cell chosen: with another one chosen since, the
         * number is not said, and the help asked again says it and chooses its cell back.
         */
        private fun hintSaid(hint: LatticeHint?, chosen: Int?): LatticeSaying? = when (hint) {
            is LatticeHint.Next ->
                LatticeSaying.Help(hint.divisor, hint.told, hint.after).takeIf { hint.cell == chosen }

            is LatticeHint.Wrong -> LatticeSaying.Wrong(hint.cells.size)

            null -> null
        }

        /**
         * Of several clashes the one said (Open 90): the last number set's before the others', and a row's
         * or a column's before a border's.
         */
        private fun clashSaid(game: LatticeState, clashes: List<Clash>): LatticeSaying? {
            val last = game.moves.lastOrNull()?.cell
            val clash = clashes.firstOrNull { last in it.cells } ?: clashes.firstOrNull()
            return clash?.let { said(it, game.numbers) }
        }

        /** The clash of the number just set in [cell], any that stands with it: it was not there before. */
        internal fun clashAt(cell: Int, game: LatticeState): LatticeSaying? =
            Clashes.of(game).firstOrNull { cell in it.cells }?.let { said(it, game.numbers) }

        private fun said(clash: Clash, numbers: List<Int>): LatticeSaying = when (clash) {
            is Clash.Twice -> LatticeSaying.Twice(clash.line, clash.divisor)
            is Clash.Sign -> LatticeSaying.Sign(numbers[clash.divisor], numbers[clash.multiple])
            is Clash.NoSign -> LatticeSaying.NoSign(numbers[clash.divisor], numbers[clash.multiple])
        }
    }
}

/** What the same border says from its other side. */
private fun Relation.turned(): Relation = when (this) {
    Relation.DIVIDES -> Relation.DIVIDED
    Relation.DIVIDED -> Relation.DIVIDES
    Relation.NEITHER -> Relation.NEITHER
}
