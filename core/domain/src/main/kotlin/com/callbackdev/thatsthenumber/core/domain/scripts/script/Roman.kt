package com.callbackdev.thatsthenumber.core.domain.scripts.script

/**
 * Roman numerals (PLANNING.md §4.1). A letter is a tile: its place among I V X L C D M, 0 to 6.
 *
 * [write] is strict and [read] is lenient, on purpose: a row is well written when writing what it
 * reads as gives the row back, and a row that is not can still be told what it would be ("IIII is
 * written IV").
 */
object Roman {
    /** The seven letters in ascending order: a tile is a letter's place here. */
    const val LETTERS: String = "IVXLCDM"

    /** The smallest and the largest number with a standard numeral: I and MMMCMXCIX. */
    const val MIN: Long = 1
    const val MAX: Long = 3999

    private val VALUES = longArrayOf(1, 5, 10, 50, 100, 500, 1000)

    private const val I = 0
    private const val V = 1
    private const val X = 2
    private const val L = 3
    private const val C = 4
    private const val D = 5
    private const val M = 6

    /**
     * What a standard numeral is made of, from the largest: the seven letters and the six
     * subtractive pairs (IV, IX, XL, XC, CD, CM). A number is written by taking each as many times
     * as it fits.
     */
    private val PARTS: List<Pair<Long, List<Int>>> = listOf(
        1000L to listOf(M),
        900L to listOf(C, M),
        500L to listOf(D),
        400L to listOf(C, D),
        100L to listOf(C),
        90L to listOf(X, C),
        50L to listOf(L),
        40L to listOf(X, L),
        10L to listOf(X),
        9L to listOf(I, X),
        5L to listOf(V),
        4L to listOf(I, V),
        1L to listOf(I),
    )

    /**
     * The standard numeral of [number], as tiles: 1994 is M CM XC IV.
     *
     * @throws IllegalArgumentException below [MIN] or above [MAX], where there is none.
     */
    fun write(number: Long): List<Int> {
        require(number in MIN..MAX) { "$number has no standard numeral" }
        val letters = ArrayList<Int>()
        var left = number
        for ((value, part) in PARTS) {
            while (left >= value) {
                letters += part
                left -= value
            }
        }
        return letters
    }

    /**
     * The number any row of [letters] reads as, well written or not: left to right, a letter smaller
     * than the one after it is taken away, every other is added. IIII is 4, IC is 99, VX is 5, and
     * an empty row is 0. A row of letters always reads as a positive number: what a letter can have
     * taken from it is less than the letter.
     */
    fun read(letters: List<Int>): Long {
        var total = 0L
        for (i in letters.indices) {
            val value = valueOf(letters[i])
            val next = if (i + 1 < letters.size) valueOf(letters[i + 1]) else 0L
            if (value < next) total -= value else total += value
        }
        return total
    }

    /** Whether [letters] are the standard numeral of the number they read as. */
    fun isStandard(letters: List<Int>): Boolean {
        val number = read(letters)
        return number in MIN..MAX && write(number) == letters
    }

    /** The letter a tile is. */
    fun letter(tile: Int): Char {
        require(tile in LETTERS.indices) { "$tile is not a letter's place" }
        return LETTERS[tile]
    }

    /** A row of [letters] as it is written: MCDXV. */
    fun text(letters: List<Int>): String = String(CharArray(letters.size) { letter(letters[it]) })

    /** What one letter is worth. */
    fun valueOf(tile: Int): Long {
        require(tile in LETTERS.indices) { "$tile is not a letter's place" }
        return VALUES[tile]
    }
}
