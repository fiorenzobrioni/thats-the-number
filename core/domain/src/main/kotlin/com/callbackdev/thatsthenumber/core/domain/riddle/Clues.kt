package com.callbackdev.thatsthenumber.core.domain.riddle

import com.callbackdev.thatsthenumber.core.domain.facts.digitCount
import com.callbackdev.thatsthenumber.core.domain.facts.digitSum
import com.callbackdev.thatsthenumber.core.domain.facts.divisorCount
import com.callbackdev.thatsthenumber.core.domain.facts.hasDistinctDigits
import com.callbackdev.thatsthenumber.core.domain.facts.isCube
import com.callbackdev.thatsthenumber.core.domain.facts.isPalindrome
import com.callbackdev.thatsthenumber.core.domain.facts.isPrime
import com.callbackdev.thatsthenumber.core.domain.facts.isSquare
import com.callbackdev.thatsthenumber.core.domain.facts.isTriangular
import com.callbackdev.thatsthenumber.core.model.Clue
import com.callbackdev.thatsthenumber.core.model.Level

/**
 * The Riddle's catalog of clues (PLANNING.md §4.3): what each is true of, its tier, its group, and
 * the id it is stored by.
 *
 * A riddle is given at most two clues of the group [Group.MULTIPLE] and one of every other group.
 * The catalog's order breaks every tie of the generator: it is the reference's
 * (`tools/reference/games.py`), and never changes before Phase 8 without a version that says so.
 */
object Clues {
    /** What a clue says about, for the generator's limit of one or two a riddle. */
    enum class Group(val most: Int = 1) {
        PARITY,
        MULTIPLE(most = 2),
        DIGITS,
        LAST,
        TENS,
        HUNDREDS,
        SUM,
        BOUND,
        PRIME,
        SQUARE,
        CUBE,
        DIVISORS,
        TRIANGULAR,
        PALINDROME,
        DISTINCT,
    }

    /** Whether [clue] is true of [x]. */
    fun holds(clue: Clue, x: Int): Boolean {
        require(x >= 0) { "$x is below zero" }
        return when (clue) {
            Clue.Even -> x % 2 == 0
            Clue.Odd -> x % 2 == 1
            is Clue.MultipleOf -> x % clue.k == 0
            is Clue.NotMultipleOf -> x % clue.k != 0
            is Clue.DigitCount -> digitCount(x) == clue.count
            is Clue.LastDigit -> x >= 10 && x % 10 == clue.digit
            is Clue.TensDigit -> x >= 10 && x / 10 % 10 == clue.digit
            is Clue.HundredsDigit -> x >= 100 && x / 100 == clue.digit
            is Clue.DigitSum -> x >= 10 && digitSum(x) == clue.sum
            is Clue.Below -> x < clue.bound
            is Clue.Above -> x > clue.bound
            Clue.Prime -> isPrime(x)
            Clue.NotPrime -> !isPrime(x)
            Clue.Square -> isSquare(x)
            Clue.Cube -> isCube(x)
            is Clue.DivisorCount -> x >= 1 && divisorCount(x) == clue.count
            Clue.Triangular -> isTriangular(x)
            Clue.Palindrome -> isPalindrome(x)
            Clue.DistinctDigits -> x >= 10 && hasDistinctDigits(x)
            Clue.RepeatedDigit -> x >= 10 && !hasDistinctDigits(x)
        }
    }

    /** The tier of [clue]: 0 is given at every level, 1 from the intermediate, 2 at the advanced alone. */
    fun tier(clue: Clue): Int = when (clue) {
        Clue.Even, Clue.Odd -> 0
        is Clue.MultipleOf -> if (clue.k in BASE_MULTIPLES) 0 else 1
        is Clue.NotMultipleOf -> 2
        is Clue.DigitCount, is Clue.LastDigit, is Clue.TensDigit, is Clue.DigitSum -> 0
        is Clue.Below, is Clue.Above -> 0
        is Clue.HundredsDigit, Clue.Prime, Clue.NotPrime, Clue.Square, Clue.Palindrome -> 1
        Clue.DistinctDigits, Clue.RepeatedDigit -> 1
        Clue.Cube, is Clue.DivisorCount, Clue.Triangular -> 2
    }

    /**
     * Whether [clue] is given at [rules]' level: a clue of a tier at that level and the ones above;
     * and at the base level, besides its tier's, "not a multiple of 3, 4 or 5" and "a prime" or not
     * (PLANNING.md Open 53 and 54). With its tier's clues alone the base level had six to give only
     * to 18 numbers, all multiples of 3; with these, to 98 of the 100.
     */
    fun givenAt(clue: Clue, rules: RiddleLevel): Boolean = tier(clue) <= rules.tier ||
        (rules.level == Level.BASE && (clue is Clue.NotMultipleOf || clue == Clue.Prime || clue == Clue.NotPrime))

    fun group(clue: Clue): Group = when (clue) {
        Clue.Even, Clue.Odd -> Group.PARITY
        is Clue.MultipleOf, is Clue.NotMultipleOf -> Group.MULTIPLE
        is Clue.DigitCount -> Group.DIGITS
        is Clue.LastDigit -> Group.LAST
        is Clue.TensDigit -> Group.TENS
        is Clue.HundredsDigit -> Group.HUNDREDS
        is Clue.DigitSum -> Group.SUM
        is Clue.Below, is Clue.Above -> Group.BOUND
        Clue.Prime, Clue.NotPrime -> Group.PRIME
        Clue.Square -> Group.SQUARE
        Clue.Cube -> Group.CUBE
        is Clue.DivisorCount -> Group.DIVISORS
        Clue.Triangular -> Group.TRIANGULAR
        Clue.Palindrome -> Group.PALINDROME
        Clue.DistinctDigits, Clue.RepeatedDigit -> Group.DISTINCT
    }

    /**
     * Every clue of the catalog true of [n] and given at [rules]' level, in the catalog's order:
     * even or odd; a multiple of 3 to 12; not a multiple of 3, 4 or 5; the count of digits; the
     * last digit, the tens (two digits at least); the hundreds (three); the sum of the digits (two);
     * below or above every multiple of 10 strictly inside the range; prime or not; a square; a cube;
     * the count of divisors; triangular; a palindrome; digits all different or not (two digits).
     */
    fun catalog(n: Int, rules: RiddleLevel): List<Clue> {
        require(n in rules.range) { "$n is outside ${rules.range}" }
        val out = ArrayList<Clue>()
        fun add(clue: Clue) {
            if (givenAt(clue, rules) && holds(clue, n)) out += clue
        }
        add(if (n % 2 == 0) Clue.Even else Clue.Odd)
        for (k in 3..12) add(Clue.MultipleOf(k))
        for (k in 3..5) add(Clue.NotMultipleOf(k))
        add(Clue.DigitCount(digitCount(n)))
        if (n >= 10) {
            add(Clue.LastDigit(n % 10))
            add(Clue.TensDigit(n / 10 % 10))
        }
        if (n >= 100) add(Clue.HundredsDigit(n / 100))
        if (n >= 10) add(Clue.DigitSum(digitSum(n)))
        for (bound in bounds(rules)) {
            if (n < bound) {
                add(Clue.Below(bound))
            } else if (n > bound) {
                add(Clue.Above(bound))
            }
        }
        add(if (isPrime(n)) Clue.Prime else Clue.NotPrime)
        add(Clue.Square)
        add(Clue.Cube)
        add(Clue.DivisorCount(divisorCount(n)))
        add(Clue.Triangular)
        add(Clue.Palindrome)
        if (n >= 10) add(if (hasDistinctDigits(n)) Clue.DistinctDigits else Clue.RepeatedDigit)
        return out
    }

    /** The bounds a riddle of [rules] may say below or above: every multiple of 10 strictly inside the range. */
    fun bounds(rules: RiddleLevel): List<Int> =
        (10 * (rules.range.first / 10 + 1) until rules.range.last step 10).toList()

    /** The id [clue] is stored by (PLANNING.md §5), the reference's: "multiple:3", "below:40", "odd". */
    fun id(clue: Clue): String = when (clue) {
        Clue.Even -> "even"
        Clue.Odd -> "odd"
        is Clue.MultipleOf -> "multiple:${clue.k}"
        is Clue.NotMultipleOf -> "not_multiple:${clue.k}"
        is Clue.DigitCount -> "digits:${clue.count}"
        is Clue.LastDigit -> "last:${clue.digit}"
        is Clue.TensDigit -> "tens:${clue.digit}"
        is Clue.HundredsDigit -> "hundreds:${clue.digit}"
        is Clue.DigitSum -> "sum:${clue.sum}"
        is Clue.Below -> "below:${clue.bound}"
        is Clue.Above -> "above:${clue.bound}"
        Clue.Prime -> "prime"
        Clue.NotPrime -> "not_prime"
        Clue.Square -> "square"
        Clue.Cube -> "cube"
        is Clue.DivisorCount -> "divisors:${clue.count}"
        Clue.Triangular -> "triangular"
        Clue.Palindrome -> "palindrome"
        Clue.DistinctDigits -> "distinct"
        Clue.RepeatedDigit -> "repeated"
    }

    /**
     * The clue stored as [id]. A name this version does not know is an error, never a clue made up.
     *
     * @throws IllegalArgumentException for an id that is not a clue's.
     */
    fun parse(id: String): Clue {
        val name = id.substringBefore(':')
        val value = if (':' in id) {
            requireNotNull(id.substringAfter(':').toIntOrNull()) { "$id has no number" }
        } else {
            null
        }
        fun number(): Int = requireNotNull(value) { "$id needs a number" }
        val clue = when (name) {
            "even" -> Clue.Even
            "odd" -> Clue.Odd
            "multiple" -> Clue.MultipleOf(number())
            "not_multiple" -> Clue.NotMultipleOf(number())
            "digits" -> Clue.DigitCount(number())
            "last" -> Clue.LastDigit(number())
            "tens" -> Clue.TensDigit(number())
            "hundreds" -> Clue.HundredsDigit(number())
            "sum" -> Clue.DigitSum(number())
            "below" -> Clue.Below(number())
            "above" -> Clue.Above(number())
            "prime" -> Clue.Prime
            "not_prime" -> Clue.NotPrime
            "square" -> Clue.Square
            "cube" -> Clue.Cube
            "divisors" -> Clue.DivisorCount(number())
            "triangular" -> Clue.Triangular
            "palindrome" -> Clue.Palindrome
            "distinct" -> Clue.DistinctDigits
            "repeated" -> Clue.RepeatedDigit
            else -> throw IllegalArgumentException("$id is not a clue")
        }
        require(id(clue) == id) { "$id is not written as a clue is" }
        return clue
    }

    private val BASE_MULTIPLES = setOf(3, 5, 10)
}
