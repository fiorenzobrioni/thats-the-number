package com.callbackdev.thatsthenumber.core.domain.scripts.daily

import com.callbackdev.thatsthenumber.core.domain.scripts.Reference
import com.callbackdev.thatsthenumber.core.domain.scripts.script.FactorsScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.Roman
import com.callbackdev.thatsthenumber.core.domain.scripts.script.contains
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test

class PoolsTest {
    /** Every pool with the line the reference prints for it. */
    private val pools: Map<String, Pair<Pool, Reference.PoolLine>> =
        mapOf("Factors" to (Pools.factors to Reference.FACTORS), "Numerals" to (Pools.numerals to Reference.NUMERALS)) +
            Family.entries.associate { "Digits, $it" to (Pools.digits(it) to Reference.DIGITS.getValue(it)) }

    @Test
    fun `there are nine pools, and every family of Digits has its own`() {
        assertThat(pools).hasSize(9)
        assertThat(Reference.DIGITS.keys).containsExactlyElementsIn(Family.entries)
    }

    @Test
    fun `every pool has the count and the ends the reference prints`() {
        for ((name, pair) in pools) {
            val (pool, line) = pair
            assertWithMessage(name).that(pool.size).isEqualTo(line.size)
            assertWithMessage(name).that(pool.numbers).hasSize(line.size)
            assertWithMessage(name).that(pool.numbers.first()).isEqualTo(line.least)
            assertWithMessage(name).that(pool.numbers.last()).isEqualTo(line.most)
        }
    }

    @Test
    fun `every pool is in ascending order, each number once`() {
        for ((name, pair) in pools) {
            assertWithMessage(name).that(pair.first.numbers).isInStrictOrder()
        }
    }

    @Test
    fun `every order starts with the five numbers the reference prints`() {
        for ((name, pair) in pools) {
            val (pool, line) = pair
            assertWithMessage(name).that(pool.order.take(5)).isEqualTo(line.starts)
        }
    }

    @Test
    fun `every order has the checksum the reference prints`() {
        for ((name, pair) in pools) {
            val (pool, line) = pair
            assertWithMessage(name).that(Reference.checksum(pool.order)).isEqualTo(line.checksum)
        }
    }

    @Test
    fun `an order is its pool, every number once, in another order`() {
        for ((name, pair) in pools) {
            val pool = pair.first
            assertWithMessage(name).that(pool.order).containsExactlyElementsIn(pool.numbers)
            assertWithMessage(name).that(pool.order).isNotEqualTo(pool.numbers)
        }
    }

    @Test
    fun `an order is computed once and kept`() {
        assertThat(Pools.factors.order).isSameInstanceAs(Pools.factors.order)
        assertThat(Pools.factors).isSameInstanceAs(Pools.factors)
        assertThat(Pools.digits(Family.PRIMES)).isSameInstanceAs(Pools.digits(Family.PRIMES))
        assertThat(Pools.digits(Family.PRIMES).order).isSameInstanceAs(Pools.digits(Family.PRIMES).order)
    }

    @Test
    fun `Factors' pool is every product of five primes from 2 to 23 below 100 000`() {
        // Made again the slow way: every number below the cap, kept when it has five factors, all keys.
        val keys = FactorsScript.DAILY_KEYS
        val expected = (2L until Pools.FACTORS_BELOW).filter { number ->
            var left = number
            var count = 0
            for (prime in keys) {
                while (left % prime == 0L) {
                    left /= prime
                    count++
                }
            }
            left == 1L && count == Pools.FACTORS_TILES
        }
        assertThat(Pools.factors.numbers).isEqualTo(expected)
        assertThat(Pools.FACTORS_BELOW).isEqualTo(100_000)
        // The smallest is 2⁵; the largest has five digits.
        assertThat(Pools.factors.numbers.first()).isEqualTo(32)
        assertThat(Pools.factors.numbers.last()).isLessThan(100_000)
    }

    @Test
    fun `the pools of Digits are the four-digit members of their families`() {
        for (family in Family.entries) {
            val expected = (1000L..9999L).filter { it in family }
            assertWithMessage("$family").that(Pools.digits(family).numbers).isEqualTo(expected)
        }
    }

    @Test
    fun `Numerals' pool is every number whose numeral has five, six or seven letters`() {
        val expected = (1L..3999L).filter { Roman.write(it).size in 5..7 }
        assertThat(Pools.numerals.numbers).isEqualTo(expected)
        assertThat(Pools.NUMERALS_TILES).isEqualTo(5..7)
        // 18 is XVIII and 3990 is MMMCMXC.
        assertThat(Roman.text(Roman.write(Pools.numerals.numbers.first()))).isEqualTo("XVIII")
        assertThat(Roman.text(Roman.write(Pools.numerals.numbers.last()))).isEqualTo("MMMCMXC")
    }

    @Test
    fun `an order is taken round and round - after the last number comes the first again`() {
        val pool = Pools.factors
        assertThat(pool.at(0)).isEqualTo(pool.order.first())
        assertThat(pool.at(802)).isEqualTo(pool.order.last())
        assertThat(pool.at(803)).isEqualTo(pool.order.first())
        assertThat(pool.at(803L * 1_000_000 + 4)).isEqualTo(pool.order[4])
        assertThat(pool.at(Long.MAX_VALUE)).isIn(pool.numbers)
        assertThrows(IllegalArgumentException::class.java) { pool.at(-1) }
    }

    @Test
    fun `a pool is kept ascending however it is given, and holds each number once`() {
        val pool = Pool(1, listOf(5, 3, 9, 1))
        assertThat(pool.numbers).containsExactly(1L, 3L, 5L, 9L).inOrder()
        assertThat(pool.order).containsExactly(1L, 3L, 5L, 9L)
        assertThat(Pool(1, listOf(9, 5, 1, 3)).order).isEqualTo(pool.order)
        assertThrows(IllegalArgumentException::class.java) { Pool(1, emptyList()) }
        assertThrows(IllegalArgumentException::class.java) { Pool(1, listOf(3, 5, 3)) }
    }
}
