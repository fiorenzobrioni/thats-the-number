package com.callbackdev.thatsthenumber.feature.game.riddle

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.Direction
import com.callbackdev.thatsthenumber.feature.game.R

/*
 * The Riddle's sentences (PLANNING.md §7.9): what the line says, a direction, a cell and an
 * attempt as TalkBack reads them. A number enters a sentence already written with the language's
 * separators.
 */

/** A direction's arrow, the same in every language: ↑ the number is higher, ↓ lower. */
internal fun arrow(direction: Direction): String = when (direction) {
    Direction.HIGHER -> "\u2191"
    Direction.LOWER -> "\u2193"
}

/** What the line says. */
@Composable
internal fun lineText(line: RiddleLine): String {
    val numbers = numberFormat()
    return when (line) {
        is RiddleLine.Above -> stringResource(R.string.riddle_above, numbers.format(line.bound))
        is RiddleLine.Below -> stringResource(R.string.riddle_below, numbers.format(line.bound))
        is RiddleLine.Tried -> stringResource(R.string.riddle_tried, numbers.format(line.number))
    }
}

/** A cell as TalkBack reads it (PLANNING.md §7.8): "50, the number is lower", "37, ruled out". */
@Composable
internal fun cellLabel(cell: CellUi): String {
    val number = numberFormat().format(cell.number)
    return when (cell.look) {
        CellLook.OPEN, CellLook.FOUND -> number

        CellLook.TRIED -> when (cell.direction) {
            Direction.HIGHER -> stringResource(R.string.cell_higher, number)
            Direction.LOWER -> stringResource(R.string.cell_lower, number)
            null -> number
        }

        CellLook.RULED_OUT -> stringResource(R.string.cell_ruled_out, number)

        CellLook.CROSSED -> stringResource(R.string.cell_crossed, number)
    }
}

/** An attempt as TalkBack is told it: "50: the number is lower."; the number found, its number. */
@Composable
internal fun attemptRead(attempt: AttemptUi): String {
    val number = numberFormat().format(attempt.number)
    return when (attempt.direction) {
        Direction.HIGHER -> stringResource(R.string.riddle_read_higher, number)
        Direction.LOWER -> stringResource(R.string.riddle_read_lower, number)
        null -> number
    }
}
