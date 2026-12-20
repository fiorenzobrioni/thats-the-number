package com.callbackdev.thatsthenumber.core.model

/** What a number is by its divisors (PLANNING.md §4.7). */
enum class NumberKind {
    /** 1: one divisor, neither prime nor composite. */
    UNIT,

    /** Two divisors: 1 and itself. */
    PRIME,

    /** More than two divisors. */
    COMPOSITE,
}

/** What the divisors below a number add up to, against the number (PLANNING.md §4.7). */
enum class Abundance {
    /** Exactly the number: 6 = 1 + 2 + 3. */
    PERFECT,

    /** More than the number: 12 < 1 + 2 + 3 + 4 + 6. */
    ABUNDANT,

    /** Less than the number: most numbers, every prime. */
    DEFICIENT,
}

/**
 * A fact a card can say, and a lens of the Notebook (PLANNING.md §4.7, §4.14), in the card's order.
 * Deficient is not one: three numbers in four are, and the card says it in its divisors' sentence.
 */
enum class NumberFact {
    PRIME,
    SQUARE,
    CUBE,
    TRIANGULAR,
    FIBONACCI,
    POWER_OF_TWO,
    PERFECT,
    ABUNDANT,
    PALINDROME,
}

/** The two Fibonacci numbers that add up to a third: 55 + 89 = 144. */
data class FibonacciPair(val first: Int, val second: Int)

/**
 * What is true of a number, each fact with what shows it true (PLANNING.md §4.7): the card a game
 * ends on, and a number opened in the Notebook. Made by the domain (`NumberCard.of`, `:core:domain`),
 * never by hand.
 *
 * The unit, 1, is every class trivially (1 × 1, 2⁰, the first triangular number): its card says
 * what 1 is in its own sentence and lists none, so its class fields are all null and false.
 *
 * @property factors the prime factors with their repeats, ascending; none for 1.
 * @property divisors every divisor, ascending, 1 and the number among them.
 * @property aliquot the sum of the divisors below the number.
 * @property square the k with k × k = number, or null.
 * @property cube the k with k × k × k = number, or null.
 * @property triangular the k with 1 + 2 + … + k = number, or null.
 * @property fibonacci the two Fibonacci numbers before it, or null.
 * @property powerOfTwo the k ≥ 1 with 2^k = number, or null.
 * @property palindrome two digits at least, the same read both ways.
 * @property roman the standard subtractive numeral, from 1 to 3999; null past it.
 * @property binary its digits in base two.
 */
data class NumberCard(
    val number: Int,
    val kind: NumberKind,
    val factors: List<Int>,
    val divisors: List<Int>,
    val aliquot: Long,
    val abundance: Abundance,
    val square: Int?,
    val cube: Int?,
    val triangular: Int?,
    val fibonacci: FibonacciPair?,
    val powerOfTwo: Int?,
    val palindrome: Boolean,
    val roman: String?,
    val binary: String,
) {
    init {
        require(number >= 1) { "a card is a number's of 1 or more" }
    }

    /** Whether [fact] holds of the number. */
    fun holds(fact: NumberFact): Boolean = when (fact) {
        NumberFact.PRIME -> kind == NumberKind.PRIME
        NumberFact.SQUARE -> square != null
        NumberFact.CUBE -> cube != null
        NumberFact.TRIANGULAR -> triangular != null
        NumberFact.FIBONACCI -> fibonacci != null
        NumberFact.POWER_OF_TWO -> powerOfTwo != null
        NumberFact.PERFECT -> abundance == Abundance.PERFECT
        NumberFact.ABUNDANT -> abundance == Abundance.ABUNDANT
        NumberFact.PALINDROME -> palindrome
    }

    /** The facts that hold, in the card's order. */
    val facts: List<NumberFact> get() = NumberFact.entries.filter(::holds)

    companion object
}
