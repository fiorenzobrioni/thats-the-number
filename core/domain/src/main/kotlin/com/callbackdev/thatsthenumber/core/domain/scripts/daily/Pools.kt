package com.callbackdev.thatsthenumber.core.domain.scripts.daily

import com.callbackdev.thatsthenumber.core.domain.daily.SeededRandom
import com.callbackdev.thatsthenumber.core.domain.scripts.script.FactorsScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.Roman
import com.callbackdev.thatsthenumber.core.domain.scripts.script.members
import com.callbackdev.thatsthenumber.core.model.scripts.Family

/**
 * Every number a script can hide in the daily, computed from its rule (PLANNING.md §4.6, §6.1), and
 * the order the days take them in. Nothing is listed by hand and nothing is shipped: an order is its
 * pool, its [seed] and one shuffle, pinned by the tests.
 *
 * @property numbers the pool in ascending order, each number once.
 */
class Pool(val seed: Long, numbers: List<Long>) {
    val numbers: List<Long> = numbers.sorted()

    init {
        require(this.numbers.isNotEmpty()) { "a pool has a number" }
        require(this.numbers.zipWithNext().all { (a, b) -> a < b }) { "a pool has each number once" }
    }

    val size: Int get() = numbers.size

    /** The pool shuffled with its seed. Computed when first asked for, then kept. */
    val order: List<Long> by lazy { SeededRandom(seed).shuffled(this.numbers) }

    /**
     * The order's number at a [turn] counted from 0, the order taken round and round: after the
     * pool's last number comes its first again.
     */
    fun at(turn: Long): Long {
        require(turn >= 0) { "a turn is counted from 0" }
        return order[(turn % size).toInt()]
    }
}

/**
 * The daily's nine pools (PLANNING.md §6.1): one for Factors, one for each family of Digits, one
 * for Numerals. The seeds are arbitrary and belong to the orders: one that changed would change
 * every day's number.
 */
object Pools {
    /** Factors hides five primes. */
    const val FACTORS_TILES: Int = 5

    /**
     * Factors hides a number below this (the owner, PLANNING.md §15, Open 14): five digits at the
     * most, a number that can still be read. An attempt may be any five primes all the same.
     */
    const val FACTORS_BELOW: Long = 100_000

    /** Digits hides four digits. */
    const val DIGITS_TILES: Int = 4

    /** Numerals hides a numeral of five, six or seven letters. */
    val NUMERALS_TILES: IntRange = 5..7

    private const val FACTORS_SEED = 101L
    private const val NUMERALS_SEED = 301L

    /** The products of five primes from 2 to 23, repeats allowed, below [FACTORS_BELOW]. */
    val factors: Pool by lazy {
        Pool(FACTORS_SEED, products(FactorsScript.DAILY_KEYS, FACTORS_TILES, FACTORS_BELOW))
    }

    /** The numbers from 1 to 3999 whose numeral has five, six or seven letters. */
    val numerals: Pool by lazy {
        Pool(NUMERALS_SEED, numerals(NUMERALS_TILES))
    }

    private val digits: Map<Family, Lazy<Pool>> =
        Family.entries.associateWith { family -> lazy { Pool(seedOf(family), family.members(DIGITS_TILES)) } }

    /** The four-digit members of [family]. */
    fun digits(family: Family): Pool = digits.getValue(family).value

    /** Written out family by family: a seed belongs to its order, not to a place in a list. */
    private fun seedOf(family: Family): Long = when (family) {
        Family.MULTIPLES_OF_9 -> 201
        Family.MULTIPLES_OF_11 -> 202
        Family.MULTIPLES_OF_7 -> 203
        Family.TRIANGULAR -> 204
        Family.SQUARES -> 205
        Family.MULTIPLES_OF_13 -> 206
        Family.PRIMES -> 207
    }

    /**
     * Every product of [count] of the [primes], repeats allowed, that is below [below] (all of them,
     * when there is no bound). Each is made once: the primes are taken in ascending order, and a
     * number has one factorisation.
     */
    internal fun products(primes: List<Int>, count: Int, below: Long? = null): List<Long> {
        val found = ArrayList<Long>()

        fun extend(product: Long, from: Int, left: Int) {
            if (left == 0) {
                found += product
                return
            }
            for (i in from until primes.size) {
                val next = Math.multiplyExact(product, primes[i].toLong())
                // A product only grows, and the primes ascend: once this one is too much, so is
                // every later one.
                if (below != null && next >= below) break
                extend(next, i, left - 1)
            }
        }
        extend(1, 0, count)
        return found
    }

    /** The numbers from 1 to 3999 whose standard numeral has one of these lengths. */
    internal fun numerals(letters: IntRange): List<Long> = (Roman.MIN..Roman.MAX).filter {
        Roman.write(it).size in
            letters
    }
}
