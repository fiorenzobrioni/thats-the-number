package com.callbackdev.thatsthenumber.core.domain.scripts.script

import com.callbackdev.thatsthenumber.core.model.scripts.GameSetup
import com.callbackdev.thatsthenumber.core.model.scripts.Refusal
import com.callbackdev.thatsthenumber.core.model.scripts.Script

/**
 * Digits (VISION §6, PLANNING.md §4.1): a number written by position, as everybody writes it. What
 * makes it a script with a spelling is the family: the hidden number belongs to one, said before
 * the game, and every row must belong to it too.
 *
 * A refused row teaches: it is answered with the family's nearest members below and above.
 */
object DigitsScript : NumberScript {
    override val script: Script get() = Script.DIGITS

    override val keys: List<Int> = (0..9).toList()

    /** The decimal digits of [number], from the largest place: 1001 is 1, 0, 0, 1. */
    override fun spell(number: Long): List<Int> {
        require(number >= 0) { "$number is not written in digits alone" }
        return number.toString().map { it - '0' }
    }

    /**
     * The number the digits read as, 0 for an empty row.
     *
     * @throws ArithmeticException when the row is longer than a `Long` holds, which no row of a
     *   level can be.
     */
    override fun value(row: List<Int>): Long =
        row.fold(0L) { number, digit -> Math.addExact(Math.multiplyExact(number, RADIX), digit.toLong()) }

    /**
     * A row that starts with 0 is not a number of its length; a row outside the family is told the
     * family's nearest members, of the row's length, on its two sides.
     */
    override fun check(row: List<Int>, setup: GameSetup): Refusal? {
        if (row.size < setup.tiles) return Refusal.Incomplete
        if (row.first() == 0) return Refusal.LeadingZero
        val family = requireNotNull(setup.family) { "a game of Digits has its family" }
        val number = value(row)
        if (number in family) return null
        val (below, above) = family.nearest(number, setup.tiles)
        return Refusal.NotInFamily(below, above)
    }

    /** The 0 key is quiet while the row is empty: no number of the game starts with it. */
    override fun type(typed: List<Int>, key: Int, setup: GameSetup): List<Int> =
        if (key == 0 && typed.isEmpty()) typed else super.type(typed, key, setup)

    private const val RADIX = 10L
}
