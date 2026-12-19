package com.callbackdev.thatsthenumber.core.domain.facts

import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

class ClassesTest {
    // Each class written a second way, by brute force, and the two compared over every number of the
    // Riddle's ranges and past them.
    private val numbers = 1..2000

    @Test
    fun `prime - divided by 1 and itself alone, 1 not one`() {
        for (x in numbers) {
            val divisors = (1..x).count { x % it == 0 }
            assertThat(isPrime(x)).isEqualTo(divisors == 2)
        }
        assertThat(isPrime(0)).isFalse()
        assertThat(isPrime(-7)).isFalse()
    }

    @Test
    fun `square and cube above 1, triangular from 1`() {
        val squares = (2..44).map { it * it }.toSet()
        val cubes = (2..12).map { it * it * it }.toSet()
        val triangles = (1..62).map { it * (it + 1) / 2 }.toSet()
        for (x in numbers) {
            assertThat(isSquare(x)).isEqualTo(x in squares)
            assertThat(isCube(x)).isEqualTo(x in cubes)
            assertThat(isTriangular(x)).isEqualTo(x in triangles)
        }
        assertThat(isSquare(1)).isFalse()
        assertThat(isCube(1)).isFalse()
        assertThat(isTriangular(1)).isTrue()
        assertThat(isTriangular(0)).isFalse()
    }

    @Test
    fun `the divisors counted, 1 and itself among them`() {
        for (x in numbers) assertThat(divisorCount(x)).isEqualTo((1..x).count { x % it == 0 })
        assertThat(divisorCount(1)).isEqualTo(1)
        assertThat(divisorCount(980)).isEqualTo(18)
        assertThrows(IllegalArgumentException::class.java) { divisorCount(0) }
    }

    @Test
    fun `the digits - their count, their sum, a palindrome of two at least, all different`() {
        assertThat(listOf(0, 9, 10, 99, 100, 999).map(::digitCount)).containsExactly(1, 1, 2, 2, 3, 3).inOrder()
        assertThat(listOf(9, 10, 99, 967).map(::digitSum)).containsExactly(9, 1, 18, 22).inOrder()
        assertThat((1..9).none(::isPalindrome)).isTrue()
        assertThat(listOf(11, 121, 303, 999).all(::isPalindrome)).isTrue()
        assertThat(listOf(10, 12, 123, 990).none(::isPalindrome)).isTrue()
        assertThat(listOf(7, 10, 947, 987).all(::hasDistinctDigits)).isTrue()
        assertThat(listOf(11, 100, 303, 414).none(::hasDistinctDigits)).isTrue()
        assertThrows(IllegalArgumentException::class.java) { digitSum(-1) }
    }

    @Test
    fun `a number past Int's reach throws, never a wrong answer`() {
        assertThrows(ArithmeticException::class.java) { isTriangular(Int.MAX_VALUE) }
    }
}
