package com.callbackdev.thatsthenumber.core.domain.daily

import com.callbackdev.thatsthenumber.core.domain.Reference
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * The game's own generator (PLANNING.md §4.5), its first outputs, its draw and its shuffle.
 * From 1.0.0 what is pinned here is fixed for good (PLANNING.md §6.3): see `ContractTest`.
 */
class SeededRandomTest {
    @Test
    fun `from seed 0 the first outputs are SplitMix64's, as the reference prints them`() {
        val random = SeededRandom(0)
        val outputs = List(Reference.FIRST_OUTPUTS.size) { random.next().toULong() }
        assertThat(outputs).isEqualTo(Reference.FIRST_OUTPUTS)
    }

    @Test
    fun `the first places of Target's base order are the reference's`() {
        val order = SeededRandom(401).shuffled((0 until Reference.POOL_SIZE).toList())
        assertThat(order.take(5)).isEqualTo(Reference.DAILY_ORDER_FIRST)
    }

    @Test
    fun `a draw is the output's high 32 bits times the bound, shifted down by 32`() {
        // Told apart from a remainder: the first output from seed 0 is 0xE220A8397B1DCDAF.
        assertThat(SeededRandom(0).nextInt(1000)).isEqualTo(((0xE220A839L * 1000) ushr 32).toInt())
        assertThat(SeededRandom(0).nextInt(1000)).isEqualTo(883)
    }

    @Test
    fun `the same seed gives the same sequence, and another seed another`() {
        val one = SeededRandom(42)
        val same = SeededRandom(42)
        val other = SeededRandom(43)
        val sequence = List(100) { one.next() }
        assertThat(List(100) { same.next() }).isEqualTo(sequence)
        assertThat(List(100) { other.next() }).isNotEqualTo(sequence)
    }

    @Test
    fun `a draw is from 0 to the bound less one, whatever the bound`() {
        val random = SeededRandom(7)
        for (bound in listOf(1, 2, 3, 7, 10, 803, 1653, Int.MAX_VALUE)) {
            repeat(1000) {
                val draw = random.nextInt(bound)
                assertThat(draw).isAtLeast(0)
                assertThat(draw).isLessThan(bound)
            }
        }
        assertThat(SeededRandom(7).nextInt(1)).isEqualTo(0)
    }

    @Test
    fun `every number below a small bound is drawn`() {
        val random = SeededRandom(7)
        assertThat(List(1000) { random.nextInt(10) }.toSet()).containsExactlyElementsIn(0 until 10)
    }

    @Test
    fun `a bound that is not positive is refused`() {
        assertThrows(IllegalArgumentException::class.java) { SeededRandom(0).nextInt(0) }
        assertThrows(IllegalArgumentException::class.java) { SeededRandom(0).nextInt(-5) }
    }

    @Test
    fun `a shuffle keeps every item, each once, and leaves the list it was given as it was`() {
        val items = (1..500).toList()
        val shuffled = SeededRandom(101).shuffled(items)
        assertThat(shuffled).containsExactlyElementsIn(items)
        assertThat(shuffled).isNotEqualTo(items)
        assertThat(items).isEqualTo((1..500).toList())
    }

    @Test
    fun `a shuffle is Fisher-Yates from the last place down`() {
        // Written out a second time, with the draws taken one by one.
        val draws = SeededRandom(9)
        val expected = (0 until 20).toMutableList()
        for (i in 19 downTo 1) {
            val j = draws.nextInt(i + 1)
            expected[i] = expected[j].also { expected[j] = expected[i] }
        }
        assertThat(SeededRandom(9).shuffled((0 until 20).toList())).isEqualTo(expected)
    }

    @Test
    fun `the same seed shuffles the same way, and nothing or one item is left alone`() {
        val items = (1..100).toList()
        assertThat(SeededRandom(5).shuffled(items)).isEqualTo(SeededRandom(5).shuffled(items))
        assertThat(SeededRandom(5).shuffled(emptyList<Int>())).isEmpty()
        assertThat(SeededRandom(5).shuffled(listOf(7))).containsExactly(7)
    }

    @Test
    fun `a generator skipping draws goes on where the same generator drawing them would`() {
        for (seed in listOf(0L, -1L, 601L shl 32, Long.MAX_VALUE)) {
            val drawing = SeededRandom(seed)
            for (draws in 0L until 300) {
                assertThat(SeededRandom.skipping(seed, draws).next()).isEqualTo(drawing.next())
            }
        }
        assertThrows(IllegalArgumentException::class.java) { SeededRandom.skipping(0, -1) }
    }
}
