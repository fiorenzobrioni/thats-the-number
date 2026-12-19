package com.callbackdev.thatsthenumber.core.model.scripts

/**
 * The three ways a number is written here (VISION §5, PLANNING.md §4.1), each a game of its own:
 * [FACTORS] by multiplying, its prime factors; [DIGITS] by position; [NUMERALS] by adding and
 * subtracting, its Roman numeral.
 *
 * In the order the daily shows them. A game is saved with its script's name: a name is never changed.
 */
enum class Script {
    FACTORS,
    DIGITS,
    NUMERALS,
}

/**
 * What a hidden number of Digits is known to be before the first row, and what every row must be
 * too (VISION §6, PLANNING.md §4.1): the script's spelling.
 *
 * In the order of the daily's week, Monday first, the easy ones before the hard (PLANNING.md §6.2).
 * A game is saved with its family's name: a name is never changed.
 *
 * @property multipleOf the number a member is a multiple of; null in the families that are not multiples.
 */
enum class Family(val multipleOf: Int? = null) {
    MULTIPLES_OF_9(9),
    MULTIPLES_OF_11(11),
    MULTIPLES_OF_7(7),
    TRIANGULAR,
    SQUARES,
    MULTIPLES_OF_13(13),
    PRIMES,
}
