package com.callbackdev.thatsthenumber.core.domain.facts

/*
 * What a number is (PLANNING.md §4.3's clues, §4.7's card): exact, in whole numbers, for any number
 * above zero. The Riddle's clues are read with them, and the number's card will be.
 */

/** A prime: above 1, and divided by 1 and itself alone. */
fun isPrime(x: Int): Boolean {
    if (x < 2) return false
    var d = 2
    while (d <= x / d) {
        if (x % d == 0) return false
        d++
    }
    return true
}

/** A square above 1: 4, 9, 16… (1 is left out, as the clue leaves it out). */
fun isSquare(x: Int): Boolean = x > 1 && exactRoot(x, 2) != null

/** A cube above 1: 8, 27, 64… (1 is left out, as the clue leaves it out). */
fun isCube(x: Int): Boolean = x > 1 && exactRoot(x, 3) != null

/** 1 + 2 + … + k for some k ≥ 1: 1, 3, 6, 10… A number is so when 8x + 1 is a square. */
fun isTriangular(x: Int): Boolean = x >= 1 && exactRoot(Math.addExact(Math.multiplyExact(8, x), 1), 2) != null

/** How many divisors [x] has, 1 and itself among them. */
fun divisorCount(x: Int): Int {
    require(x >= 1) { "$x has no divisors to count" }
    var count = 0
    var d = 1
    while (d <= x / d) {
        if (x % d == 0) count += if (d == x / d) 1 else 2
        d++
    }
    return count
}

/** How many digits [x] has, written in base ten. */
fun digitCount(x: Int): Int {
    require(x >= 0) { "$x is below zero" }
    return x.toString().length
}

/** The sum of [x]'s digits. */
fun digitSum(x: Int): Int {
    require(x >= 0) { "$x is below zero" }
    return x.toString().sumOf { it - '0' }
}

/** Two digits at least, and the same read both ways: 11, 121, 303. */
fun isPalindrome(x: Int): Boolean = x >= 10 && x.toString() == x.toString().reversed()

/** Every digit of [x] different from the others. */
fun hasDistinctDigits(x: Int): Boolean {
    require(x >= 0) { "$x is below zero" }
    val written = x.toString()
    return written.toSet().size == written.length
}

/** The whole number r with r^[power] == [x], or null when there is none. */
private fun exactRoot(x: Int, power: Int): Int? {
    var r = 0
    while (pow(r + 1, power) <= x) r++
    return r.takeIf { pow(it, power) == x.toLong() }
}

private fun pow(base: Int, power: Int): Long {
    var out = 1L
    repeat(power) { out *= base }
    return out
}
