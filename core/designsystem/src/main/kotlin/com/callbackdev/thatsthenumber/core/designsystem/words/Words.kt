package com.callbackdev.thatsthenumber.core.designsystem.words

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.designsystem.R
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import java.text.NumberFormat

/*
 * The words two pages say (PLANNING.md §7.15): the games' names, the levels' names, and what is
 * hidden. They live here, in the one module every page reads, so the game page and the start page
 * never say the same thing in two ways.
 */

/** A game's name (PLANNING.md §7.8), for every page that names it. */
@StringRes
fun scriptName(script: Script): Int = when (script) {
    Script.FACTORS -> R.string.script_factors
    Script.DIGITS -> R.string.script_digits
    Script.NUMERALS -> R.string.script_numerals
}

/** A level's name (PLANNING.md §4.13): Base, Intermediate, Advanced. */
@StringRes
fun levelName(level: Level): Int = when (level) {
    Level.BASE -> R.string.level_base
    Level.INTERMEDIATE -> R.string.level_intermediate
    Level.ADVANCED -> R.string.level_advanced
}

/** A whole number as the interface's language writes it: 20,230 in English, 20.230 in Italian. */
@Composable
fun numberFormat(): NumberFormat {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) { NumberFormat.getIntegerInstance(locale) }
}

/**
 * What a number of Factors hides at [level] (PLANNING.md §7.14): the count of primes, and the bound
 * its number stays [below] where the level has one (the base level's largest is 14 641, and says none).
 */
@Composable
fun factorsHidden(level: Level, below: Long?): String {
    if (level == Level.BASE || below == null) return stringResource(R.string.hidden_factors_base)
    val bound = numberFormat().format(below)
    return when (level) {
        Level.ADVANCED -> stringResource(R.string.hidden_factors_advanced, bound)
        Level.BASE, Level.INTERMEDIATE -> stringResource(R.string.hidden_factors, bound)
    }
}

/** What a numeral hides: how many letters it has. */
@Composable
fun numeralHidden(letters: Int): String = pluralStringResource(R.plurals.hidden_numerals, letters, letters)

/** A family of Digits, as the sentence of what is hidden: "A multiple of 11", "A square". */
@Composable
fun familySentence(family: Family): String = when (family) {
    Family.TRIANGULAR -> stringResource(R.string.hidden_triangular)

    Family.SQUARES -> stringResource(R.string.hidden_square)

    Family.PRIMES -> stringResource(R.string.hidden_prime)

    Family.MULTIPLES_OF_9, Family.MULTIPLES_OF_11, Family.MULTIPLES_OF_7, Family.MULTIPLES_OF_13 ->
        stringResource(
            R.string.hidden_multiple,
            checkNotNull(family.multipleOf) {
                "$family is not a family of multiples"
            },
        )
}
