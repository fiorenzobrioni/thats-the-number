package com.callbackdev.thatsthenumber.feature.progress

import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.designsystem.words.gameName
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.designsystem.words.slideGamesName
import com.callbackdev.thatsthenumber.core.model.ClassicRecords
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.PuzzleRow
import com.callbackdev.thatsthenumber.core.model.SlideMode
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale
import com.callbackdev.thatsthenumber.core.designsystem.R as DSR

/*
 * The progress page's sentences (PLANNING.md §7.17): each a resource, its numbers written with the
 * language's separators, its dates in the language's own patterns.
 */

@Composable
internal fun locale(): Locale = LocalConfiguration.current.locales[0]

/** The share of the numbers found, as the language writes a percentage: "92%", "92 %". */
@Composable
internal fun percent(share: Double): String {
    val locale = locale()
    val format = remember(locale) { NumberFormat.getPercentInstance(locale) }
    return format.format(share)
}

/**
 * What a row of the distribution counts, as its sentence begins: "In 3 steps", "In one attempt",
 * "Not found".
 */
@Composable
internal fun rowHeading(kind: GameKind, moves: Int?): String = when {
    moves == null -> stringResource(R.string.progress_row_not_found)
    kind == GameKind.TARGET -> pluralStringResource(R.plurals.progress_row_steps, moves, moves)
    else -> pluralStringResource(R.plurals.progress_row_attempts, moves, moves)
}

/** A row as TalkBack hears it, its [heading] first: "In 3 steps: 12 games. Your latest game." */
@Composable
internal fun rowSaid(heading: String, count: Int, latest: Boolean): String {
    val games = pluralStringResource(R.plurals.progress_row_games, count, count)
    val said = stringResource(R.string.progress_row, heading, games)
    return if (latest) stringResource(R.string.progress_row_latest, said) else said
}

/** A game's name among the four: "Target", "Slide". */
@StringRes
internal fun progressGameName(game: ProgressGame): Int = when (game) {
    ProgressGame.TARGET -> gameName(GameKind.TARGET)
    ProgressGame.RIDDLE -> gameName(GameKind.RIDDLE)
    ProgressGame.SLIDE -> DSR.string.slide_name
    ProgressGame.LATTICE -> DSR.string.lattice_name
}

/** A row of the Lattice's as TalkBack hears it: "Number 12: 12 grids solved of 150. Your latest game." */
@Composable
internal fun latticeRowSaid(row: LatticeRowUi): String {
    val said = pluralStringResource(R.plurals.progress_lattice_row, row.solved, row.number, row.solved, row.grids)
    return if (row.latest) stringResource(R.string.progress_row_latest, said) else said
}

/** What a row of Slide's counts, in words: "128 or less", "Made", "One more". */
@Composable
internal fun slideRowName(row: SlideRow): String = when (row) {
    is SlideRow.Reached -> when (row.tile) {
        ClassicRecords.REACHED.first() -> stringResource(R.string.progress_slide_or_less, row.tile.toString())
        ClassicRecords.REACHED.last() -> stringResource(R.string.progress_slide_or_more, row.tile.toString())
        else -> row.tile.toString()
    }

    is SlideRow.Day -> stringResource(if (row.made) R.string.progress_slide_made else R.string.progress_slide_missed)

    is SlideRow.Puzzle -> stringResource(
        when (row.row) {
            PuzzleRow.IN_FEWEST -> R.string.progress_slide_in_fewest
            PuzzleRow.ONE_MORE -> R.string.progress_slide_one_more
            PuzzleRow.TWO_OR_MORE -> R.string.progress_slide_two_or_more
            PuzzleRow.WAY_SEEN -> R.string.progress_slide_way_seen
        },
    )
}

/** What a mode of Slide's comes to: "Classic: 8 games.", "Problems, Advanced: 10 solved out of 12." */
@Composable
internal fun slideSentence(shown: SlideStatisticsUi): String {
    val name = stringResource(slideGamesName(shown.mode))
    val puzzles = shown.puzzles
    return when (shown.mode) {
        SlideMode.CLASSIC -> pluralStringResource(R.plurals.progress_slide_classic, shown.played, name, shown.played)

        SlideMode.DAY -> {
            val made = shown.records.day.made
            pluralStringResource(R.plurals.progress_slide_day, made, name, made, shown.played)
        }

        SlideMode.PROBLEM, SlideMode.QUOTIENTS -> {
            val won = puzzles?.won ?: 0
            pluralStringResource(
                if (shown.mode ==
                    SlideMode.PROBLEM
                ) {
                    R.plurals.progress_slide_solved
                } else {
                    R.plurals.progress_slide_emptied
                },
                won,
                name,
                shown.level?.let { stringResource(levelName(it)) }.orEmpty(),
                won,
                shown.played,
            )
        }
    }
}

/**
 * The day a milestone was reached: "9 January", "9 gennaio", "9 de enero"; with its year when it
 * is not this year's.
 */
@Composable
internal fun reachedDate(date: LocalDate, today: LocalDate): String {
    val locale = locale()
    return remember(date, today, locale) {
        val skeleton = if (date.year == today.year) "dMMMM" else "dMMMMy"
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale).format(date)
    }
}
