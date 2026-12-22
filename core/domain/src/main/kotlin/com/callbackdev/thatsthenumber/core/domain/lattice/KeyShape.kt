package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.domain.facts.primeFactors

/**
 * A number's divisors in its own shape (PLANNING.md §7.28; Open 89), for the keys and the notes' dots:
 * a prime alone, one row (1 2 4 8); two primes, a step to the right multiplies by the one it has more
 * of and a step down by the other (12 as 1 2 4 over 3 6 12), so that a key divides those to its right
 * and below it; three, the last one's rows (30 as 1 2 3 6 over 5 10 15 30), so that a key divides the
 * one below it.
 *
 * @property rows the divisors, row by row, every row as long as the others.
 */
data class KeyShape(val rows: List<List<Int>>) {
    val columns: Int get() = rows.first().size

    /** The divisors, row by row. */
    val order: List<Int> get() = rows.flatten()

    companion object {
        fun of(number: Int): KeyShape {
            val divisors = Lattices.of(number).divisors
            val times = primeFactors(number.toLong()).map { it.toInt() }.groupingBy { it }.eachCount()
            // The prime it has more of first, the smaller of two alike.
            val primes = times.keys.sortedWith(compareByDescending<Int> { times.getValue(it) }.thenBy { it })
            if (primes.size == 1) return KeyShape(listOf(divisors))
            // The rows are the powers of the second prime, or of the last of three.
            val prime = primes.last()
            val down = divisors.filter { d -> d == 1 || primeFactors(d.toLong()).all { it.toInt() == prime } }
            val across = divisors.filter { it % prime != 0 }
            return KeyShape(down.map { row -> across.map { it * row } })
        }
    }
}
