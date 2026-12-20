package com.callbackdev.thatsthenumber.core.domain.facts

import com.callbackdev.thatsthenumber.core.domain.FactsReference
import com.callbackdev.thatsthenumber.core.model.Abundance
import com.callbackdev.thatsthenumber.core.model.FibonacciPair
import com.callbackdev.thatsthenumber.core.model.NumberCard
import com.callbackdev.thatsthenumber.core.model.NumberFact
import com.callbackdev.thatsthenumber.core.model.NumberKind
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test

/**
 * The number's card (PLANNING.md §4.7, §4.12): every fact of every number from 1 to 9999 against
 * `tools/reference/facts.py` (`FactsReference`), twenty cards whole, and the edges the plan names.
 * Whole ranges, not samples: a wrong fact about a number is the worst fault this app can have.
 */
class NumberCardTest {
    private val cards = (1..9999).map { NumberCard.of(it) }

    private fun pinned(limit: Int, holds: (NumberCard) -> Boolean): FactsReference.Pinned {
        val numbers = cards.take(limit).filter(holds).map { it.number }
        return FactsReference.Pinned(numbers.size, numbers.withIndex().sumOf { (i, n) -> (i + 1L) * n })
    }

    @Test
    fun `every fact to 999 and to 9999 is the reference's`() {
        for (fact in NumberFact.entries) {
            assertWithMessage("$fact to 999").that(
                pinned(999) {
                    it.holds(fact)
                },
            ).isEqualTo(FactsReference.TO_999[fact])
            assertWithMessage("$fact to 9999").that(pinned(9999) { it.holds(fact) })
                .isEqualTo(FactsReference.TO_9999[fact])
        }
        val deficient = { card: NumberCard -> card.abundance == Abundance.DEFICIENT }
        assertThat(pinned(999, deficient)).isEqualTo(FactsReference.DEFICIENT_TO_999)
        assertThat(pinned(9999, deficient)).isEqualTo(FactsReference.DEFICIENT_TO_9999)
    }

    @Test
    fun `the divisors and their sums to 999 and to 9999 are the reference's`() {
        assertThat(cards.take(999).sumOf { it.divisors.size.toLong() }).isEqualTo(FactsReference.DIVISOR_COUNTS_TO_999)
        assertThat(cards.sumOf { it.divisors.size.toLong() }).isEqualTo(FactsReference.DIVISOR_COUNTS_TO_9999)
        assertThat(cards.take(999).sumOf { it.aliquot }).isEqualTo(FactsReference.ALIQUOTS_TO_999)
        assertThat(cards.sumOf { it.aliquot }).isEqualTo(FactsReference.ALIQUOTS_TO_9999)
    }

    @Test
    fun `every card agrees with itself - its divisors divide it, its factors make it, its witnesses hold`() {
        for (card in cards) {
            val n = card.number
            assertThat(card.divisors).isInOrder()
            assertThat(card.divisors.all { n % it == 0 }).isTrue()
            assertThat(card.divisors.first()).isEqualTo(1)
            assertThat(card.divisors.last()).isEqualTo(n)
            assertThat(card.factors.fold(1L) { product, p -> product * p }).isEqualTo(n.toLong())
            assertThat(card.aliquot).isEqualTo(card.divisors.sumOf { it.toLong() } - n)
            card.square?.let { assertThat(it * it).isEqualTo(n) }
            card.cube?.let { assertThat(it * it * it).isEqualTo(n) }
            card.triangular?.let { assertThat(it * (it + 1) / 2).isEqualTo(n) }
            card.fibonacci?.let { assertThat(it.first + it.second).isEqualTo(n) }
            card.powerOfTwo?.let { assertThat(1 shl it).isEqualTo(n) }
            assertThat(card.binary.toInt(2)).isEqualTo(n)
            assertThat(card.kind == NumberKind.PRIME).isEqualTo(isPrime(n))
        }
    }

    @Test
    fun `twenty cards whole are the reference's`() {
        val shown = FactsReference.CARDS.map { it.substringBefore(':').toInt() }
        assertThat(shown.map { text(NumberCard.of(it)) }).containsExactlyElementsIn(FactsReference.CARDS).inOrder()
    }

    @Test
    fun `1 is the unit, and lists no class`() {
        val one = NumberCard.of(1)
        assertThat(one.kind).isEqualTo(NumberKind.UNIT)
        assertThat(one.factors).isEmpty()
        assertThat(one.divisors).containsExactly(1)
        assertThat(one.facts).isEmpty()
        assertThat(one.roman).isEqualTo("I")
        assertThat(one.binary).isEqualTo("1")
    }

    @Test
    fun `the plan's edges`() {
        // 2: a prime, a Fibonacci number (1 + 1) and a power of two.
        assertThat(NumberCard.of(2).facts)
            .containsExactly(NumberFact.PRIME, NumberFact.FIBONACCI, NumberFact.POWER_OF_TWO).inOrder()
        assertThat(NumberCard.of(2).fibonacci).isEqualTo(FibonacciPair(1, 1))
        // 64: a square, a cube and a power of two.
        val sixtyFour = NumberCard.of(64)
        assertThat(sixtyFour.square).isEqualTo(8)
        assertThat(sixtyFour.cube).isEqualTo(4)
        assertThat(sixtyFour.powerOfTwo).isEqualTo(6)
        // 144: a square and a Fibonacci number, 55 + 89.
        assertThat(NumberCard.of(144).square).isEqualTo(12)
        assertThat(NumberCard.of(144).fibonacci).isEqualTo(FibonacciPair(55, 89))
        // 36: a square and triangular.
        assertThat(NumberCard.of(36).facts).containsAtLeast(NumberFact.SQUARE, NumberFact.TRIANGULAR)
        // 6, 28 and 496 are the perfect numbers below 1000.
        assertThat(cards.take(999).filter { it.holds(NumberFact.PERFECT) }.map { it.number })
            .containsExactly(6, 28, 496).inOrder()
        // 945 is the first odd abundant number.
        assertThat(cards.first { it.number % 2 == 1 && it.abundance == Abundance.ABUNDANT }.number).isEqualTo(945)
        // 3999 has the last numeral; 4000 none.
        assertThat(NumberCard.of(3999).roman).isEqualTo("MMMCMXCIX")
        assertThat(NumberCard.of(4000).roman).isNull()
        // A prime's divisors below add up to 1.
        assertThat(NumberCard.of(997).aliquot).isEqualTo(1L)
        assertThat(NumberCard.of(997).abundance).isEqualTo(Abundance.DEFICIENT)
    }

    @Test
    fun `the largest Int has a card, exact`() {
        val largest = NumberCard.of(Int.MAX_VALUE)
        // 2^31 - 1 is a Mersenne prime.
        assertThat(largest.kind).isEqualTo(NumberKind.PRIME)
        assertThat(largest.aliquot).isEqualTo(1L)
        assertThat(NumberCard.of(1 shl 30).powerOfTwo).isEqualTo(30)
        assertThat(NumberCard.of(46_340 * 46_340).square).isEqualTo(46_340)
    }

    @Test
    fun `a number below 1 has no card`() {
        assertThrows(IllegalArgumentException::class.java) { NumberCard.of(0) }
        assertThrows(IllegalArgumentException::class.java) { NumberCard.of(-6) }
    }

    /** A card as `tools/reference/facts.py` writes it in one line. */
    private fun text(card: NumberCard): String {
        val powers = card.factors.groupingBy { it }.eachCount().entries
            .joinToString(" * ") { (p, e) -> if (e > 1) "$p^$e" else "$p" }
        val parts = mutableListOf(
            "${card.number}: ${card.kind.name.lowercase()}",
            "factors ${powers.ifEmpty { "-" }}",
            "divisors ${card.divisors.size} (below it add up to ${card.aliquot}, ${card.abundance.name.lowercase()})",
        )
        card.square?.let { parts += "square $it" }
        card.cube?.let { parts += "cube $it" }
        card.triangular?.let { parts += "triangular $it" }
        card.fibonacci?.let { parts += "fibonacci ${it.first} + ${it.second}" }
        card.powerOfTwo?.let { parts += "power_of_two $it" }
        if (card.palindrome) parts += "palindrome"
        parts += "roman ${card.roman ?: "None"}"
        parts += "binary ${card.binary}"
        return parts.joinToString(", ")
    }
}
