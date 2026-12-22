package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.domain.facts.primeFactors

/**
 * How a number's divisors stand to one another, whole (PLANNING.md §7.29): what a grid asked by pieces.
 * 8 is a chain, 12 a ladder, 30 a cube, 36 a square net.
 *
 * @property columns the divisors by how many primes multiply to make each, from 1 to the number itself;
 *   a column from the smallest.
 * @property lines each divisor with every one that a single prime more makes. Any other multiple is
 *   reached by following them.
 * @property apart two that are not joined, neither dividing the other, the smallest such; null where
 *   each divides all those after it, on a power of one prime.
 */
data class DivisorNet(val columns: List<List<Int>>, val lines: List<Pair<Int, Int>>, val apart: Pair<Int, Int>?) {
    companion object {
        fun of(number: Int): DivisorNet {
            val divisors = Lattices.of(number).divisors
            val pairs = divisors.flatMapIndexed { at, first -> divisors.drop(at + 1).map { first to it } }
            return DivisorNet(
                columns = divisors.groupBy { primeFactors(it.toLong()).size }.toSortedMap().values.toList(),
                lines = pairs.filter { (first, second) ->
                    second % first == 0 && primeFactors((second / first).toLong()).size == 1
                },
                apart = pairs.firstOrNull { (first, second) -> second % first != 0 },
            )
        }
    }
}
