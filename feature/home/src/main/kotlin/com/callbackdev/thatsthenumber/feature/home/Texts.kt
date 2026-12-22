package com.callbackdev.thatsthenumber.feature.home

import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.designsystem.words.gameName
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.domain.daily.ArchiveDay
import com.callbackdev.thatsthenumber.core.domain.daily.ArchiveMonth
import com.callbackdev.thatsthenumber.core.domain.daily.DayPlace
import com.callbackdev.thatsthenumber.core.domain.daily.DayResult
import com.callbackdev.thatsthenumber.core.domain.daily.GameDay
import com.callbackdev.thatsthenumber.core.model.GameKind
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/*
 * The start page's sentences (PLANNING.md §7.9, §7.11, §7.12): each a resource, its numbers already
 * written with the language's separators, its dates in the language's own patterns.
 */

@Composable
internal fun locale(): Locale = LocalConfiguration.current.locales[0]

/** Today in full, as the language writes it: "Saturday 19 December 2026", "sabato 19 dicembre 2026". */
@Composable
internal fun fullDate(date: LocalDate): String {
    val locale = locale()
    return remember(date, locale) {
        DateTimeFormatter.ofLocalizedDate(FormatStyle.FULL).withLocale(locale).format(date)
    }
}

/** A day of the calendar as the language says it, without its year: "Saturday 19 December". */
@Composable
internal fun dayDate(date: LocalDate): String {
    val locale = locale()
    return remember(date, locale) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "EEEEdMMMM"), locale)
            .format(date)
            .replaceFirstChar { it.titlecase(locale) }
    }
}

/** A month and its year, as the language names it: "December 2026", "Dicembre 2026". */
@Composable
internal fun monthTitle(month: YearMonth): String {
    val locale = locale()
    return remember(month, locale) {
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, "LLLLy"), locale)
            .format(month)
            .replaceFirstChar { it.titlecase(locale) }
    }
}

/**
 * How a day's game stands at its row's end (PLANNING.md §7.9): "Waiting", "Under way · 3 steps",
 * "Under way · 2 of 5", "Found", "Found with help", "Missed"; a game of another day not played,
 * "Not played"; one caught up from the archive, "Missed, later".
 */
@Composable
internal fun standing(row: DayRowUi): String {
    val what = when (row.result) {
        DayResult.WON -> stringResource(if (row.helped) R.string.home_row_found_help else R.string.home_row_found)

        DayResult.LOST -> stringResource(R.string.home_row_missed)

        DayResult.UNDER_WAY -> when (row.kind) {
            GameKind.TARGET -> pluralStringResource(R.plurals.home_row_steps, row.moves, row.moves)
            GameKind.RIDDLE -> stringResource(R.string.home_row_of, row.moves, row.attempts)
        }

        DayResult.NOT_PLAYED -> stringResource(
            if (row.today) R.string.home_row_to_play else R.string.home_row_not_played,
        )
    }
    return if (row.caughtUp &&
        row.result != DayResult.UNDER_WAY
    ) {
        stringResource(R.string.home_row_later, what)
    } else {
        what
    }
}

/** The same, as it is heard: "Under way, 3 steps made", "Found later, from the archive". */
@Composable
private fun standingSaid(row: DayRowUi): String {
    if (row.result == DayResult.UNDER_WAY) {
        return when (row.kind) {
            GameKind.TARGET -> pluralStringResource(R.plurals.home_row_said_steps, row.moves, row.moves)
            GameKind.RIDDLE -> pluralStringResource(R.plurals.home_row_said_of, row.moves, row.moves, row.attempts)
        }
    }
    if (!row.caughtUp) return standing(row)
    val what = stringResource(
        when {
            row.result == DayResult.LOST -> R.string.home_row_missed
            row.helped -> R.string.home_row_found_help
            else -> R.string.home_row_found
        },
    )
    return stringResource(R.string.home_row_said_later, what)
}

/** What a day opened's row does: "Play", "Take up", "See". */
@StringRes
internal fun actionText(action: DayAction): Int = when (action) {
    DayAction.PLAY -> R.string.home_action_play
    DayAction.TAKE_UP -> R.string.home_action_take_up
    DayAction.SEE -> R.string.home_action_see
}

/**
 * A row as TalkBack hears it, one sentence (PLANNING.md §7.11): "Target, Intermediate. Found with
 * help.", with what a touch does at its end on a day opened.
 */
@Composable
internal fun rowSaid(row: DayRowUi, withAction: Boolean): String {
    val name = stringResource(gameName(row.kind))
    val level = stringResource(levelName(row.level))
    val standing = standingSaid(row)
    return if (withAction) {
        stringResource(R.string.home_row_said_action, name, level, standing, stringResource(actionText(row.action)))
    } else {
        stringResource(R.string.home_row_said, name, level, standing)
    }
}

/**
 * A day of the calendar as TalkBack hears it (PLANNING.md §7.12): "Saturday 19 December: Target
 * found, Riddle missed later, from the archive".
 */
@Composable
internal fun daySaid(day: ArchiveDay): String {
    val what = when (day.place) {
        DayPlace.BEFORE_FIRST -> stringResource(R.string.home_result_before_first)

        DayPlace.AHEAD -> stringResource(R.string.home_result_not_yet)

        DayPlace.PAST, DayPlace.TODAY -> day.games.map {
            gameSaid(it)
        }.joinToString(stringResource(R.string.home_day_join))
    }
    return stringResource(R.string.home_day_said, dayDate(day.date), what)
}

@Composable
private fun gameSaid(day: GameDay): String {
    val result = when (day.result) {
        DayResult.WON -> if (day.caughtUp) R.string.home_result_found_later else R.string.home_result_found
        DayResult.LOST -> if (day.caughtUp) R.string.home_result_missed_later else R.string.home_result_missed
        DayResult.UNDER_WAY -> R.string.home_result_under_way
        DayResult.NOT_PLAYED -> R.string.home_result_not_played
    }
    return stringResource(R.string.home_day_game, stringResource(gameName(day.kind)), stringResource(result))
}

/** The month's sentence, the two games together: "4 found, 1 missed. 2 caught up later.", or that none was played. */
@Composable
internal fun monthSentence(month: ArchiveMonth): String {
    if (month.won + month.lost + month.underWay == 0) return stringResource(R.string.home_month_none)
    val counts = stringResource(
        R.string.home_month_counts,
        pluralStringResource(R.plurals.home_month_found, month.won, month.won),
        pluralStringResource(R.plurals.home_month_missed, month.lost, month.lost),
    )
    if (month.caughtUp == 0) return counts
    return counts + " " + pluralStringResource(R.plurals.home_month_caught_up, month.caughtUp, month.caughtUp)
}

/** How Slide's day stands at its row's end (PLANNING.md §7.11): "Today 3 of 7". */
@Composable
internal fun slideStanding(slide: SlideRowUi): String = stringResource(R.string.home_slide_today, slide.over, slide.of)

/** The same, as it is heard: "Today, 3 games of 7 played". */
@Composable
internal fun slideStandingSaid(slide: SlideRowUi): String =
    pluralStringResource(R.plurals.home_slide_said, slide.over, slide.over, slide.of)

/**
 * How the Lattice stands at its row's end (PLANNING.md §7.11): "Under way" with a grid under way, else
 * "31 of 780", or "780 grids" before the first is solved.
 */
@Composable
internal fun latticeStanding(lattice: LatticeRowUi): String {
    val numbers = numberFormat()
    val grids = numbers.format(lattice.grids)
    return when {
        lattice.underWay -> stringResource(R.string.home_lattice_under_way)
        lattice.solved == 0 -> stringResource(R.string.home_lattice_grids, grids)
        else -> stringResource(R.string.home_lattice_of, numbers.format(lattice.solved), grids)
    }
}

/** The same, as it is heard: "31 grids solved of 780". */
@Composable
internal fun latticeStandingSaid(lattice: LatticeRowUi): String = if (lattice.underWay || lattice.solved == 0) {
    latticeStanding(lattice)
} else {
    pluralStringResource(R.plurals.home_lattice_said, lattice.solved, lattice.solved, lattice.grids)
}
