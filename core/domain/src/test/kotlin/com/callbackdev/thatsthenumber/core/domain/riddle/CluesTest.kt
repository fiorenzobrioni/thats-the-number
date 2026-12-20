package com.callbackdev.thatsthenumber.core.domain.riddle

import com.callbackdev.thatsthenumber.core.model.Clue
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test

class CluesTest {
    private val levels = listOf(RiddleLevel.BASE, RiddleLevel.INTERMEDIATE, RiddleLevel.ADVANCED)

    /**
     * Every clue a riddle of any level can be given: every number's catalog at the advanced tier, and
     * the bounds of every level.
     */
    private val every: Set<Clue> = buildSet {
        for (rules in levels) for (n in rules.range) addAll(Clues.catalog(n, rules.copy(tier = 2)))
    }

    @Test
    fun `every clue is true of what it says, over every number of every range, written out a second time`() {
        for (x in 1..999) {
            val digits = x.toString()
            val divisors = (1..x).count { x % it == 0 }
            for (clue in every) {
                val expected = when (clue) {
                    Clue.Even -> x % 2 == 0
                    Clue.Odd -> x % 2 != 0
                    is Clue.MultipleOf -> x % clue.k == 0
                    is Clue.NotMultipleOf -> x % clue.k != 0
                    is Clue.DigitCount -> digits.length == clue.count
                    is Clue.LastDigit -> x >= 10 && digits.last() - '0' == clue.digit
                    is Clue.TensDigit -> x >= 10 && digits[digits.length - 2] - '0' == clue.digit
                    is Clue.HundredsDigit -> x >= 100 && digits[digits.length - 3] - '0' == clue.digit
                    is Clue.DigitSum -> x >= 10 && digits.sumOf { it - '0' } == clue.sum
                    is Clue.Below -> x < clue.bound
                    is Clue.Above -> x > clue.bound
                    Clue.Prime -> divisors == 2
                    Clue.NotPrime -> divisors != 2
                    Clue.Square -> x > 1 && (1..x).any { it * it == x }
                    Clue.Cube -> x > 1 && (1..x).any { it * it * it == x }
                    is Clue.DivisorCount -> divisors == clue.count
                    Clue.Triangular -> (1..x).any { it * (it + 1) / 2 == x }
                    Clue.Palindrome -> x >= 10 && digits == digits.reversed()
                    Clue.DistinctDigits -> x >= 10 && digits.toSet().size == digits.length
                    Clue.RepeatedDigit -> x >= 10 && digits.toSet().size < digits.length
                }
                assertWithMessage("%s of %s", clue, x).that(Clues.holds(clue, x)).isEqualTo(expected)
            }
        }
    }

    @Test
    fun `at the ends - 1 is neither prime nor a square nor a cube, and is triangular`() {
        assertThat(Clues.holds(Clue.Prime, 1)).isFalse()
        assertThat(Clues.holds(Clue.NotPrime, 1)).isTrue()
        assertThat(Clues.holds(Clue.Square, 1)).isFalse()
        assertThat(Clues.holds(Clue.Cube, 1)).isFalse()
        assertThat(Clues.holds(Clue.Triangular, 1)).isTrue()
        assertThat(Clues.holds(Clue.DivisorCount(1), 1)).isTrue()
        assertThat(Clues.holds(Clue.DigitCount(1), 9)).isTrue()
        assertThat(Clues.holds(Clue.DigitCount(2), 10)).isTrue()
        assertThat(Clues.holds(Clue.DigitCount(2), 99)).isTrue()
        assertThat(Clues.holds(Clue.DigitCount(3), 100)).isTrue()
        assertThat(Clues.holds(Clue.DigitCount(3), 999)).isTrue()
    }

    @Test
    fun `last digit, tens, sum, palindrome and the digits' kind never of one digit, the hundreds never below 100`() {
        for (n in 1..9) {
            for (rules in levels.take(2)) {
                val catalog = Clues.catalog(n, rules.copy(tier = 2))
                assertThat(catalog.filterIsInstance<Clue.LastDigit>()).isEmpty()
                assertThat(catalog.filterIsInstance<Clue.TensDigit>()).isEmpty()
                assertThat(catalog.filterIsInstance<Clue.DigitSum>()).isEmpty()
                assertThat(catalog).containsNoneOf(Clue.Palindrome, Clue.DistinctDigits, Clue.RepeatedDigit)
            }
            assertThat(Clues.holds(Clue.LastDigit(n), n)).isFalse()
            assertThat(Clues.holds(Clue.DigitSum(n), n)).isFalse()
        }
        for (n in 1..99) {
            assertThat(Clues.catalog(n, RiddleLevel.INTERMEDIATE).filterIsInstance<Clue.HundredsDigit>()).isEmpty()
        }
    }

    @Test
    fun `the bounds are every multiple of 10 strictly inside the range`() {
        assertThat(Clues.bounds(RiddleLevel.BASE)).isEqualTo((10..90 step 10).toList())
        assertThat(Clues.bounds(RiddleLevel.INTERMEDIATE)).isEqualTo((10..190 step 10).toList())
        assertThat(Clues.bounds(RiddleLevel.ADVANCED)).isEqualTo((110..990 step 10).toList())
        // A number on a bound is neither below nor above it.
        assertThat(Clues.catalog(40, RiddleLevel.BASE)).containsNoneOf(Clue.Below(40), Clue.Above(40))
        assertThat(Clues.catalog(40, RiddleLevel.BASE)).containsAtLeast(Clue.Above(30), Clue.Below(50))
    }

    @Test
    fun `a level gives its tier's clues and the ones below, the base level a few more, never the ones above`() {
        for (rules in levels) {
            for (n in rules.range) {
                val catalog = Clues.catalog(n, rules)
                assertThat(catalog.all { Clues.givenAt(it, rules) }).isTrue()
                assertThat(catalog.all { Clues.holds(it, n) }).isTrue()
            }
        }
        assertThat(Clues.catalog(12, RiddleLevel.BASE))
            .containsNoneOf(Clue.MultipleOf(4), Clue.MultipleOf(6), Clue.MultipleOf(12))
        assertThat(Clues.catalog(12, RiddleLevel.BASE)).contains(Clue.MultipleOf(3))
        // The base level's own (Open 54): not a multiple, and a prime or not; the intermediate has neither
        // "not a multiple", which stays the advanced level's.
        assertThat(Clues.catalog(50, RiddleLevel.BASE)).containsAtLeast(Clue.NotMultipleOf(3), Clue.NotPrime)
        assertThat(Clues.catalog(7, RiddleLevel.BASE)).containsAtLeast(Clue.NotMultipleOf(4), Clue.Prime)
        assertThat(Clues.catalog(50, RiddleLevel.INTERMEDIATE)).doesNotContain(Clue.NotMultipleOf(3))
        assertThat(Clues.catalog(50, RiddleLevel.BASE)).doesNotContain(Clue.Square)
        assertThat(Clues.catalog(12, RiddleLevel.INTERMEDIATE))
            .containsAtLeast(Clue.MultipleOf(4), Clue.MultipleOf(6), Clue.MultipleOf(12))
        assertThat(Clues.catalog(512, RiddleLevel.ADVANCED))
            .containsAtLeast(Clue.Cube, Clue.DivisorCount(10), Clue.NotMultipleOf(3))
    }

    @Test
    fun `the catalog's order is the table's`() {
        assertThat(Clues.catalog(36, RiddleLevel.INTERMEDIATE).map(Clues::id)).containsExactly(
            "even", "multiple:3", "multiple:4", "multiple:6", "multiple:9", "multiple:12",
            "digits:2", "last:6", "tens:3", "sum:9",
            "above:10", "above:20", "above:30",
            "below:40", "below:50", "below:60", "below:70", "below:80", "below:90", "below:100",
            "below:110", "below:120", "below:130", "below:140", "below:150", "below:160", "below:170",
            "below:180", "below:190",
            "not_prime", "square", "distinct",
        ).inOrder()
    }

    @Test
    fun `every clue is stored by its id and read back by it`() {
        for (clue in every) assertThat(Clues.parse(Clues.id(clue))).isEqualTo(clue)
        assertThat(Clues.id(Clue.NotMultipleOf(4))).isEqualTo("not_multiple:4")
        assertThat(Clues.id(Clue.DivisorCount(18))).isEqualTo("divisors:18")
    }

    @Test
    fun `an id this version does not know is an error, never a clue made up`() {
        for (id in listOf("", "even:2", "multiple", "multiple:x", "below:", "seven", "Prime", "sum:06")) {
            assertThrows(IllegalArgumentException::class.java) { Clues.parse(id) }
        }
    }

    @Test
    fun `the groups - two multiples at most, one of every other kind`() {
        assertThat(Clues.Group.MULTIPLE.most).isEqualTo(2)
        assertThat(Clues.Group.entries.filter { it.most != 1 }).containsExactly(Clues.Group.MULTIPLE)
        assertThat(Clues.group(Clue.NotMultipleOf(3))).isEqualTo(Clues.Group.MULTIPLE)
        assertThat(Clues.group(Clue.Below(40))).isEqualTo(Clues.group(Clue.Above(40)))
    }
}
