package com.callbackdev.thatsthenumber.feature.lattice

import android.content.res.Resources
import android.icu.text.ListFormatter
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.domain.game.LatticeLesson
import com.callbackdev.thatsthenumber.core.domain.game.LatticeLinesDue
import com.callbackdev.thatsthenumber.core.domain.lattice.DivisorNet
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeFrame
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeSpot
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattices
import com.callbackdev.thatsthenumber.core.model.LatticeLine
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeReason
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Relation
import java.util.Locale
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/*
 * The grid's sentences (PLANNING.md §7.28), drawn and read. No number of a lattice is above 36, so each
 * is written as it is.
 */

/** The game's line: "Lattice · 12 · Advanced · Grid 7", a practice "… · practice". */
@Composable
internal fun gameLine(state: LatticeUiState): String = stringResource(
    if (state.practice) R.string.lattice_line_practice else R.string.lattice_line,
    state.number.toString(),
    stringResource(levelName(state.level)),
    state.game.grid.place + 1,
)

internal fun fillText(resources: Resources, fill: LatticeFill): String = when (fill) {
    is LatticeFill.Open -> resources.getQuantityString(R.plurals.lattice_to_fill, fill.cells, fill.cells)
    LatticeFill.Full -> resources.getString(R.string.lattice_full)
}

/**
 * The rule, with the number's own example of a sign: "2 < 12" as it is drawn; [read], "2 divides 12". On
 * a number whose divisors all divide one another (8) no border is without its sign, and none is spoken of.
 */
internal fun ruleText(resources: Resources, number: Int, read: Boolean = false): String {
    val divisors = Lattices.of(number).divisors
    val sign = resources.getString(
        if (read) R.string.lattice_sign_read else R.string.lattice_sign,
        divisors[1],
        number,
    )
    val rule = resources.getString(R.string.lattice_rule, number, sign)
    return if (isChain(number)) rule else "$rule ${resources.getString(R.string.lattice_rule_no_sign)}"
}

/**
 * A first grid's lesson, in the rule's place (PLANNING.md §7.21); [read], the sign's says what each cell
 * is read with, since its tip is for the eye.
 */
internal fun lessonText(resources: Resources, lesson: LatticeLesson, number: Int, read: Boolean = false): String =
    when (lesson) {
        LatticeLesson.CELL -> resources.getString(R.string.lattice_lesson_cell)

        LatticeLesson.SIGN ->
            resources.getString(if (read) R.string.lattice_lesson_sign_read else R.string.lattice_lesson_sign, number)

        LatticeLesson.SILENT -> resources.getString(R.string.lattice_lesson_silent)

        LatticeLesson.HELP -> resources.getString(R.string.lattice_lesson_help)

        LatticeLesson.NOTE -> resources.getString(R.string.lattice_lesson_note)
    }

/** The lessons a grid of [number] may say with those still [due], each at its moment (PLANNING.md §4.17). */
internal fun lessonsOf(number: Int, due: LatticeLinesDue): List<LatticeLesson> {
    val silent = due.silent && !isChain(number)
    return LatticeLesson.entries.filter { if (it == LatticeLesson.SILENT) silent else due.first }
}

/** Whether every two divisors of [number] divide one another, as 8's: no border is without its sign. */
private fun isChain(number: Int): Boolean =
    Lattices.of(number).divisors.zipWithNext().all { (first, second) -> second % first == 0 }

internal fun sayingText(resources: Resources, saying: LatticeSaying): String = when (saying) {
    LatticeSaying.ChooseFirst -> resources.getString(R.string.lattice_choose_first)

    LatticeSaying.Given -> resources.getString(R.string.lattice_given)

    LatticeSaying.ClearFirst -> resources.getString(R.string.lattice_clear_first)

    LatticeSaying.NothingToUndo -> resources.getString(R.string.lattice_nothing_to_undo)

    LatticeSaying.AlreadyEmpty -> resources.getString(R.string.lattice_nothing_to_clear)

    is LatticeSaying.NoSuchNote -> resources.getString(R.string.lattice_no_such_note, saying.divisor)

    LatticeSaying.RightSoFar -> resources.getString(R.string.lattice_right_so_far)

    is LatticeSaying.Twice -> resources.getString(
        when (saying.line) {
            LatticeLine.ROW -> R.string.lattice_clash_row
            LatticeLine.COLUMN -> R.string.lattice_clash_column
        },
        saying.number,
    )

    is LatticeSaying.Sign -> resources.getString(R.string.lattice_clash_sign, saying.divisor, saying.multiple)

    is LatticeSaying.NoSign -> resources.getString(R.string.lattice_clash_no_sign, saying.divisor, saying.multiple)

    is LatticeSaying.Help -> listOfNotNull(
        saying.after?.let { resources.getString(afterText(it)) },
        resources.getString(toldText(saying.told), saying.divisor),
    ).joinToString(" ")

    is LatticeSaying.Wrong -> resources.getQuantityString(R.plurals.lattice_wrong, saying.count, saying.count)
}

@StringRes
private fun toldText(told: LatticeReason.Telling): Int = when (told) {
    LatticeReason.OnlyHereFits -> R.string.lattice_help_fits

    is LatticeReason.OnlyPlace -> when (told.line) {
        LatticeLine.ROW -> R.string.lattice_help_row
        LatticeLine.COLUMN -> R.string.lattice_help_column
    }
}

/** What had to be seen first. The reasoning asks for two cells that share two numbers, or three for three (§4.11). */
@StringRes
private fun afterText(after: LatticeReason.Leading): Int = when (after) {
    LatticeReason.Borders -> R.string.lattice_after_signs

    is LatticeReason.Group -> when (after.line) {
        LatticeLine.ROW ->
            if (after.cells.size == 2) R.string.lattice_after_row_two else R.string.lattice_after_row_three

        LatticeLine.COLUMN ->
            if (after.cells.size == 2) R.string.lattice_after_column_two else R.string.lattice_after_column_three
    }
}

/**
 * Everything the place under the board may say on a grid of [number] at [level], with its longest
 * number, so that it keeps the room of the tallest (PLANNING.md §7.28) and the keys never move under the
 * finger. A grid is finished by its level's steps from wherever it is rightly played, so the help leads
 * by the signs from Intermediate, and by cells that share their numbers on Advanced alone (§4.11).
 */
internal fun sayingsOf(number: Int, level: Level): List<LatticeSaying> {
    val frame = Lattices.of(number)
    val clashes = LatticeLine.entries.map { LatticeSaying.Twice(it, number) } +
        LatticeSaying.Sign(number, number) + LatticeSaying.NoSign(number, number)
    val told = LatticeLine.entries.map(LatticeReason::OnlyPlace) + LatticeReason.OnlyHereFits
    val groups = LatticeLine.entries.flatMap { line ->
        listOf(setOf(0, 1), setOf(0, 1, 2)).map { LatticeReason.Group(line, it) }
    }
    val after = listOf(null) + listOfNotNull(LatticeReason.Borders.takeIf { level >= Level.INTERMEDIATE }) +
        groups.takeIf { level == Level.ADVANCED }.orEmpty()
    return clashes + told.flatMap { by -> after.map { LatticeSaying.Help(number, by, it) } } + listOf(
        LatticeSaying.ChooseFirst,
        LatticeSaying.Given,
        LatticeSaying.ClearFirst,
        LatticeSaying.NothingToUndo,
        LatticeSaying.AlreadyEmpty,
        LatticeSaying.NoSuchNote(number),
        LatticeSaying.RightSoFar,
        LatticeSaying.Wrong(1),
        LatticeSaying.Wrong(frame.cells.count()),
    )
}

/**
 * A cell as TalkBack reads it, with all its borders, since they are the clues: "Row 2, column 3: empty,
 * notes 2 and 4. It divides the one on the right; the one below divides it; with the one on the left,
 * neither divides the other."
 */
internal fun cellRead(resources: Resources, cell: LatticeCellUi): String {
    val sides = cell.sides.joinToString("; ") { resources.getString(sideText(it)) }
    return "${cellHolds(resources, cell)} ${sides.replaceFirstChar { it.titlecase(resources.locale) }}."
}

/** A cell without its borders: "Row 2, column 3: 4.", "Row 2, column 3: empty, notes 2 and 4." */
internal fun cellHolds(resources: Resources, cell: LatticeCellUi): String {
    val number = cell.number?.toString()
    val holds = when {
        number == null -> {
            val empty = resources.getString(R.string.lattice_cell_empty)
            val notes = cell.notes.sorted()
            if (notes.isEmpty()) {
                empty
            } else {
                val list = ListFormatter.getInstance(resources.locale).format(notes.map(Int::toString))
                resources.getQuantityString(R.plurals.lattice_cell_notes, notes.size, empty, list)
            }
        }

        cell.given -> resources.getString(R.string.lattice_cell_given, number)

        else -> number
    }
    val read = when {
        cell.marked -> resources.getString(R.string.lattice_cell_again, holds)
        cell.named -> resources.getString(R.string.lattice_cell_named, holds)
        else -> holds
    }
    return "${resources.getString(R.string.lattice_cell, cell.row + 1, cell.column + 1, read)}."
}

@StringRes
private fun sideText(side: SideUi): Int = when (side.side) {
    Side.RIGHT -> when (side.says) {
        Relation.DIVIDES -> R.string.lattice_right_divides
        Relation.DIVIDED -> R.string.lattice_right_divided
        Relation.NEITHER -> R.string.lattice_right_neither
    }

    Side.BELOW -> when (side.says) {
        Relation.DIVIDES -> R.string.lattice_below_divides
        Relation.DIVIDED -> R.string.lattice_below_divided
        Relation.NEITHER -> R.string.lattice_below_neither
    }

    Side.LEFT -> when (side.says) {
        Relation.DIVIDES -> R.string.lattice_left_divides
        Relation.DIVIDED -> R.string.lattice_left_divided
        Relation.NEITHER -> R.string.lattice_left_neither
    }

    Side.ABOVE -> when (side.says) {
        Relation.DIVIDES -> R.string.lattice_above_divides
        Relation.DIVIDED -> R.string.lattice_above_divided
        Relation.NEITHER -> R.string.lattice_above_neither
    }
}

/** A key as TalkBack reads it: "6, 3 to place", "6, all placed"; while it writes notes, "Note 6". */
internal fun keyRead(resources: Resources, key: LatticeKeyUi, noting: Boolean): String = when {
    noting -> resources.getString(R.string.lattice_key_note, key.divisor)
    key.left == 0 -> resources.getString(R.string.lattice_key_placed, key.divisor)
    else -> resources.getString(R.string.lattice_key, key.divisor, key.left)
}

/**
 * What TalkBack is told of the last touch, sentence by sentence; nothing for a cell touched, whose own
 * label says it; one an arrow came to is read whole, borders too, since they are why it is looked at.
 * A grid solved is told with its end, once that comes (`TellEnd`).
 */
internal fun momentRead(resources: Resources, state: LatticeUiState, what: LatticeMoment.What): List<String> =
    when (what) {
        is LatticeMoment.What.Chosen ->
            if (what.stepped) listOf(cellRead(resources, state.cells[what.cell])) else emptyList()

        is LatticeMoment.What.Set -> listOfNotNull(
            "${putRead(resources, state.game, what.cell, what.divisor)}.",
            what.clash?.let { sayingText(resources, it) },
            state.fill?.takeIf { it == LatticeFill.Full }?.let { "${fillText(resources, it)}." },
        )

        is LatticeMoment.What.Cleared -> listOf(cellHolds(resources, state.cells[what.cell]))

        is LatticeMoment.What.Noted -> listOf(cellHolds(resources, state.cells[what.cell]))

        is LatticeMoment.What.Answered -> listOfNotNull(state.line?.let { sayingText(resources, it) })

        // "Here" is a cell for the eye, and so are the rings: the voice says which cells they are.
        LatticeMoment.What.Helped -> when (val line = state.line) {
            is LatticeSaying.Help -> listOfNotNull(
                state.chosen?.let { cellHolds(resources, state.cells[it]) },
                sayingText(resources, line),
                namedRead(resources, state.cells.filter { it.named }),
            )

            is LatticeSaying.Wrong ->
                listOf(sayingText(resources, line)) +
                    state.cells.filter { it.marked }.map { cellHolds(resources, it) }

            else -> emptyList()
        }

        is LatticeMoment.What.Undone ->
            listOf(resources.getString(DSR.string.said_undone, undoneRead(resources, state.game, what.move)))

        LatticeMoment.What.StartedAgain -> listOf(resources.getString(DSR.string.said_started_again))
    }

/** How a grid was solved, with no full stop: a sentence on the end card, a line of what is shared. */
internal fun howText(resources: Resources, helps: Int): String = if (helps == 0) {
    resources.getString(R.string.lattice_solved_alone)
} else {
    resources.getQuantityString(R.plurals.lattice_solved_helped, helps, helps)
}

/** What the figure's lines say, with two numbers no line joins, or that here each is joined to the next. */
internal fun figureText(resources: Resources, net: DivisorNet): String {
    val lines = resources.getString(R.string.lattice_figure_lines)
    val more = net.apart?.let { (first, second) -> resources.getString(R.string.lattice_figure_apart, first, second) }
        ?: resources.getString(R.string.lattice_figure_chain)
    return "$lines $more"
}

/** "Next: grid 8"; on another level or number, that is named: "Next: Intermediate, grid 1". */
internal fun nextText(resources: Resources, state: LatticeUiState, next: LatticeSpot): String {
    val where = when {
        next.number != state.number -> next.number.toString()
        next.level != state.level -> resources.getString(levelName(next.level))
        else -> return resources.getString(R.string.lattice_next, next.place + 1)
    }
    return resources.getString(R.string.lattice_next_elsewhere, where, next.place + 1)
}

/** The cells the help names, whose rings TalkBack does not see: "Those cells: row 2, column 3; row 2, column 5." */
private fun namedRead(resources: Resources, cells: List<LatticeCellUi>): String? {
    if (cells.isEmpty()) return null
    val places = cells.joinToString("; ") {
        resources.getString(R.string.lattice_help_place, it.row + 1, it.column + 1)
    }
    return resources.getString(R.string.lattice_help_cells, places)
}

/**
 * What the [move] taken back had done, read from the [game] as it is without it: a key touched again
 * takes its number or its note away, so one that stands there now had been taken away.
 */
private fun undoneRead(resources: Resources, game: LatticeState, move: LatticeMove): String {
    val frame = Lattices.of(game.grid)
    val cleared = { resources.getString(R.string.lattice_cleared, frame.rowOf(move), frame.columnOf(move)) }
    return when (move) {
        is LatticeMove.Put ->
            if (game.numbers[move.cell] == move.divisor) {
                cleared()
            } else {
                putRead(resources, game, move.cell, move.divisor)
            }

        is LatticeMove.Clear -> cleared()

        is LatticeMove.Note ->
            noteRead(resources, frame, move, move.divisor, taken = move.divisor in game.notes[move.cell])

        is LatticeMove.Strike ->
            noteRead(resources, frame, move, move.divisor, taken = move.divisor !in game.strikes[move.cell])
    }
}

private fun putRead(resources: Resources, game: LatticeState, cell: Int, divisor: Int): String {
    val frame = Lattices.of(game.grid)
    return resources.getString(R.string.lattice_put, divisor, frame.row(cell) + 1, frame.column(cell) + 1)
}

private fun noteRead(
    resources: Resources,
    frame: LatticeFrame,
    move: LatticeMove,
    divisor: Int,
    taken: Boolean,
): String = resources.getString(
    if (taken) R.string.lattice_unnoted else R.string.lattice_noted,
    divisor,
    frame.rowOf(move),
    frame.columnOf(move),
)

private fun LatticeFrame.rowOf(move: LatticeMove) = row(move.cell) + 1

private fun LatticeFrame.columnOf(move: LatticeMove) = column(move.cell) + 1

private val Resources.locale: Locale get() = configuration.locales[0]
