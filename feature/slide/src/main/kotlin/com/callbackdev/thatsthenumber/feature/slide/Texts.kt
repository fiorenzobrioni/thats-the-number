package com.callbackdev.thatsthenumber.feature.slide

import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.domain.game.SlideLesson
import com.callbackdev.thatsthenumber.core.domain.slide.SlideStanding
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideBoard
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/*
 * The board's sentences (PLANNING.md §7.25). A tile is named as it is drawn, with no thousands
 * separator; a score and a count are written with the language's.
 */

/** The game's line: "Slide · Problem · Advanced · #4", "Slide · Make the 256 · #4 · practice". */
@Composable
internal fun gameLine(state: SlideUiState): String {
    val number = state.number
    val level = state.level?.let { stringResource(levelName(it)) }.orEmpty()
    return when (state.mode) {
        SlideMode.CLASSIC -> stringResource(R.string.slide_line_classic)

        SlideMode.DAY -> stringResource(
            if (state.practice) R.string.slide_line_day_practice else R.string.slide_line_day,
            number ?: 0,
        )

        SlideMode.PROBLEM -> when {
            number == null -> stringResource(R.string.slide_line_problem_free, level)
            state.practice -> stringResource(R.string.slide_line_problem_practice, level, number)
            else -> stringResource(R.string.slide_line_problem, level, number)
        }

        SlideMode.QUOTIENTS -> when {
            number == null -> stringResource(R.string.slide_line_quotients_free, level)
            state.practice -> stringResource(R.string.slide_line_quotients_practice, level, number)
            else -> stringResource(R.string.slide_line_quotients, level, number)
        }
    }
}

@StringRes
internal fun ruleOf(mode: SlideMode): Int = when (mode) {
    SlideMode.CLASSIC -> R.string.slide_rule_classic
    SlideMode.DAY -> R.string.slide_rule_day
    SlideMode.PROBLEM -> R.string.slide_rule_problem
    SlideMode.QUOTIENTS -> R.string.slide_rule_quotients
}

/** A first game's lesson, in the rule's place (PLANNING.md §7.21). */
@StringRes
internal fun lessonOf(lesson: SlideLesson): Int = when (lesson) {
    SlideLesson.PUSH -> R.string.slide_lesson_push
    SlideLesson.JOIN -> R.string.slide_lesson_join
    SlideLesson.ENTERS -> R.string.slide_lesson_enters
    SlideLesson.MOVES -> R.string.slide_lesson_moves
    SlideLesson.PAIR -> R.string.slide_lesson_pair
    SlideLesson.APART -> R.string.slide_lesson_apart
}

/** The same as TalkBack hears it: a Problem's first speaks of what is read, not of the ring and the arrows. */
@StringRes
internal fun lessonRead(lesson: SlideLesson): Int =
    if (lesson == SlideLesson.ENTERS) R.string.slide_lesson_enters_read else lessonOf(lesson)

internal fun lineText(resources: Resources, line: SlideLine): String = when (line) {
    is SlideLine.Spent -> resources.getString(R.string.slide_spent, line.goal.toString())
    SlideLine.Stuck -> resources.getString(R.string.slide_stuck)
    SlideLine.Hopeless -> resources.getString(R.string.slide_hopeless)
    is SlideLine.Summit -> resources.getString(R.string.slide_summit, line.value.toString())
}

/** The end card's line (PLANNING.md §7.26). */
internal fun endLine(resources: Resources, line: EndLine): String = when (line) {
    is EndLine.Made -> resources.getQuantityString(R.plurals.slide_made, line.moves, line.moves)
    is EndLine.Blocked -> resources.getQuantityString(R.plurals.slide_blocked, line.moves, line.moves)
    EndLine.Over -> resources.getString(R.string.slide_over)
    EndLine.Perfect -> resources.getString(R.string.slide_perfect)
    is EndLine.Solved -> resources.getString(R.string.slide_solved, line.moves, line.fewest)
    EndLine.Empty -> resources.getString(R.string.slide_empty)
    is EndLine.Emptied -> resources.getString(R.string.slide_emptied, line.moves, line.fewest)
    is EndLine.TheWay -> resources.getQuantityString(R.plurals.slide_the_way, line.moves, line.moves)
}

/** A way as TalkBack reads it: "left, up, left". */
internal fun wayRead(resources: Resources, way: List<Push>): String =
    way.joinToString(", ") { resources.getString(pushName(it)) }

/** The end as TalkBack is told it: its line, and the way itself when the line only names it. */
internal fun endRead(resources: Resources, end: SlideEnd): String {
    val line = endLine(resources, end.line)
    return if (end.line is EndLine.TheWay) "$line ${wayRead(resources, end.way.orEmpty())}." else line
}

/** A key as TalkBack reads it: "Push left". */
@StringRes
internal fun keyName(push: Push): Int = when (push) {
    Push.LEFT -> R.string.slide_push_left
    Push.UP -> R.string.slide_push_up
    Push.RIGHT -> R.string.slide_push_right
    Push.DOWN -> R.string.slide_push_down
}

/** A push as a word inside a sentence: "left". */
@StringRes
internal fun pushName(push: Push): Int = when (push) {
    Push.LEFT -> R.string.slide_left
    Push.UP -> R.string.slide_up
    Push.RIGHT -> R.string.slide_right
    Push.DOWN -> R.string.slide_down
}

/** The pushes of a sentence, any of them: "left", "left or up", "left, up or down". */
internal fun pushesRead(resources: Resources, pushes: List<Push>): String {
    val names = pushes.map { resources.getString(pushName(it)) }
    if (names.size < 2) return names.joinToString()
    return resources.getString(R.string.slide_or, names.dropLast(1).joinToString(", "), names.last())
}

/**
 * What the last touch did, as TalkBack is told it: "Left. 8 and 8 make 16. A 2 enters row 1,
 * column 4.", "Nothing moves left.", "Undone: left." A push refused is told by its line alone.
 */
internal fun momentRead(resources: Resources, moment: SlideMoment.What): String = when (moment) {
    is SlideMoment.Moved -> buildList {
        add(resources.getString(pushedName(moment.push)))
        for (join in moment.joins) {
            // The larger first, as a division is said: "12 and 3 make 4".
            val larger = maxOf(join.first, join.second).toString()
            val smaller = minOf(join.first, join.second).toString()
            add(
                if (join.vanished) {
                    resources.getString(R.string.slide_vanished, larger, smaller)
                } else {
                    resources.getString(R.string.slide_joined, larger, smaller, join.made.toString())
                },
            )
        }
        moment.entered?.let {
            val row = SlideBoard.row(it.cell) + 1
            val column = SlideBoard.column(it.cell) + 1
            add(resources.getString(R.string.slide_entered, it.value.toString(), row, column))
        }
    }.joinToString(" ")

    is SlideMoment.Still -> resources.getString(R.string.slide_still, resources.getString(pushName(moment.push)))

    is SlideMoment.Refused -> ""

    is SlideMoment.Undone -> resources.getString(DSR.string.said_undone, resources.getString(pushName(moment.push)))

    SlideMoment.StartedAgain -> resources.getString(DSR.string.said_started_again)
}

/** A cell as TalkBack reads it: "Row 2, column 3: 16", "Row 1, column 4: empty. The next 2 enters here after a push left." */
internal fun cellRead(resources: Resources, cell: CellUi): String {
    val value = if (cell.value == 0) resources.getString(R.string.slide_cell_empty) else cell.value.toString()
    val row = SlideBoard.row(cell.cell) + 1
    val column = SlideBoard.column(cell.cell) + 1
    val stands = resources.getString(R.string.slide_cell, row, column, value)
    if (cell.pushes.isEmpty() || cell.next == null) return stands
    return resources.getString(
        R.string.slide_cell_entering,
        stands,
        cell.next.toString(),
        pushesRead(resources, cell.pushes),
    )
}

/** The first word of a push told as it is made: "Left." */
@StringRes
private fun pushedName(push: Push): Int = when (push) {
    Push.LEFT -> R.string.slide_pushed_left
    Push.UP -> R.string.slide_pushed_up
    Push.RIGHT -> R.string.slide_pushed_right
    Push.DOWN -> R.string.slide_pushed_down
}

/** How Make the 256 stands today, on Slide's page (PLANNING.md §7.24). */
internal fun makeStanding(resources: Resources, make: MakeUi): String = when (make.standing) {
    SlideStanding.WAITING -> resources.getString(R.string.slide_standing_waiting)
    SlideStanding.UNDER_WAY -> resources.getQuantityString(R.plurals.slide_standing_moves, make.moves, make.moves)
    SlideStanding.WON -> resources.getQuantityString(R.plurals.slide_standing_made, make.moves, make.moves)
    SlideStanding.LOST -> resources.getString(R.string.slide_standing_missed, make.highest.toString())
}

/** How one of the day's three stands: "Under way · 3 of 6", "Perfect", "Emptied in 6 · fewest 4". */
internal fun rowStanding(resources: Resources, row: PuzzleRowUi): String {
    val problem = row.mode == SlideMode.PROBLEM
    val inFewest = row.moves <= row.fewest
    return when (row.standing) {
        SlideStanding.WAITING -> resources.getString(R.string.slide_standing_waiting)

        SlideStanding.UNDER_WAY -> if (problem) {
            resources.getString(R.string.slide_standing_of, row.moves, row.allowed)
        } else {
            resources.getQuantityString(R.plurals.slide_standing_moves, row.moves, row.moves)
        }

        SlideStanding.WON -> when {
            problem && inFewest -> resources.getString(R.string.slide_standing_perfect)
            problem -> resources.getString(R.string.slide_standing_solved, row.moves)
            inFewest -> resources.getString(R.string.slide_standing_emptied_fewest, row.moves)
            else -> resources.getString(R.string.slide_standing_emptied, row.moves, row.fewest)
        }

        SlideStanding.LOST -> resources.getString(R.string.slide_standing_way)
    }
}

/** What one of the day's three asks: "9 moves, 10 allowed", "10 tiles". */
internal fun rowAsks(resources: Resources, row: PuzzleRowUi): String = if (row.mode == SlideMode.PROBLEM) {
    resources.getString(R.string.slide_row_problem, row.fewest, row.allowed)
} else {
    resources.getString(R.string.slide_row_quotients, row.tiles)
}

/** A row as TalkBack hears it, how it stands and what it asks: "Problem, Advanced: solved in 10. 9 moves, 10 allowed." */
internal fun rowRead(resources: Resources, mode: String, level: String, standing: String, asks: String): String {
    val locale = resources.configuration.locales[0]
    val inside = standing.replaceFirstChar { it.lowercase(locale) }.replace(" · ", ", ")
    return resources.getString(R.string.slide_row_said, mode, level, inside, asks)
}
