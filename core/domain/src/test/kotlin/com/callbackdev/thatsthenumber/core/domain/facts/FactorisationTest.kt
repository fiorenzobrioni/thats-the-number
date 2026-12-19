package com.callbackdev.thatsthenumber.core.domain.facts

import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Pools
import com.callbackdev.thatsthenumber.core.domain.scripts.script.FactorsScript
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test

/** A number's prime factors (PLANNING.md §4.7): whole ranges, not samples. */
class FactorisationTest {
    /** The primes below [limit], by the sieve: made without the function under test. */
    private fun primesBelow(limit: Int): Set<Long> {
        val composite = BooleanArray(limit)
        val primes = HashSet<Long>()
        for (n in 2 until limit) {
            if (composite[n]) continue
            primes += n.toLong()
            var multiple = n.toLong() * n
            while (multiple < limit) {
                composite[multiple.toInt()] = true
                multiple += n
            }
        }
        return primes
    }

    @Test
    fun `the plan's examples`() {
        assertThat(primeFactors(20_230)).containsExactly(2L, 5L, 7L, 17L, 17L).inOrder()
        assertThat(primeFactors(3969)).containsExactly(3L, 3L, 3L, 3L, 7L, 7L).inOrder()
        assertThat(primeFactors(717)).containsExactly(3L, 239L).inOrder()
        assertThat(primeFactors(2179)).containsExactly(2179L)
        assertThat(primeFactors(2)).containsExactly(2L)
        assertThat(primeFactors(1)).isEmpty()
    }

    @Test
    fun `every number below 100 000 - its factors are primes, ascending, and multiply back to it`() {
        val primes = primesBelow(100_000)
        for (number in 1L until 100_000L) {
            val factors = primeFactors(number)
            assertWithMessage("$number").that(factors.fold(1L, Long::times)).isEqualTo(number)
            assertWithMessage("$number").that(primes.containsAll(factors)).isTrue()
            assertWithMessage("$number").that(factors).isInOrder()
            // A prime is itself alone, and nothing else is.
            assertWithMessage("$number").that(factors.size == 1).isEqualTo(number in primes)
        }
    }

    @Test
    fun `every number Factors hides is written as the script writes it`() {
        for (number in Pools.factors.numbers) {
            assertWithMessage("$number")
                .that(primeFactors(number))
                .isEqualTo(FactorsScript.DAILY.spell(number).map(Int::toLong))
        }
    }

    @Test
    fun `large numbers - a large prime, its square, the largest Long`() {
        // 2 147 483 647 is 2^31 - 1, a prime; its square is below a Long's end.
        val prime = 2_147_483_647L
        assertThat(primeFactors(prime)).containsExactly(prime)
        assertThat(primeFactors(prime * prime)).containsExactly(prime, prime).inOrder()
        assertThat(primeFactors(prime * 2)).containsExactly(2L, prime).inOrder()
        // 2^62, sixty-two twos.
        assertThat(primeFactors(1L shl 62)).isEqualTo(List(62) { 2L })
    }

    @Test
    fun `no number below 1 has factors`() {
        assertThrows(IllegalArgumentException::class.java) { primeFactors(0) }
        assertThrows(IllegalArgumentException::class.java) { primeFactors(-12) }
    }
}
