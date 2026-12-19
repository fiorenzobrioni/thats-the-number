package com.callbackdev.thatsthenumber.core.domain.scripts.script

import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test

class FamiliesTest {
    private val upTo = 99_999L

    /**
     * Every family's members up to 99 999, each made the way its name says and never by asking the
     * engine: the multiples by counting on, the squares and the triangular numbers by building
     * them, the primes by a sieve.
     */
    private val members: Map<Family, Set<Long>> = Family.entries.associateWith { family ->
        val multipleOf = family.multipleOf
        when {
            multipleOf != null -> generateSequence(multipleOf.toLong()) { it + multipleOf }
            family == Family.SQUARES -> generateSequence(1L) { it + 1 }.map { it * it }
            family == Family.TRIANGULAR -> generateSequence(1L) { it + 1 }.map { n -> (1..n).sum() }
            else -> sieve(upTo.toInt()).asSequence()
        }.takeWhile { it <= upTo }.toSet()
    }

    private fun sieve(limit: Int): List<Long> {
        val composite = BooleanArray(limit + 1)
        val primes = ArrayList<Long>()
        for (n in 2..limit) {
            if (composite[n]) continue
            primes += n.toLong()
            for (multiple in n.toLong() * n..limit step n.toLong()) composite[multiple.toInt()] = true
        }
        return primes
    }

    private fun membersOf(family: Family, digits: Int): List<Long> {
        val first = generateSequence(1L) { it * 10 }.elementAt(digits - 1)
        return members.getValue(family).filter { it in first until first * 10 }.sorted()
    }

    @Test
    fun `a family holds its members and no other number, from 1 to 99 999`() {
        for (family in Family.entries) {
            val expected = members.getValue(family)
            for (number in 1..upTo) {
                assertWithMessage("$number in $family").that(number in family).isEqualTo(number in expected)
            }
        }
    }

    @Test
    fun `no family holds 0 or a number below it`() {
        for (family in Family.entries) {
            for (number in listOf(0L, -1L, -9L, -11L, -49L, Long.MIN_VALUE)) {
                assertWithMessage("$number in $family").that(number in family).isFalse()
            }
        }
    }

    @Test
    fun `the four-digit members are the daily's pools, with the counts and the ends the plan gives`() {
        // PLANNING.md §6.1's table.
        val planned = mapOf(
            Family.MULTIPLES_OF_9 to Triple(1000, 1008L, 9999L),
            Family.MULTIPLES_OF_11 to Triple(819, 1001L, 9999L),
            Family.MULTIPLES_OF_7 to Triple(1286, 1001L, 9996L),
            Family.TRIANGULAR to Triple(96, 1035L, 9870L),
            Family.SQUARES to Triple(68, 1024L, 9801L),
            Family.MULTIPLES_OF_13 to Triple(693, 1001L, 9997L),
            Family.PRIMES to Triple(1061, 1009L, 9973L),
        )
        for (family in Family.entries) {
            val pool = family.members(4)
            val (count, first, last) = planned.getValue(family)
            assertWithMessage("$family").that(pool).isEqualTo(membersOf(family, 4))
            assertWithMessage("$family").that(pool).hasSize(count)
            assertWithMessage("$family").that(pool.first()).isEqualTo(first)
            assertWithMessage("$family").that(pool.last()).isEqualTo(last)
        }
    }

    @Test
    fun `the members of every length from one digit to five are the family's, in ascending order`() {
        for (family in Family.entries) {
            for (digits in 1..5) {
                assertWithMessage("$family, $digits digits").that(family.members(digits))
                    .isEqualTo(membersOf(family, digits))
            }
        }
    }

    @Test
    fun `the nearest members of every four-digit number are the ones just below and just above it`() {
        for (family in Family.entries) {
            val pool = membersOf(family, 4)
            for (number in 1000L..9999L) {
                val expected = Neighbours(pool.lastOrNull { it < number }, pool.firstOrNull { it > number })
                assertWithMessage("$number in $family").that(family.nearest(number, 4)).isEqualTo(expected)
            }
        }
    }

    @Test
    fun `the nearest members of every three-digit number, the base level's, too`() {
        for (family in Family.entries) {
            val pool = membersOf(family, 3)
            for (number in 100L..999L) {
                val expected = Neighbours(pool.lastOrNull { it < number }, pool.firstOrNull { it > number })
                assertWithMessage("$number in $family").that(family.nearest(number, 3)).isEqualTo(expected)
            }
        }
    }

    @Test
    fun `a refusal's own example - 3000 is not a square, the nearest are 2916 and 3025`() {
        assertThat(3000L in Family.SQUARES).isFalse()
        assertThat(Family.SQUARES.nearest(3000, 4)).isEqualTo(Neighbours(2916, 3025))
        assertThat(Family.SQUARES.membership(2916)).isEqualTo(Membership.Square(54))
        assertThat(Family.SQUARES.membership(3025)).isEqualTo(Membership.Square(55))
    }

    @Test
    fun `at an end of a family one neighbour is missing`() {
        // Below 1024 there is no four-digit square, and above 9801 there is none either.
        assertThat(Family.SQUARES.nearest(1000, 4)).isEqualTo(Neighbours(null, 1024))
        assertThat(Family.SQUARES.nearest(1023, 4)).isEqualTo(Neighbours(null, 1024))
        assertThat(Family.SQUARES.nearest(9802, 4)).isEqualTo(Neighbours(9801, null))
        assertThat(Family.SQUARES.nearest(9999, 4)).isEqualTo(Neighbours(9801, null))
        assertThat(Family.TRIANGULAR.nearest(1000, 4)).isEqualTo(Neighbours(null, 1035))
        assertThat(Family.TRIANGULAR.nearest(9999, 4)).isEqualTo(Neighbours(9870, null))
        assertThat(Family.PRIMES.nearest(1000, 4)).isEqualTo(Neighbours(null, 1009))
        assertThat(Family.PRIMES.nearest(9999, 4)).isEqualTo(Neighbours(9973, null))
        assertThat(Family.MULTIPLES_OF_13.nearest(1000, 4)).isEqualTo(Neighbours(null, 1001))
        assertThat(Family.MULTIPLES_OF_13.nearest(9998, 4)).isEqualTo(Neighbours(9997, null))
        // The first and the last member have a neighbour on one side only.
        assertThat(Family.SQUARES.nearest(1024, 4)).isEqualTo(Neighbours(null, 1089))
        assertThat(Family.SQUARES.nearest(9801, 4)).isEqualTo(Neighbours(9604, null))
        assertThat(Family.MULTIPLES_OF_9.nearest(9999, 4)).isEqualTo(Neighbours(9990, null))
    }

    @Test
    fun `a member's neighbours are the members on its two sides, never itself`() {
        assertThat(Family.SQUARES.nearest(3025, 4)).isEqualTo(Neighbours(2916, 3136))
        assertThat(Family.MULTIPLES_OF_11.nearest(3003, 4)).isEqualTo(Neighbours(2992, 3014))
        assertThat(Family.PRIMES.nearest(2179, 4)).isEqualTo(Neighbours(2161, 2203))
    }

    @Test
    fun `a number of another length is answered with the members of the length asked for`() {
        // Fewer digits: nothing below, the family's first above. More digits: the other way round.
        assertThat(Family.SQUARES.nearest(123, 4)).isEqualTo(Neighbours(null, 1024))
        assertThat(Family.SQUARES.nearest(0, 4)).isEqualTo(Neighbours(null, 1024))
        assertThat(Family.SQUARES.nearest(-5, 4)).isEqualTo(Neighbours(null, 1024))
        assertThat(Family.SQUARES.nearest(12_345, 4)).isEqualTo(Neighbours(9801, null))
        assertThat(Family.SQUARES.nearest(Long.MAX_VALUE, 4)).isEqualTo(Neighbours(9801, null))
        assertThat(Family.SQUARES.nearest(Long.MIN_VALUE, 4)).isEqualTo(Neighbours(null, 1024))
        assertThat(Family.PRIMES.nearest(5, 1)).isEqualTo(Neighbours(3, 7))
        assertThat(Family.PRIMES.nearest(1, 1)).isEqualTo(Neighbours(null, 2))
        assertThat(Family.MULTIPLES_OF_13.nearest(5, 1)).isEqualTo(Neighbours(null, null))
    }

    @Test
    fun `a count of digits that is not a row's is refused`() {
        assertThrows(IllegalArgumentException::class.java) { Family.SQUARES.nearest(5, 0) }
        assertThrows(IllegalArgumentException::class.java) { Family.SQUARES.members(-1) }
        assertThrows(IllegalArgumentException::class.java) { Family.SQUARES.nearest(5, 10) }
        assertThat(Family.PRIMES.nearest(1_000_000_000, 9)).isEqualTo(Neighbours(999_999_937, null))
        assertThat(Family.PRIMES.members(1)).containsExactly(2L, 3L, 5L, 7L).inOrder()
    }

    @Test
    fun `a member shows why it belongs - its product, its root, its sum, or nothing for a prime`() {
        // The plan's own examples (PLANNING.md §4.1).
        assertThat(Family.MULTIPLES_OF_11.membership(3003)).isEqualTo(Membership.Multiple(11, 273))
        assertThat(Family.SQUARES.membership(3025)).isEqualTo(Membership.Square(55))
        assertThat(Family.TRIANGULAR.membership(3003)).isEqualTo(Membership.Triangular(77))
        assertThat(Family.PRIMES.membership(2179)).isEqualTo(Membership.Prime)
        assertThat(Family.PRIMES.membership(2181)).isNull()
        assertThat(Family.SQUARES.membership(3000)).isNull()
    }

    @Test
    fun `what a member shows gives the member back, over every member to 99 999`() {
        for (family in Family.entries) {
            for (member in members.getValue(family)) {
                val rebuilt = when (val why = family.membership(member)) {
                    is Membership.Multiple -> why.times * why.of.also { assertThat(it).isEqualTo(family.multipleOf) }
                    is Membership.Square -> why.root * why.root
                    is Membership.Triangular -> (1..why.last).sum()
                    Membership.Prime -> member.also { assertThat(family).isEqualTo(Family.PRIMES) }
                    null -> null
                }
                assertWithMessage("$member in $family").that(rebuilt).isEqualTo(member)
            }
        }
    }

    @Test
    fun `the largest numbers are answered exactly, or not at all`() {
        // The largest square and the largest triangular number a Long's arithmetic reaches.
        val root = 3_037_000_499L
        assertThat(Family.SQUARES.membership(root * root)).isEqualTo(Membership.Square(root))
        assertThat(root * root - 1 in Family.SQUARES).isFalse()
        assertThat(Long.MAX_VALUE in Family.SQUARES).isFalse()
        assertThat(Long.MAX_VALUE in Family.MULTIPLES_OF_7).isTrue()
        val last = 1_000_000_000L
        assertThat(Family.TRIANGULAR.membership(last * (last + 1) / 2)).isEqualTo(Membership.Triangular(last))
        assertThat(last * (last + 1) / 2 + 1 in Family.TRIANGULAR).isFalse()
        assertThrows(ArithmeticException::class.java) { Long.MAX_VALUE in Family.TRIANGULAR }
        // A large prime and its composite neighbour: 2³¹ − 1.
        assertThat(2_147_483_647L in Family.PRIMES).isTrue()
        assertThat(2_147_483_649L in Family.PRIMES).isFalse()
    }
}
