package com.callbackdev.thatsthenumber.core.domain.scripts.script

import com.callbackdev.thatsthenumber.core.model.scripts.GameSetup
import com.callbackdev.thatsthenumber.core.model.scripts.Refusal
import com.callbackdev.thatsthenumber.core.model.scripts.Script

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
 * @property rowsBelow the number every row stays below, or null when a row may be any choice of
 *   primes (PLANNING.md §4.13, Open 19: the advanced level's rows stay below 100 000, so their value
 *   is never longer than five digits).
 */
class FactorsScript(override val keys: List<Int>, val rowsBelow: Long? = null) : NumberScript {
    init {
        require(keys.isNotEmpty() && keys.all(::isPrime)) { "the keys of Factors are primes" }
        require(keys.zipWithNext().all { (a, b) -> a < b }) { "the keys are ascending, each once" }
        require(rowsBelow == null || rowsBelow > 1) { "a bound leaves a row to play" }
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

    /**
     * With a bound, a row can still be finished below it: its product, times the smallest key for
     * each place left, is less than the bound. So a full row is below it, and a row being typed
     * never reaches a place where no key would do.
     */
    override fun allows(row: List<Int>, setup: GameSetup): Boolean {
        val bound = rowsBelow ?: return true
        var least = value(row)
        repeat(setup.tiles - row.size) { least = Math.multiplyExact(least, keys.first().toLong()) }
        return least < bound
    }

    /**
     * A key that would leave the row no way to stay below the bound is quiet, as a full row's keys
     * are: the row can only become a number the game can hide.
     */
    override fun type(typed: List<Int>, key: Int, setup: GameSetup): List<Int> {
        val next = super.type(typed, key, setup)
        return if (next.size > typed.size && !allows(next, setup)) typed else next
    }

    companion object {
        /** The daily's keys (PLANNING.md §4.1): the nine primes from 2 to 23. */
        val DAILY_KEYS: List<Int> = listOf(2, 3, 5, 7, 11, 13, 17, 19, 23)

        /** Factors as the daily plays it. */
        val DAILY: FactorsScript = FactorsScript(DAILY_KEYS)

        private fun isPrime(n: Int): Boolean = n >= 2 && (2..n).takeWhile { it * it <= n }.none { n % it == 0 }
    }
}
