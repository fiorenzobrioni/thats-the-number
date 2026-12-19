package com.callbackdev.thatsthenumber.core.domain.facts

/**
 * The first of a number's facts (PLANNING.md §4.7): its prime factors with their repeats,
 * ascending, whatever primes they are. 20 230 is 2 · 5 · 7 · 17 · 17; 3969 is 3 · 3 · 3 · 3 · 7 · 7;
 * a prime is itself alone; 1 has none.
 *
 * It writes any number: under the number an end card shows, its factors (PLANNING.md §7.5).
 *
 * Exact, by trial division in whole numbers: quick for every number a game hides, and never wrong
 * for one that is not.
 *
 * @throws IllegalArgumentException for a number below 1, which has no factorisation.
 */
fun primeFactors(number: Long): List<Long> {
    require(number >= 1) { "$number has no prime factors" }
    val factors = ArrayList<Long>()
    var left = number
    var divisor = 2L
    // divisor <= left / divisor, and never divisor * divisor: the square of a large divisor overflows.
    while (divisor <= left / divisor) {
        while (left % divisor == 0L) {
            factors += divisor
            left /= divisor
        }
        divisor += if (divisor == 2L) 1 else 2
    }
    if (left > 1) factors += left
    return factors
}
