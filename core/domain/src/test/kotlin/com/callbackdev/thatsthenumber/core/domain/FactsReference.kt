package com.callbackdev.thatsthenumber.core.domain

import com.callbackdev.thatsthenumber.core.model.NumberFact

/**
 * What `tools/reference/facts.py` prints (python tools/reference/facts.py): the number's card
 * (PLANNING.md §4.7) computed a second way, in Python. `NumberCardTest` is pinned to these values:
 * when the two disagree the plan is read again, and neither is corrected to agree with the other.
 */
object FactsReference {
    /** How many numbers a fact holds for, and the sum of (place + 1) times each, ascending. */
    data class Pinned(val count: Int, val checksum: Long)

    /** Every fact from 1 to 999, the numbers the games end on; the unit counted in none. */
    val TO_999: Map<NumberFact, Pinned> =
        mapOf(
            NumberFact.PRIME to Pinned(168, 8850253L),
            NumberFact.SQUARE to Pinned(30, 235600L),
            NumberFact.CUBE to Pinned(8, 13308L),
            NumberFact.TRIANGULAR to Pinned(43, 489555L),
            NumberFact.FIBONACCI to Pinned(14, 32000L),
            NumberFact.POWER_OF_TWO to Pinned(9, 8194L),
            NumberFact.PERFECT to Pinned(3, 1550L),
            NumberFact.ABUNDANT to Pinned(245, 20292446L),
            NumberFact.PALINDROME to Pinned(99, 3314310L),
        )

    /** Every fact from 1 to 9999. */
    val TO_9999: Map<NumberFact, Pinned> =
        mapOf(
            NumberFact.PRIME to Pinned(1229, 4817461558L),
            NumberFact.SQUARE to Pinned(98, 24174150L),
            NumberFact.CUBE to Pinned(20, 863786L),
            NumberFact.TRIANGULAR to Pinned(139, 48703515L),
            NumberFact.FIBONACCI to Pinned(18, 290146L),
            NumberFact.POWER_OF_TWO to Pinned(13, 196610L),
            NumberFact.PERFECT to Pinned(4, 34062L),
            NumberFact.ABUNDANT to Pinned(2487, 20625439055L),
            NumberFact.PALINDROME to Pinned(189, 80929485L),
        )

    /** The deficient numbers, which no lens shows: to 999 and to 9999. */
    val DEFICIENT_TO_999 = Pinned(751, 187715724L)
    val DEFICIENT_TO_9999 = Pinned(7508, 187931601390L)

    /** The divisors' counts summed, and the sums of the divisors below each number, to 999 and 9999. */
    const val DIVISOR_COUNTS_TO_999: Long = 7053
    const val DIVISOR_COUNTS_TO_9999: Long = 93643
    const val ALIQUOTS_TO_999: Long = 321241
    const val ALIQUOTS_TO_9999: Long = 32236803

    /** Twenty cards whole, as the reference writes them. */
    val CARDS: List<String> = listOf(
        "1: unit, factors -, divisors 1 (below it add up to 0, deficient), roman I, binary 1",
        "2: prime, factors 2, divisors 2 (below it add up to 1, deficient), fibonacci 1 + 1, power_of_two 1, " +
            "roman II, binary 10",
        "6: composite, factors 2 * 3, divisors 4 (below it add up to 6, perfect), triangular 3, roman VI, " +
            "binary 110",
        "12: composite, factors 2^2 * 3, divisors 6 (below it add up to 16, abundant), roman XII, binary 1100",
        "28: composite, factors 2^2 * 7, divisors 6 (below it add up to 28, perfect), triangular 7, " +
            "roman XXVIII, binary 11100",
        "36: composite, factors 2^2 * 3^2, divisors 9 (below it add up to 55, abundant), square 6, " +
            "triangular 8, roman XXXVI, binary 100100",
        "60: composite, factors 2^2 * 3 * 5, divisors 12 (below it add up to 108, abundant), roman LX, " +
            "binary 111100",
        "64: composite, factors 2^6, divisors 7 (below it add up to 63, deficient), square 8, cube 4, " +
            "power_of_two 6, roman LXIV, binary 1000000",
        "144: composite, factors 2^4 * 3^2, divisors 15 (below it add up to 259, abundant), square 12, " +
            "fibonacci 55 + 89, roman CXLIV, binary 10010000",
        "360: composite, factors 2^3 * 3^2 * 5, divisors 24 (below it add up to 810, abundant), roman CCCLX, " +
            "binary 101101000",
        "496: composite, factors 2^4 * 31, divisors 10 (below it add up to 496, perfect), triangular 31, " +
            "roman CDXCVI, binary 111110000",
        "729: composite, factors 3^6, divisors 7 (below it add up to 364, deficient), square 27, cube 9, " +
            "roman DCCXXIX, binary 1011011001",
        "945: composite, factors 3^3 * 5 * 7, divisors 16 (below it add up to 975, abundant), roman CMXLV, " +
            "binary 1110110001",
        "997: prime, factors 997, divisors 2 (below it add up to 1, deficient), roman CMXCVII, binary 1111100101",
        "999: composite, factors 3^3 * 37, divisors 8 (below it add up to 521, deficient), palindrome, " +
            "roman CMXCIX, binary 1111100111",
        "1729: composite, factors 7 * 13 * 19, divisors 8 (below it add up to 511, deficient), " +
            "roman MDCCXXIX, binary 11011000001",
        "3999: composite, factors 3 * 31 * 43, divisors 8 (below it add up to 1633, deficient), " +
            "roman MMMCMXCIX, binary 111110011111",
        "4096: composite, factors 2^12, divisors 13 (below it add up to 4095, deficient), square 64, " +
            "cube 16, power_of_two 12, roman None, binary 1000000000000",
        "6174: composite, factors 2 * 3^2 * 7^3, divisors 24 (below it add up to 9426, abundant), " +
            "roman None, binary 1100000011110",
        "8128: composite, factors 2^6 * 127, divisors 14 (below it add up to 8128, perfect), triangular 127, " +
            "roman None, binary 1111111000000",
    )
}
