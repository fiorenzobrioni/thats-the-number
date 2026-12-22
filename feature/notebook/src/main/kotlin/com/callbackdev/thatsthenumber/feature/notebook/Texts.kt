package com.callbackdev.thatsthenumber.feature.notebook

import android.text.format.DateFormat
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.model.NotebookEntry
import com.callbackdev.thatsthenumber.core.model.NumberFact
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/*
 * The Notebook's sentences (PLANNING.md §7.16): each a resource, its numbers written with the
 * language's separators, its dates in the language's own patterns.
 */

@Composable
internal fun locale(): Locale = LocalConfiguration.current.locales[0]

/** A lens's name, the chip's word and the start of its sentence: "Primes". */
@StringRes
internal fun lensName(fact: NumberFact): Int = when (fact) {
    NumberFact.PRIME -> R.string.notebook_lens_prime
    NumberFact.SQUARE -> R.string.notebook_lens_square
    NumberFact.CUBE -> R.string.notebook_lens_cube
    NumberFact.TRIANGULAR -> R.string.notebook_lens_triangular
    NumberFact.FIBONACCI -> R.string.notebook_lens_fibonacci
    NumberFact.POWER_OF_TWO -> R.string.notebook_lens_power_of_two
    NumberFact.PERFECT -> R.string.notebook_lens_perfect
    NumberFact.ABUNDANT -> R.string.notebook_lens_abundant
    NumberFact.PALINDROME -> R.string.notebook_lens_palindrome
}

/** The hundred's name, as its two ends are written: "101–200", "1.001–1.100" past the games' range. */
@Composable
internal fun hundredName(range: IntRange): String {
    val numbers = numberFormat()
    return stringResource(R.string.notebook_hundred, numbers.format(range.first), numbers.format(range.last))
}

/**
 * What a lens says under the hundred: "Primes from 1 to 100: 25, 11 of them met."; a hundred the
 * fact holds for no number of, "Perfect from 101 to 200: none in this hundred."
 */
@Composable
internal fun lensSentence(lens: LensUi, range: IntRange): String {
    val numbers = numberFormat()
    val name = stringResource(lensName(lens.fact))
    val from = numbers.format(range.first)
    val to = numbers.format(range.last)
    return if (lens.count == 0) {
        stringResource(R.string.notebook_lens_none, name, from, to)
    } else {
        pluralStringResource(R.plurals.notebook_lens_sentence, lens.met, name, from, to, lens.count, lens.met)
    }
}

/**
 * A number's history, over its card (PLANNING.md §7.16): "Met 3 times since 4 January. Found: 2 ·
 * Missed: 1", a count of 0 left out. The date's year is written only when the number was first met
 * in another year than it was last.
 */
@Composable
internal fun history(entry: NotebookEntry): String {
    val since = metDate(entry.firstMet, withYear = entry.firstMet.year != entry.lastMet.year)
    val met = pluralStringResource(R.plurals.notebook_history_met, entry.timesMet, entry.timesMet, since)
    val counts = listOfNotNull(
        entry.found.takeIf { it > 0 }?.let { stringResource(R.string.notebook_history_found, it) },
        entry.foundWithHelp.takeIf { it > 0 }?.let { stringResource(R.string.notebook_history_with_help, it) },
        entry.missed.takeIf { it > 0 }?.let { stringResource(R.string.notebook_history_missed, it) },
    )
    return "$met ${counts.joinToString(" · ")}"
}

/** A day a number was met, as the language says it: "4 January", "4 gennaio", "4 de enero". */
@Composable
private fun metDate(date: LocalDate, withYear: Boolean): String {
    val locale = locale()
    return remember(date, locale, withYear) {
        val skeleton = if (withYear) "dMMMMy" else "dMMMM"
        DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale).format(date)
    }
}

/** The door to [number]'s grids: "The grids of 12, in Lattice". Italian elides before 8, "dell’8". */
@Composable
internal fun gridsOf(number: Int): String =
    if (number == 8) stringResource(R.string.notebook_grids_of_8) else stringResource(R.string.notebook_grids, number)
