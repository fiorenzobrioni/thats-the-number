package com.callbackdev.thatsthenumber.core.designsystem.words

import android.content.res.Resources
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.designsystem.R
import com.callbackdev.thatsthenumber.core.model.Clue
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.NumberStanding
import com.callbackdev.thatsthenumber.core.model.SlideMode
import java.text.NumberFormat

/*
 * The words two pages say (PLANNING.md §7.9): the games' names, the levels' names and lines, and
 * the clues' sentences. They live here, in the one module every page reads, so the game pages and
 * the start page never say the same thing in two ways.
 */

/** A game's name (PLANNING.md §7.9), each written in its language: Target, Bersaglio, Diana. */
@StringRes
fun gameName(kind: GameKind): Int = when (kind) {
    GameKind.TARGET -> R.string.game_target
    GameKind.RIDDLE -> R.string.game_riddle
}

/** A level's name (PLANNING.md §7.9): Base, Intermediate, Advanced. */
@StringRes
fun levelName(level: Level): Int = when (level) {
    Level.BASE -> R.string.level_base
    Level.INTERMEDIATE -> R.string.level_intermediate
    Level.ADVANCED -> R.string.level_advanced
}

/** A mode of Slide's as its games are named (PLANNING.md §7.25): "Make the 256", "Problem". */
@StringRes
fun slideModeName(mode: SlideMode): Int = when (mode) {
    SlideMode.CLASSIC -> R.string.slide_mode_classic
    SlideMode.DAY -> R.string.slide_mode_day
    SlideMode.PROBLEM -> R.string.slide_mode_problem
    SlideMode.QUOTIENTS -> R.string.slide_mode_quotients
}

/** A mode of Slide's as a page names its games together: "Make the 256", "Problems". */
@StringRes
fun slideGamesName(mode: SlideMode): Int = when (mode) {
    SlideMode.PROBLEM -> R.string.slide_problems
    else -> slideModeName(mode)
}

/** A level's line, by game (PLANNING.md §7.9): "Five numbers, the four operations, a target up to 200." */
@StringRes
fun levelLine(kind: GameKind, level: Level): Int = when (kind) {
    GameKind.TARGET -> when (level) {
        Level.BASE -> R.string.level_line_target_base
        Level.INTERMEDIATE -> R.string.level_line_target_intermediate
        Level.ADVANCED -> R.string.level_line_target_advanced
    }

    GameKind.RIDDLE -> when (level) {
        Level.BASE -> R.string.level_line_riddle_base
        Level.INTERMEDIATE -> R.string.level_line_riddle_intermediate
        Level.ADVANCED -> R.string.level_line_riddle_advanced
    }
}

/** A whole number as the interface's language writes it: 20,230 in English, 20.230 in Italian. */
@Composable
fun numberFormat(): NumberFormat {
    val locale = LocalConfiguration.current.locales[0]
    return remember(locale) { NumberFormat.getIntegerInstance(locale) }
}

/**
 * A product as TalkBack reads it, its sign in words: "2 times 2 times 7", "2 per 2 per 7". Written,
 * a product is the same in every language (2 × 2 × 7); said, the sign is a word of the language.
 */
@Composable
fun factorsRead(factors: List<Number>): String {
    val numbers = numberFormat()
    val times = stringResource(R.string.card_times)
    return factors.joinToString(" $times ") { numbers.format(it) }
}

/**
 * A sentence as TalkBack reads it, the signs between its numbers in words: "A square: 8 times 8.",
 * "1 plus 2 plus 4". A voice may pass over a sign, or name it as a sign. The equals sign, which every
 * voice reads, stays.
 */
@Composable
fun signsRead(text: String): String = text
    .replace(" \u00D7 ", " ${stringResource(R.string.card_times)} ")
    .replace(" \u00F7 ", " ${stringResource(R.string.card_divided)} ")
    .replace(" + ", " ${stringResource(R.string.card_plus)} ")
    .replace(" \u2212 ", " ${stringResource(R.string.card_minus)} ")

/** Numbers as TalkBack reads a list of them, a pause between each: "1, 2, 4, 8". */
@Composable
fun numbersRead(values: List<Number>): String {
    val numbers = numberFormat()
    return values.joinToString(", ") { numbers.format(it) }
}

/** A clue's sentence (PLANNING.md §7.9), in the interface's language: "It is a multiple of 4." */
@Composable
fun clueText(clue: Clue): String = clueSentence(LocalResources.current, clue, numberFormat())

/**
 * A clue's sentence from [resources], one string a kind; a bound is written by [numbers], with
 * the language's separators. Apart from the composable so a test reads it in every language.
 */
fun clueSentence(resources: Resources, clue: Clue, numbers: NumberFormat): String = when (clue) {
    Clue.Even -> resources.getString(R.string.clue_even)
    Clue.Odd -> resources.getString(R.string.clue_odd)
    is Clue.MultipleOf -> resources.getString(R.string.clue_multiple, clue.k)
    is Clue.NotMultipleOf -> resources.getString(R.string.clue_not_multiple, clue.k)
    is Clue.DigitCount -> resources.getQuantityString(R.plurals.clue_digits, clue.count, clue.count)
    is Clue.LastDigit -> resources.getString(R.string.clue_last, clue.digit)
    is Clue.TensDigit -> resources.getString(R.string.clue_tens, clue.digit)
    is Clue.HundredsDigit -> resources.getString(R.string.clue_hundreds, clue.digit)
    is Clue.DigitSum -> resources.getString(R.string.clue_sum, clue.sum)
    is Clue.Below -> resources.getString(R.string.clue_below, numbers.format(clue.bound))
    is Clue.Above -> resources.getString(R.string.clue_above, numbers.format(clue.bound))
    Clue.Prime -> resources.getString(R.string.clue_prime)
    Clue.NotPrime -> resources.getString(R.string.clue_not_prime)
    Clue.Square -> resources.getString(R.string.clue_square)
    Clue.Cube -> resources.getString(R.string.clue_cube)
    is Clue.DivisorCount -> resources.getQuantityString(R.plurals.clue_divisors, clue.count, clue.count)
    Clue.Triangular -> resources.getString(R.string.clue_triangular)
    Clue.Palindrome -> resources.getString(R.string.clue_palindrome)
    Clue.DistinctDigits -> resources.getString(R.string.clue_distinct)
    Clue.RepeatedDigit -> resources.getString(R.string.clue_repeated)
}

/** Who writes the Lattice's notes (PLANNING.md §4.11): "By hand". */
@StringRes
fun latticeNotesName(notes: LatticeNotes): Int = when (notes) {
    LatticeNotes.HAND -> R.string.lattice_notes_by_hand
    LatticeNotes.APP -> R.string.lattice_notes_by_app
}

/** A milestone's name (PLANNING.md §4.8, §7.17): "Both in a day". */
@StringRes
fun milestoneName(milestone: Milestone): Int = when (milestone) {
    Milestone.SEVEN_IN_A_ROW -> R.string.milestone_seven_in_a_row
    Milestone.BOTH_IN_A_DAY -> R.string.milestone_both_in_a_day
    Milestone.WHOLE_DAY -> R.string.milestone_whole_day
    Milestone.NINETY_NUMBERS -> R.string.milestone_ninety_numbers
    Milestone.SHORTEST_WAY -> R.string.milestone_shortest_way
    Milestone.TILE_256 -> R.string.milestone_tile_256
    Milestone.TILE_512 -> R.string.milestone_tile_512
    Milestone.TILE_1024 -> R.string.milestone_tile_1024
    Milestone.TILE_2048 -> R.string.milestone_tile_2048
    Milestone.PERFECT_SHOT -> R.string.milestone_perfect_shot
    Milestone.CLEAN_SWEEP -> R.string.milestone_clean_sweep
    Milestone.EVERY_SHAPE -> R.string.milestone_every_shape
    Milestone.GREAT_LATTICE -> R.string.milestone_great_lattice
    Milestone.HUNDRED_GRIDS -> R.string.milestone_hundred_grids
}

/** What a milestone asks, in a sentence: "Target and Riddle won on the same day." */
@StringRes
fun milestoneLine(milestone: Milestone): Int = when (milestone) {
    Milestone.SEVEN_IN_A_ROW -> R.string.milestone_seven_in_a_row_line
    Milestone.BOTH_IN_A_DAY -> R.string.milestone_both_in_a_day_line
    Milestone.WHOLE_DAY -> R.string.milestone_whole_day_line
    Milestone.NINETY_NUMBERS -> R.string.milestone_ninety_numbers_line
    Milestone.SHORTEST_WAY -> R.string.milestone_shortest_way_line
    Milestone.TILE_256 -> R.string.milestone_tile_256_line
    Milestone.TILE_512 -> R.string.milestone_tile_512_line
    Milestone.TILE_1024 -> R.string.milestone_tile_1024_line
    Milestone.TILE_2048 -> R.string.milestone_tile_2048_line
    Milestone.PERFECT_SHOT -> R.string.milestone_perfect_shot_line
    Milestone.CLEAN_SWEEP -> R.string.milestone_clean_sweep_line
    Milestone.EVERY_SHAPE -> R.string.milestone_every_shape_line
    Milestone.GREAT_LATTICE -> R.string.milestone_great_lattice_line
    Milestone.HUNDRED_GRIDS -> R.string.milestone_hundred_grids_line
}

/** A number's standing in the notebook (PLANNING.md §4.14, §7.16); null, not met yet. */
@StringRes
fun standingName(standing: NumberStanding?): Int = when (standing) {
    NumberStanding.FOUND -> R.string.standing_found
    NumberStanding.FOUND_WITH_HELP -> R.string.standing_found_with_help
    NumberStanding.MISSED -> R.string.standing_missed
    null -> R.string.standing_not_met
}

/** A number and its standing, as TalkBack hears a cell: "144, found". */
@StringRes
fun standingSaid(standing: NumberStanding?): Int = when (standing) {
    NumberStanding.FOUND -> R.string.standing_said_found
    NumberStanding.FOUND_WITH_HELP -> R.string.standing_said_found_with_help
    NumberStanding.MISSED -> R.string.standing_said_missed
    null -> R.string.standing_said_not_met
}
