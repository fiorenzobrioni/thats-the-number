package com.callbackdev.thatsthenumber.feature.home

import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.designsystem.words.familySentence
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.designsystem.words.scriptName
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.ArchiveDay
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.ArchiveMonth
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.DayPlace
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.DayResult
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Pools
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.ScriptDay
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

/*
 * The start page's sentences (PLANNING.md §7.15): each a resource, its numbers already written with
 * the language's separators, its dates in the language's own patterns.
 */

@Composable
internal fun locale(): Locale = LocalConfiguration.current.locales[0]

/** A line that ends with Hard while Hard holds for what it names. */
@Composable
internal fun withHard(line: String, hard: Boolean): String =
    if (hard) stringResource(R.string.home_with_hard, line) else line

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

/** What a day's number hides, in short: "Five primes, below 100,000", "A square", "6 letters". */
@Composable
internal fun hiddenShort(row: DayRowUi): String = when (row.script) {
    Script.FACTORS -> stringResource(R.string.home_hidden_factors, numberFormat().format(Pools.FACTORS_BELOW))
    Script.DIGITS -> familySentence(checkNotNull(row.setup.family) { "a number of Digits has its family" })
    Script.NUMERALS -> pluralStringResource(R.plurals.home_hidden_letters, row.setup.tiles, row.setup.tiles)
}

/** How a day's game stands, at its row's end: "To play", "Found in 3", "Missed", "2 of 6". */
@Composable
internal fun standing(row: DayRowUi): String = when (row.result) {
    DayResult.FOUND -> if (row.caughtUp) {
        stringResource(R.string.home_row_found_later)
    } else {
        pluralStringResource(R.plurals.home_row_found_in, row.used, row.used)
    }

    DayResult.MISSED -> stringResource(if (row.caughtUp) R.string.home_row_missed_later else R.string.home_row_missed)

    DayResult.UNDER_WAY -> stringResource(R.string.home_row_of, row.used, row.setup.attempts)

    DayResult.NOT_PLAYED -> stringResource(if (row.today) R.string.home_row_to_play else R.string.home_row_not_played)
}

/** The same, as it is heard: "Found in 3 attempts", "2 attempts of 6 used". */
@Composable
private fun standingSaid(row: DayRowUi): String = when (row.result) {
    DayResult.FOUND -> if (row.caughtUp) {
        stringResource(R.string.home_row_said_found_later)
    } else {
        pluralStringResource(R.plurals.home_row_said_found_in, row.used, row.used)
    }

    DayResult.MISSED -> if (row.caughtUp) stringResource(R.string.home_row_said_missed_later) else standing(row)

    DayResult.UNDER_WAY -> pluralStringResource(R.plurals.home_row_said_of, row.used, row.used, row.setup.attempts)

    DayResult.NOT_PLAYED -> standing(row)
}

/** What a day opened's row does: "Play", "Take up", "See". */
@StringRes
internal fun actionText(action: DayAction): Int = when (action) {
    DayAction.PLAY -> R.string.home_action_play
    DayAction.TAKE_UP -> R.string.home_action_take_up
    DayAction.SEE -> R.string.home_action_see
}

/**
 * A row as TalkBack hears it, one sentence: "Factors. Five primes, below 100,000. Found in 3
 * attempts.", with what a touch does at its end on a day opened.
 */
@Composable
internal fun rowSaid(row: DayRowUi, withAction: Boolean): String {
    val name = stringResource(scriptName(row.script))
    val hidden = hiddenShort(row)
    val standing = standingSaid(row)
    return if (withAction) {
        stringResource(R.string.home_row_said_action, name, hidden, standing, stringResource(actionText(row.action)))
    } else {
        stringResource(R.string.home_row_said, name, hidden, standing)
    }
}

/**
 * A day of the calendar as TalkBack hears it: "Saturday 19 December: Factors found, Digits missed
 * later, from the archive, Numerals not played".
 */
@Composable
internal fun daySaid(day: ArchiveDay): String {
    val what = when (day.place) {
        DayPlace.BEFORE_FIRST -> stringResource(R.string.home_result_before_first)
        DayPlace.AHEAD -> stringResource(R.string.home_result_not_yet)
        DayPlace.PAST, DayPlace.TODAY -> day.scripts.map { scriptSaid(it) }.joinToString(", ")
    }
    return stringResource(R.string.home_day_said, dayDate(day.date), what)
}

@Composable
private fun scriptSaid(day: ScriptDay): String {
    val result = when (day.result) {
        DayResult.FOUND -> if (day.caughtUp) R.string.home_result_found_later else R.string.home_result_found
        DayResult.MISSED -> if (day.caughtUp) R.string.home_result_missed_later else R.string.home_result_missed
        DayResult.UNDER_WAY -> R.string.home_result_under_way
        DayResult.NOT_PLAYED -> R.string.home_result_not_played
    }
    return stringResource(R.string.home_day_script, stringResource(scriptName(day.script)), stringResource(result))
}

/** The month's sentence: "4 found, 1 missed. 2 caught up later.", or that none was played. */
@Composable
internal fun monthSentence(month: ArchiveMonth): String {
    if (month.found + month.missed + month.underWay == 0) return stringResource(R.string.home_month_none)
    val counts = stringResource(
        R.string.home_month_counts,
        pluralStringResource(R.plurals.home_month_found, month.found, month.found),
        pluralStringResource(R.plurals.home_month_missed, month.missed, month.missed),
    )
    if (month.caughtUp == 0) return counts
    return counts + " " + pluralStringResource(R.plurals.home_month_caught_up, month.caughtUp, month.caughtUp)
}

/** A level's line, by script (PLANNING.md §4.13, §7.15). */
@StringRes
internal fun levelLine(script: Script, level: Level): Int = when (script) {
    Script.FACTORS -> when (level) {
        Level.BASE -> R.string.home_level_factors_base
        Level.INTERMEDIATE -> R.string.home_level_factors_intermediate
        Level.ADVANCED -> R.string.home_level_factors_advanced
    }

    Script.DIGITS -> when (level) {
        Level.BASE -> R.string.home_level_digits_base
        Level.INTERMEDIATE -> R.string.home_level_digits_intermediate
        Level.ADVANCED -> R.string.home_level_digits_advanced
    }

    Script.NUMERALS -> when (level) {
        Level.BASE -> R.string.home_level_numerals_base
        Level.INTERMEDIATE -> R.string.home_level_numerals_intermediate
        Level.ADVANCED -> R.string.home_level_numerals_advanced
    }
}
