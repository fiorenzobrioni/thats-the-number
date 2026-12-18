package com.callbackdev.thatsthenumber.core.domain.script

import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.Refusal
import com.callbackdev.thatsthenumber.core.model.Script

/**
 * Factors (VISION §6, PLANNING.md §4.1): a number written by multiplying, as its prime factors with
 * their repeats, in ascending order. The keyboard has primes, not digits.
 *
 * Any choice of primes is a number, so a full row is never refused: there is no wrong word here.
 * The row is kept ascending while it is typed, so two orders of typing are one row, and a tile's
 * place is a clue of its own (a 7 that is elsewhere, and not at the end, says the last prime is
 * greater than 7).
 *
 * @property keys the primes of the level, ascending.
 */
class FactorsScript(override val keys: List<Int>) : NumberScript {
    init {
        require(keys.isNotEmpty() && keys.all(::isPrime)) { "the keys of Factors are primes" }
        require(keys.zipWithNext().all { (a, b) -> a < b }) { "the keys are ascending, each once" }
    }

    override val script: Script get() = Script.FACTORS

    /**
     * The prime factors of [number] with their repeats, ascending: 1386 is 2 · 3 · 3 · 7 · 11.
     *
     * @throws IllegalArgumentException when the number has a prime factor that is not a key, or is
     *   below 2 and has none.
     */
    override fun spell(number: Long): List<Int> {
        require(number >= 2) { "$number has no prime factors" }
        val factors = ArrayList<Int>()
        var left = number
        for (prime in keys) {
            while (left % prime == 0L) {
                factors += prime
                left /= prime
            }
        }
        require(left == 1L) { "$number has a prime factor that is not a key" }
        return factors
    }

    /**
     * The product of the [row]'s primes, 1 for an empty row. A `Long`: six tiles of the largest
     * level's largest prime, 47⁶, are 10 779 215 329.
     *
     * @throws ArithmeticException when the product is more than a `Long` holds, which no row of a
     *   level can be: a wrong number is never shown in its place.
     */
    override fun value(row: List<Int>): Long =
        row.fold(1L) { product, prime -> Math.multiplyExact(product, prime.toLong()) }

    /** Nothing is refused but a row that is not full. */
    override fun check(row: List<Int>, setup: GameSetup): Refusal? =
        if (row.size < setup.tiles) Refusal.Incomplete else null

    /** A key enters at its place among the tiles already there: 7, 2, 3 reads 2 · 3 · 7. */
    override fun arrange(typed: List<Int>): List<Int> = typed.sorted()

    companion object {
        /** The daily's keys (PLANNING.md §4.1): the nine primes from 2 to 23. */
        val DAILY_KEYS: List<Int> = listOf(2, 3, 5, 7, 11, 13, 17, 19, 23)

        /** Factors as the daily plays it. */
        val DAILY: FactorsScript = FactorsScript(DAILY_KEYS)

        private fun isPrime(n: Int): Boolean = n >= 2 && (2..n).takeWhile { it * it <= n }.none { n % it == 0 }
    }
}
