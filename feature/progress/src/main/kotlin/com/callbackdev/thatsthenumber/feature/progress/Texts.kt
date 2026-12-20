package com.callbackdev.thatsthenumber.feature.progress

import android.text.format.DateFormat
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.model.GameKind
import java.text.NumberFormat
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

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

/** A row as TalkBack hears it: "In 3 steps: 12 games. Your latest game." */
@Composable
internal fun rowSaid(kind: GameKind, row: DistributionRowUi): String {
    val games = pluralStringResource(R.plurals.progress_row_games, row.count, row.count)
    val said = stringResource(R.string.progress_row, rowHeading(kind, row.moves), games)
    return if (row.latest) stringResource(R.string.progress_row_latest, said) else said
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
