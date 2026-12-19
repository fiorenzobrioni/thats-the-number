package com.callbackdev.thatsthenumber.core.domain.scripts.script

import com.callbackdev.thatsthenumber.core.model.scripts.GameSetup
import com.callbackdev.thatsthenumber.core.model.scripts.Refusal
import com.callbackdev.thatsthenumber.core.model.scripts.Script

/**
 * Numerals (VISION §6, PLANNING.md §4.1): a number written by adding and subtracting, as its Roman
 * numeral. The gentle script: its grammar says a great deal.
 *
 * A row has as many places as the hidden numeral has letters, and must be the standard numeral of a
 * number from 1 to 3999. So a well-written full row always has the hidden numeral's length.
 */
object NumeralsScript : NumberScript {
    override val script: Script get() = Script.NUMERALS

    /** The seven letters, each by its place among I V X L C D M. */
    override val keys: List<Int> = Roman.LETTERS.indices.toList()

    override fun spell(number: Long): List<Int> = Roman.write(number)

    /** What the letters read as, leniently: a row not yet whole, or badly written, still has its number. */
    override fun value(row: List<Int>): Long = Roman.read(row)

    /**
     * A row above 3999 is told that numerals stop there; any other row that is not the standard
     * numeral of what it reads as is told how that number is written.
     */
    override fun check(row: List<Int>, setup: GameSetup): Refusal? {
        if (row.size < setup.tiles) return Refusal.Incomplete
        val read = Roman.read(row)
        if (read > Roman.MAX) return Refusal.OutOfRange
        val written = Roman.write(read)
        return if (written == row) null else Refusal.NotStandard(written)
    }
}
