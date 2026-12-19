package com.callbackdev.thatsthenumber.core.domain.scripts.script

import com.callbackdev.thatsthenumber.core.model.scripts.Family
import kotlin.math.sqrt

/**
 * Why a number belongs to its family, as the page writes it beside a neighbour (PLANNING.md §4.1):
 * a multiple as its product, a square as its root, a triangular number as its sum, a prime alone.
 */
sealed interface Membership {
    /** The number is [of] × [times]: 3003 = 11 × 273. */
    data class Multiple(val of: Int, val times: Long) : Membership

    /** The number is [root]²: 3025 = 55². */
    data class Square(val root: Long) : Membership

    /** The number is 1 + 2 + … + [last]: 3003 = 1 + 2 + … + 77. */
    data class Triangular(val last: Long) : Membership

    /** A prime has nothing to show but itself. */
    data object Prime : Membership
}

/**
 * A family's members nearest to a number that is not one, with a given count of digits: the one
 * just [below] and the one just [above]. Either is missing at an end of the family.
 */
data class Neighbours(val below: Long?, val above: Long?)

/**
 * Why [number] is in this family, or null when it is not. Every family is of positive numbers.
 *
 * Exact for every number: an answer is computed in whole numbers, never in fractions, and where a
 * `Long` could not hold the arithmetic (a triangular number beyond 10¹⁸) it throws
 * [ArithmeticException] instead of answering.
 */
fun Family.membership(number: Long): Membership? {
    if (number < 1) return null
    return when (this) {
        Family.MULTIPLES_OF_9, Family.MULTIPLES_OF_11, Family.MULTIPLES_OF_7, Family.MULTIPLES_OF_13 ->
            divisor.takeIf { number % it == 0L }?.let { Membership.Multiple(it, number / it) }

        Family.TRIANGULAR ->
            triangularIndex(number).takeIf { triangular(it) == number }?.let(Membership::Triangular)

        Family.SQUARES -> floorRoot(number).takeIf { it * it == number }?.let(Membership::Square)

        Family.PRIMES -> Membership.Prime.takeIf { isPrime(number) }
    }
}

/** Whether [number] is in this family: `3025 in Family.SQUARES`. */
operator fun Family.contains(number: Long): Boolean = membership(number) != null

/**
 * The members with [digits] digits just below and just above [number] (PLANNING.md §4.1): what a
 * refusal teaches. A member's own neighbours are the members on its two sides, never itself.
 *
 * A number with fewer digits has no member below and the family's first of that length above, and
 * the other way round for a number with more.
 */
fun Family.nearest(number: Long, digits: Int): Neighbours {
    val range = rangeOf(digits)
    // A number outside the length asked for is as good as the one just outside it, on its side.
    val from = number.coerceIn(range.first - 1, range.last + 1)
    val below = atMost(from - 1)?.takeIf { it >= range.first }
    val above = atLeast(from + 1).takeIf { it <= range.last }
    return Neighbours(below, above)
}

/** Every member with [digits] digits, ascending: a pool of Digits (PLANNING.md §6.1). */
fun Family.members(digits: Int): List<Long> {
    val range = rangeOf(digits)
    return generateSequence(atLeast(range.first)) { atLeast(it + 1) }.takeWhile { it <= range.last }.toList()
}

/** The largest member that is [limit] at the most, or null below the family's first. */
private fun Family.atMost(limit: Long): Long? {
    if (limit < 1) return null
    return when (this) {
        Family.MULTIPLES_OF_9, Family.MULTIPLES_OF_11, Family.MULTIPLES_OF_7, Family.MULTIPLES_OF_13 ->
            (limit - limit % divisor).takeIf { it > 0 }

        Family.TRIANGULAR -> triangular(triangularIndex(limit))

        Family.SQUARES -> floorRoot(limit).let { it * it }

        Family.PRIMES -> generateSequence(limit) { it - 1 }.takeWhile { it >= FIRST_PRIME }.firstOrNull(::isPrime)
    }
}

/** The smallest member that is [limit] at the least. Every family goes on for ever, so there is one. */
private fun Family.atLeast(limit: Long): Long {
    val from = maxOf(limit, 1)
    return when (this) {
        Family.MULTIPLES_OF_9, Family.MULTIPLES_OF_11, Family.MULTIPLES_OF_7, Family.MULTIPLES_OF_13 ->
            (from + divisor - 1) / divisor * divisor

        // The member after the last one below `from`: the first, when there is none below.
        Family.TRIANGULAR -> triangular(if (from == 1L) 1 else triangularIndex(from - 1) + 1)

        Family.SQUARES -> (if (from == 1L) 1 else floorRoot(from - 1) + 1).let { it * it }

        Family.PRIMES -> generateSequence(maxOf(from, FIRST_PRIME)) { it + 1 }.first(::isPrime)
    }
}

/** What a family of multiples is of. Asked only of those four. */
private val Family.divisor: Int get() = checkNotNull(multipleOf) { "$this is not a family of multiples" }

private const val FIRST_PRIME = 2L

/**
 * The most digits a family is asked about: far more than a row holds, and few enough for every
 * answer, a prime's too, to be exact and quick.
 */
private const val MOST_DIGITS = 9

/** The numbers with [digits] digits. One digit starts at 1: no family holds 0. */
private fun rangeOf(digits: Int): LongRange {
    require(digits in 1..MOST_DIGITS) { "a number of $digits digits is not a row" }
    var first = 1L
    repeat(digits - 1) { first *= 10 }
    return first..(first * 10 - 1)
}

/**
 * The whole root of a positive [n]: the largest r with r² ≤ n. The floating-point root is only the
 * first guess; it is settled with divisions, which cannot overflow.
 */
private fun floorRoot(n: Long): Long {
    var root = sqrt(n.toDouble()).toLong()
    while (root > n / root) root--
    while (root + 1 <= n / (root + 1)) root++
    return root
}

/** 1 + 2 + … + [last]. */
private fun triangular(last: Long): Long = if (last % 2 == 0L) last / 2 * (last + 1) else (last + 1) / 2 * last

/**
 * How many whole steps of the sum 1 + 2 + … fit in a positive [n]: the largest k with
 * k(k + 1)/2 ≤ n, from (2k + 1)² ≤ 8n + 1.
 */
private fun triangularIndex(n: Long): Long = (floorRoot(Math.addExact(Math.multiplyExact(8L, n), 1L)) - 1) / 2

private fun isPrime(n: Long): Boolean {
    if (n < FIRST_PRIME) return false
    var divisor = FIRST_PRIME
    // `divisor <= n / divisor`, not `divisor * divisor <= n`: the product could overflow.
    while (divisor <= n / divisor) {
        if (n % divisor == 0L) return false
        divisor++
    }
    return true
}
