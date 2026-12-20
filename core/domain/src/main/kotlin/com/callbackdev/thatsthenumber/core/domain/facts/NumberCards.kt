package com.callbackdev.thatsthenumber.core.domain.facts

import com.callbackdev.thatsthenumber.core.model.Abundance
import com.callbackdev.thatsthenumber.core.model.FibonacciPair
import com.callbackdev.thatsthenumber.core.model.NumberCard
import com.callbackdev.thatsthenumber.core.model.NumberKind

/**
 * The number's card (PLANNING.md §4.7): what is true of [n], each fact with what shows it true.
 * Exact for any number of 1 or more that an `Int` holds, in whole numbers, a sum kept in a `Long`;
 * its tests walk every number from 1 to 9999 against `tools/reference/facts.py`.
 *
 * The unit lists no class: every one holds of it trivially, and its kind says what it is.
 *
 * @throws IllegalArgumentException for a number below 1.
 */
fun NumberCard.Companion.of(n: Int): NumberCard {
    require(n >= 1) { "$n has no card" }
    val divisors = divisorsOf(n)
    val aliquot = divisors.sumOf { it.toLong() } - n
    val unit = n == 1
    return NumberCard(
        number = n,
        kind = when {
            unit -> NumberKind.UNIT
            divisors.size == 2 -> NumberKind.PRIME
            else -> NumberKind.COMPOSITE
        },
        factors = primeFactors(n.toLong()).map { it.toInt() },
        divisors = divisors,
        aliquot = aliquot,
        abundance = when {
            aliquot == n.toLong() -> Abundance.PERFECT
            aliquot > n -> Abundance.ABUNDANT
            else -> Abundance.DEFICIENT
        },
        square = if (unit) null else root(n, 2),
        cube = if (unit) null else root(n, 3),
        triangular = if (unit) null else triangularIndex(n),
        fibonacci = if (unit) null else fibonacciPair(n),
        powerOfTwo = if (unit || (n and (n - 1)) != 0) null else Integer.numberOfTrailingZeros(n),
        palindrome = isPalindrome(n),
        roman = roman(n),
        binary = Integer.toBinaryString(n),
    )
}

/** Every divisor of [n], ascending: the small ones up to its square root, then their partners. */
private fun divisorsOf(n: Int): List<Int> {
    val small = ArrayList<Int>()
    val large = ArrayList<Int>()
    var d = 1
    // d <= n / d, never d * d: the square of a large d passes an Int.
    while (d <= n / d) {
        if (n % d == 0) {
            small += d
            if (d != n / d) large += n / d
        }
        d++
    }
    return small + large.asReversed()
}

/** The whole number r with r^[power] == [n], or null. */
private fun root(n: Int, power: Int): Int? {
    var r = 1L
    while (pow(r + 1, power) <= n) r++
    return r.toInt().takeIf { pow(r, power) == n.toLong() }
}

private fun pow(base: Long, power: Int): Long {
    var out = 1L
    repeat(power) { out *= base }
    return out
}

/** The k with 1 + 2 + … + k == [n], or null. */
private fun triangularIndex(n: Int): Int? {
    var k = 0L
    var sum = 0L
    while (sum < n) {
        k++
        sum += k
    }
    return k.toInt().takeIf { sum == n.toLong() }
}

/** The two Fibonacci numbers before [n] when it is one past 1 (1, 1, 2, 3, 5…), or null. */
private fun fibonacciPair(n: Int): FibonacciPair? {
    var a = 1L
    var b = 1L
    while (a + b < n) {
        val next = a + b
        a = b
        b = next
    }
    return if (a + b == n.toLong()) FibonacciPair(a.toInt(), b.toInt()) else null
}

private val NUMERALS = listOf(
    1000 to "M", 900 to "CM", 500 to "D", 400 to "CD", 100 to "C", 90 to "XC",
    50 to "L", 40 to "XL", 10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I",
)

/** The standard subtractive numeral of [n], from 1 to 3999; null past it. */
private fun roman(n: Int): String? {
    if (n !in 1..3999) return null
    var left = n
    return buildString {
        for ((value, letters) in NUMERALS) {
            while (left >= value) {
                append(letters)
                left -= value
            }
        }
    }
}
