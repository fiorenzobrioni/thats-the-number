package com.callbackdev.thatsthenumber.core.domain.scripts.script

import com.callbackdev.thatsthenumber.core.domain.scripts.numeral
import com.callbackdev.thatsthenumber.core.domain.scripts.setup
import com.callbackdev.thatsthenumber.core.model.scripts.Refusal
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test

class NumeralsScriptTest {
    /** A game of five letters: 1415 = MCDXV, the vision's own example. */
    private val five = setup(Script.NUMERALS, 1415)

    /** A game of a given length: its hidden number is the first numeral that long. */
    private fun gameOf(letters: Int) = setup(Script.NUMERALS, (1L..3999L).first { Roman.write(it).size == letters })

    private fun check(text: String): Refusal? {
        val row = numeral(text)
        return NumeralsScript.check(row, gameOf(row.size))
    }

    private fun typed(text: String): List<Int> =
        numeral(text).fold(emptyList()) { typed, key -> NumeralsScript.type(typed, key, five) }

    @Test
    fun `the keys are the seven letters, each by its place`() {
        assertThat(NumeralsScript.script).isEqualTo(Script.NUMERALS)
        assertThat(NumeralsScript.keys).containsExactly(0, 1, 2, 3, 4, 5, 6).inOrder()
        assertThat(Roman.text(NumeralsScript.keys)).isEqualTo("IVXLCDM")
        assertThat(NumberScript.daily(Script.NUMERALS)).isSameInstanceAs(NumeralsScript)
    }

    @Test
    fun `a number is spelled as its standard numeral, and a number without one is not`() {
        assertThat(NumeralsScript.spell(1415)).isEqualTo(numeral("MCDXV"))
        assertThat(NumeralsScript.spell(84)).isEqualTo(numeral("LXXXIV"))
        assertThat(NumeralsScript.spell(717)).isEqualTo(numeral("DCCXVII"))
        assertThrows(IllegalArgumentException::class.java) { NumeralsScript.spell(0) }
        assertThrows(IllegalArgumentException::class.java) { NumeralsScript.spell(4000) }
    }

    @Test
    fun `a row's value is the number its letters read as, while it is typed too`() {
        assertThat(NumeralsScript.value(numeral("MCDXV"))).isEqualTo(1415)
        assertThat(NumeralsScript.value(numeral("M"))).isEqualTo(1000)
        assertThat(NumeralsScript.value(numeral("MC"))).isEqualTo(1100)
        assertThat(NumeralsScript.value(numeral("MCD"))).isEqualTo(1400)
        assertThat(NumeralsScript.value(numeral("IIII"))).isEqualTo(4)
        assertThat(NumeralsScript.value(emptyList())).isEqualTo(0)
    }

    @Test
    fun `the letters stay as they are typed, and a key is quiet once the row is full`() {
        assertThat(typed("MCDXV")).isEqualTo(numeral("MCDXV"))
        assertThat(typed("MCDXVI")).isEqualTo(numeral("MCDXV"))
        assertThat(NumeralsScript.arrange(typed("XVI"))).isEqualTo(numeral("XVI"))
        assertThrows(IllegalArgumentException::class.java) { NumeralsScript.type(emptyList(), 7, five) }
    }

    @Test
    fun `Enter does nothing until the row is full`() {
        for (row in listOf("", "M", "MC", "MCD", "MCDX")) {
            assertThat(NumeralsScript.check(numeral(row), five)).isEqualTo(Refusal.Incomplete)
        }
        assertThat(NumeralsScript.check(numeral("MCDXV"), five)).isNull()
    }

    @Test
    fun `IIII is refused - it is written IV`() {
        assertThat(check("IIII")).isEqualTo(Refusal.NotStandard(numeral("IV")))
    }

    @Test
    fun `VV is refused - it is written X`() {
        assertThat(check("VV")).isEqualTo(Refusal.NotStandard(numeral("X")))
    }

    @Test
    fun `IC is refused - it is written XCIX`() {
        assertThat(check("IC")).isEqualTo(Refusal.NotStandard(numeral("XCIX")))
    }

    @Test
    fun `MMMM is refused - numerals stop at 3999`() {
        assertThat(check("MMMM")).isEqualTo(Refusal.OutOfRange)
        assertThat(check("MMMMI")).isEqualTo(Refusal.OutOfRange)
        assertThat(check("MMMMMMM")).isEqualTo(Refusal.OutOfRange)
        // The largest numeral itself is well written.
        assertThat(check("MMMCMXCIX")).isNull()
    }

    @Test
    fun `other rows badly written are told how their number is written`() {
        assertThat(check("VX")).isEqualTo(Refusal.NotStandard(numeral("V")))
        assertThat(check("XXXXX")).isEqualTo(Refusal.NotStandard(numeral("L")))
        assertThat(check("LXXXX")).isEqualTo(Refusal.NotStandard(numeral("XC")))
        assertThat(check("IIIII")).isEqualTo(Refusal.NotStandard(numeral("V")))
        assertThat(check("MCMIC")).isEqualTo(Refusal.NotStandard(numeral("MCMXCIX")))
        assertThat(check("DCCCC")).isEqualTo(Refusal.NotStandard(numeral("CM")))
    }

    @Test
    fun `every numeral from 1 to 3999 is accepted in a game of its length`() {
        val games = (1..15).associateWith(::gameOf)
        for (number in 1L..3999L) {
            val row = NumeralsScript.spell(number)
            assertWithMessage("$number").that(NumeralsScript.check(row, games.getValue(row.size))).isNull()
            assertWithMessage("$number").that(NumeralsScript.value(row)).isEqualTo(number)
        }
    }

    @Test
    fun `of every row of five, six and seven letters, the well-written ones are the pool's numerals and no other`() {
        // All 7⁵ + 7⁶ + 7⁷ rows of the daily's three lengths, 957 999 of them.
        for (letters in 5..7) {
            val game = gameOf(letters)
            val expected = (1L..3999L).map(Roman::write).filter { it.size == letters }.toSet()
            val accepted = HashSet<List<Int>>()
            val row = IntArray(letters)
            do {
                val tiles = row.toList()
                when (val refusal = NumeralsScript.check(tiles, game)) {
                    null -> accepted += tiles

                    // What a refusal says is true: the row reads as that number, written otherwise.
                    is Refusal.NotStandard -> {
                        assertThat(Roman.read(refusal.written)).isEqualTo(Roman.read(tiles))
                        assertThat(refusal.written).isNotEqualTo(tiles)
                    }

                    Refusal.OutOfRange -> assertThat(Roman.read(tiles)).isAtLeast(4000)

                    else -> throw AssertionError("${Roman.text(tiles)} refused with $refusal")
                }
            } while (next(row))
            assertWithMessage("$letters letters").that(accepted).isEqualTo(expected)
        }
    }

    /** The row after [row], counting in base seven; false after the last. */
    private fun next(row: IntArray): Boolean {
        for (place in row.indices.reversed()) {
            if (row[place] < 6) {
                row[place]++
                return true
            }
            row[place] = 0
        }
        return false
    }

    @Test
    fun `the daily's lengths hold 389, 573 and 691 numerals`() {
        // PLANNING.md §4.9's counts, from tools/measure/daily_attempts.py.
        val byLength = (1L..3999L).groupingBy { NumeralsScript.spell(it).size }.eachCount()
        assertThat(byLength[5]).isEqualTo(389)
        assertThat(byLength[6]).isEqualTo(573)
        assertThat(byLength[7]).isEqualTo(691)
    }
}
