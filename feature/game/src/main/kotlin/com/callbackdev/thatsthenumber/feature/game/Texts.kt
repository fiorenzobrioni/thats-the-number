package com.callbackdev.thatsthenumber.feature.game

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import com.callbackdev.thatsthenumber.core.designsystem.words.factorsHidden
import com.callbackdev.thatsthenumber.core.designsystem.words.familySentence
import com.callbackdev.thatsthenumber.core.designsystem.words.levelName
import com.callbackdev.thatsthenumber.core.designsystem.words.numberFormat
import com.callbackdev.thatsthenumber.core.designsystem.words.numeralHidden
import com.callbackdev.thatsthenumber.core.designsystem.words.scriptName
import com.callbackdev.thatsthenumber.core.domain.scripts.script.Membership
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.Mark
import com.callbackdev.thatsthenumber.core.model.scripts.Script

@StringRes
internal fun markName(mark: Mark): Int = when (mark) {
    Mark.RIGHT -> R.string.mark_right
    Mark.ELSEWHERE -> R.string.mark_elsewhere
    Mark.ABSENT -> R.string.mark_absent
}

/**
 * The page's line (PLANNING.md §7.14): a daily, "Factors · #12"; a practice replay, "Factors · #12 ·
 * practice"; a free game, "Factors · Advanced"; each with "· Hard" at its end in Hard.
 */
@Composable
internal fun lineText(state: GameUiState): String {
    val name = stringResource(scriptName(state.script))
    val line = when (val number = state.dailyNumber) {
        null -> stringResource(R.string.game_line_free, name, stringResource(levelName(state.level)))

        else -> if (state.practice) {
            stringResource(R.string.game_line_practice, name, number)
        } else {
            stringResource(R.string.game_daily_eyebrow, name, number)
        }
    }
    return if (state.hard) stringResource(R.string.game_line_hard, line) else line
}

/** What is hidden, one sentence (PLANNING.md §7.3, §7.14). */
@Composable
internal fun hiddenText(hidden: HiddenUi): String = when (hidden) {
    is HiddenUi.Factors -> factorsHidden(hidden.level, hidden.below)
    is HiddenUi.Numerals -> numeralHidden(hidden.letters)
    is HiddenUi.Digits -> familySentence(hidden.family)
}

/** A key as TalkBack reads it: its symbol, and its mark when it has one ("7, elsewhere"). */
@Composable
internal fun keyLabel(key: KeyUi): String =
    key.mark?.let { stringResource(R.string.key_mark, key.symbol, stringResource(markName(it))) } ?: key.symbol

/**
 * A row played as TalkBack reads it, one sentence, its value last (PLANNING.md §7.7):
 * "2, right place. 2, not in the number. 3, right place. 5, not in the number. 7, elsewhere. 420."
 */
@Composable
internal fun rowSentence(row: RowUi, withValue: Boolean): String {
    val resources = LocalResources.current
    val tiles = row.symbols.indices.joinToString(" ") { i ->
        resources.getString(R.string.row_tile, row.symbols[i], resources.getString(markName(row.marks[i])))
    }
    // In Digits the row is the number: nothing is said twice, as nothing is written twice.
    if (!withValue) return tiles
    return "$tiles ${stringResource(R.string.row_item, numberFormat().format(row.value))}"
}

/**
 * The row being typed as TalkBack reads it, and is told it as it changes (PLANNING.md §7.7): where
 * the player stands ("Row 3 of 6"), then the symbols one by one and what they read as so far.
 */
@Composable
internal fun typingSentence(typing: TypingUi, withValue: Boolean, row: Int, attempts: Int): String {
    if (typing.symbols.isEmpty()) return stringResource(R.string.row_waiting, row, attempts)
    val resources = LocalResources.current
    val symbols = typing.symbols.joinToString(" ") { resources.getString(R.string.row_item, it) }
    val typed = typing.value?.takeIf { withValue }?.let { value ->
        "$symbols ${stringResource(R.string.row_item, numberFormat().format(value))}"
    } ?: symbols
    return stringResource(R.string.row_typing, row, attempts, typed)
}

/** The line above the keyboard: why the row was refused (PLANNING.md §7.3, §7.8). */
@Composable
internal fun refusalText(refusal: RefusalUi): String {
    val numbers = numberFormat()
    return when (refusal) {
        is RefusalUi.NotStandard -> stringResource(R.string.refusal_not_standard, refusal.typed, refusal.written)

        is RefusalUi.OutOfRange ->
            stringResource(R.string.refusal_out_of_range, refusal.numeral, numbers.format(refusal.number))

        is RefusalUi.MustBeAt -> {
            val (ordinals, sentence) = when (refusal.script) {
                Script.FACTORS -> R.array.ordinals_factor to R.string.refusal_place_factor
                Script.DIGITS -> R.array.ordinals_digit to R.string.refusal_place_digit
                Script.NUMERALS -> R.array.ordinals_letter to R.string.refusal_place_letter
            }
            // An ordinal word, never a number with a suffix: a row has nine places at the most.
            val place = stringArrayResource(ordinals)[refusal.position]
            stringResource(sentence, place, refusal.symbol)
        }

        is RefusalUi.MustHold -> {
            val sentence = when (refusal.script) {
                Script.FACTORS -> R.plurals.refusal_hold_factor
                Script.DIGITS -> R.plurals.refusal_hold_digit
                Script.NUMERALS -> R.plurals.refusal_hold_letter
            }
            pluralStringResource(sentence, refusal.times, refusal.times, refusal.symbol)
        }

        is RefusalUi.NotInFamily -> {
            val number = numbers.format(refusal.number)
            val near = listOfNotNull(refusal.below, refusal.above).map { memberText(it) }
            check(near.isNotEmpty()) { "a family with no member to name" }
            val both = near.size == 2
            when (refusal.family) {
                Family.TRIANGULAR -> if (both) {
                    stringResource(R.string.refusal_triangular_both, number, near[0], near[1])
                } else {
                    stringResource(R.string.refusal_triangular_one, number, near[0])
                }

                Family.SQUARES -> if (both) {
                    stringResource(R.string.refusal_square_both, number, near[0], near[1])
                } else {
                    stringResource(R.string.refusal_square_one, number, near[0])
                }

                Family.PRIMES -> if (both) {
                    stringResource(R.string.refusal_prime_both, number, near[0], near[1])
                } else {
                    stringResource(R.string.refusal_prime_one, number, near[0])
                }

                Family.MULTIPLES_OF_9, Family.MULTIPLES_OF_11, Family.MULTIPLES_OF_7, Family.MULTIPLES_OF_13 -> {
                    val divisor = divisorOf(refusal.family)
                    if (both) {
                        stringResource(R.string.refusal_multiple_both, number, divisor, near[0], near[1])
                    } else {
                        stringResource(R.string.refusal_multiple_one, number, divisor, near[0])
                    }
                }
            }
        }
    }
}

/**
 * A member of a family written so that it shows why it belongs (PLANNING.md §4.1): a multiple as
 * its product, a square as its root, a triangular number as its sum, a prime alone.
 */
@Composable
private fun memberText(member: MemberUi): String {
    val numbers = numberFormat()
    val number = numbers.format(member.number)
    return when (val why = member.membership) {
        is Membership.Multiple -> stringResource(R.string.member_multiple, number, why.of, numbers.format(why.times))
        is Membership.Square -> stringResource(R.string.member_square, number, numbers.format(why.root))
        is Membership.Triangular -> stringResource(R.string.member_triangular, number, numbers.format(why.last))
        Membership.Prime -> number
    }
}

private fun divisorOf(family: Family): Int = checkNotNull(family.multipleOf) { "$family is not a family of multiples" }
