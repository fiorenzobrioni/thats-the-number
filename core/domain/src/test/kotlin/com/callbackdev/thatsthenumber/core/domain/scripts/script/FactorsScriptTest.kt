package com.callbackdev.thatsthenumber.core.domain.scripts.script

import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Pools
import com.callbackdev.thatsthenumber.core.domain.scripts.setup
import com.callbackdev.thatsthenumber.core.model.scripts.Refusal
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test

class FactorsScriptTest {
    private val factors = FactorsScript.DAILY

    /** A game of five tiles: 1386 = 2 · 3 · 3 · 7 · 11, the vision's own example. */
    private val game = setup(Script.FACTORS, 1386)

    /** The largest level's keys (VISION §9): the fifteen primes up to 47. */
    private val advanced = FactorsScript(listOf(2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37, 41, 43, 47))

    private fun typed(vararg keys: Int): List<Int> = keys.fold(emptyList()) { typed, key ->
        factors.type(typed, key, game)
    }

    @Test
    fun `the daily's keys are the nine primes from 2 to 23`() {
        assertThat(factors.script).isEqualTo(Script.FACTORS)
        assertThat(factors.keys).containsExactly(2, 3, 5, 7, 11, 13, 17, 19, 23).inOrder()
        assertThat(NumberScript.daily(Script.FACTORS)).isSameInstanceAs(factors)
        assertThat(NumberScript.of(game)).isSameInstanceAs(factors)
    }

    @Test
    fun `a number is spelled as its prime factors with their repeats, ascending`() {
        assertThat(factors.spell(1386)).containsExactly(2, 3, 3, 7, 11).inOrder()
        assertThat(factors.spell(420)).containsExactly(2, 2, 3, 5, 7).inOrder()
        assertThat(factors.spell(20_230)).containsExactly(2, 5, 7, 17, 17).inOrder()
        assertThat(factors.spell(32)).containsExactly(2, 2, 2, 2, 2).inOrder()
        assertThat(factors.spell(6_436_343)).containsExactly(23, 23, 23, 23, 23).inOrder()
        assertThat(factors.spell(84)).containsExactly(2, 2, 3, 7).inOrder()
        assertThat(factors.spell(23)).containsExactly(23)
    }

    @Test
    fun `a number with a prime that is not a key, or with no prime at all, is not spelled`() {
        for (number in listOf(29L, 58L, 2L * 3 * 5 * 7 * 29, 1L, 0L, -6L)) {
            assertThrows(IllegalArgumentException::class.java) { factors.spell(number) }
        }
    }

    @Test
    fun `a row's value is the product of its primes, while it is typed too`() {
        assertThat(factors.value(listOf(2, 2, 3, 5, 7))).isEqualTo(420)
        assertThat(factors.value(listOf(2, 3, 3, 7, 11))).isEqualTo(1386)
        // The product changes with every key: 2, then 2 · 3, then 2 · 3 · 7.
        assertThat(factors.value(emptyList())).isEqualTo(1)
        assertThat(factors.value(listOf(2))).isEqualTo(2)
        assertThat(factors.value(listOf(2, 3))).isEqualTo(6)
        assertThat(factors.value(listOf(2, 3, 7))).isEqualTo(42)
        // The daily's largest row is more than five digits: an attempt may be any five primes.
        assertThat(factors.value(listOf(23, 23, 23, 23, 23))).isEqualTo(6_436_343)
    }

    @Test
    fun `the product does not overflow at the largest level - six tiles of 47`() {
        // 47⁶ is past an Int (2 147 483 647) and well inside a Long.
        assertThat(advanced.value(listOf(47, 47, 47, 47, 47, 47))).isEqualTo(10_779_215_329L)
        assertThat(advanced.spell(10_779_215_329L)).containsExactly(47, 47, 47, 47, 47, 47).inOrder()
    }

    @Test
    fun `a product no Long holds is an error, never a wrong number`() {
        assertThrows(ArithmeticException::class.java) { advanced.value(List(12) { 47 }) }
    }

    @Test
    fun `keys typed out of order enter at their place - 7, 2, 3 reads 2, 3, 7`() {
        val keys = typed(7, 2, 3)
        // The keys are kept as they were typed, for Delete; the row is drawn in order.
        assertThat(keys).containsExactly(7, 2, 3).inOrder()
        assertThat(factors.arrange(keys)).containsExactly(2, 3, 7).inOrder()
        assertThat(factors.arrange(typed(7))).containsExactly(7)
        assertThat(factors.arrange(typed(7, 2))).containsExactly(2, 7).inOrder()
        assertThat(factors.arrange(emptyList())).isEmpty()
    }

    @Test
    fun `the same number typed in two orders is one row`() {
        val one = factors.arrange(typed(11, 3, 7, 2, 3))
        val other = factors.arrange(typed(3, 2, 3, 11, 7))
        assertThat(one).isEqualTo(other)
        assertThat(one).isEqualTo(factors.spell(1386))
        // And every row of any five keys, arranged, is its own number's spelling.
        assertThat(factors.arrange(typed(23, 2, 23, 2, 5))).isEqualTo(factors.spell(2L * 2 * 5 * 23 * 23))
    }

    @Test
    fun `Delete takes away the key typed last, wherever it stands in the row`() {
        // 7, 2, 3 typed: the row is 2 · 3 · 7, and the key typed last is the 3 in the middle.
        val keys = typed(7, 2, 3).dropLast(1)
        assertThat(factors.arrange(keys)).containsExactly(2, 7).inOrder()
        assertThat(factors.value(factors.arrange(keys))).isEqualTo(14)
    }

    @Test
    fun `a key is quiet once the row is full`() {
        val full = typed(2, 2, 3, 5, 7)
        assertThat(full).hasSize(5)
        assertThat(factors.type(full, 11, game)).isEqualTo(full)
    }

    @Test
    fun `a number that is not a key cannot be typed`() {
        assertThrows(IllegalArgumentException::class.java) { factors.type(emptyList(), 4, game) }
        assertThrows(IllegalArgumentException::class.java) { factors.type(emptyList(), 29, game) }
    }

    @Test
    fun `Enter does nothing until the row is full, and then nothing is refused`() {
        for (size in 0..4) {
            assertThat(factors.check(List(size) { 2 }, game)).isEqualTo(Refusal.Incomplete)
        }
        assertThat(factors.check(listOf(2, 2, 2, 2, 2), game)).isNull()
        assertThat(factors.check(listOf(23, 23, 23, 23, 23), game)).isNull()
        assertThat(factors.check(listOf(2, 3, 3, 7, 11), game)).isNull()
    }

    @Test
    fun `every number of the daily's pool is five tiles, ascending, and reads as itself`() {
        for (number in Pools.factors.numbers) {
            val row = factors.spell(number)
            assertWithMessage("$number").that(row).hasSize(5)
            assertWithMessage("$number").that(row).isInOrder()
            assertWithMessage("$number").that(factors.value(row)).isEqualTo(number)
            assertWithMessage("$number").that(factors.check(row, setup(Script.FACTORS, number))).isNull()
        }
    }

    @Test
    fun `the keys of a level are primes, ascending, each once`() {
        assertThrows(IllegalArgumentException::class.java) { FactorsScript(emptyList()) }
        assertThrows(IllegalArgumentException::class.java) { FactorsScript(listOf(2, 3, 4)) }
        assertThrows(IllegalArgumentException::class.java) { FactorsScript(listOf(1, 2, 3)) }
        assertThrows(IllegalArgumentException::class.java) { FactorsScript(listOf(3, 2)) }
        assertThrows(IllegalArgumentException::class.java) { FactorsScript(listOf(2, 2, 3)) }
        assertThat(advanced.keys).hasSize(15)
    }
}
