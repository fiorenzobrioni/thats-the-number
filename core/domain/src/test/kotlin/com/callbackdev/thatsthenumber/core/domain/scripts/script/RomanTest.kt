package com.callbackdev.thatsthenumber.core.domain.scripts.script

import com.callbackdev.thatsthenumber.core.domain.scripts.numeral
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test

class RomanTest {
    /**
     * What a standard numeral looks like, said without the algorithm that writes one: thousands,
     * hundreds, tens and units in this order, each either a subtractive pair or its five and up to
     * three of its ones.
     */
    private val standard = Regex("M{0,3}(CM|CD|D?C{0,3})(XC|XL|L?X{0,3})(IX|IV|V?I{0,3})")

    private fun written(number: Long): String = Roman.text(Roman.write(number))

    @Test
    fun `every number from 1 to 3999 is written as a standard numeral, and read back`() {
        for (number in 1L..3999L) {
            val letters = Roman.write(number)
            assertWithMessage("$number").that(Roman.text(letters)).matches(standard.pattern)
            assertWithMessage("$number").that(Roman.read(letters)).isEqualTo(number)
            assertWithMessage("$number").that(Roman.isStandard(letters)).isTrue()
        }
    }

    @Test
    fun `no two numbers share a numeral`() {
        assertThat((1L..3999L).map(::written).toSet()).hasSize(3999)
    }

    @Test
    fun `the numerals everybody knows`() {
        val known = mapOf(
            1L to "I", 2L to "II", 3L to "III", 4L to "IV", 5L to "V", 6L to "VI", 9L to "IX", 10L to "X",
            14L to "XIV", 40L to "XL", 49L to "XLIX", 84L to "LXXXIV", 90L to "XC", 99L to "XCIX", 400L to "CD",
            444L to "CDXLIV", 900L to "CM", 1415L to "MCDXV", 1994L to "MCMXCIV", 2026L to "MMXXVI",
            3888L to "MMMDCCCLXXXVIII", 3999L to "MMMCMXCIX",
        )
        for ((number, text) in known) {
            assertWithMessage("$number").that(written(number)).isEqualTo(text)
            assertWithMessage(text).that(Roman.read(numeral(text))).isEqualTo(number)
        }
    }

    @Test
    fun `the longest numeral is 3888, of fifteen letters`() {
        val longest = (1L..3999L).maxBy { Roman.write(it).size }
        assertThat(longest).isEqualTo(3888)
        assertThat(Roman.write(longest)).hasSize(15)
    }

    @Test
    fun `nothing is written below 1 or above 3999`() {
        for (number in listOf(0L, -1L, 4000L, 10_000L, Long.MAX_VALUE, Long.MIN_VALUE)) {
            assertThrows(IllegalArgumentException::class.java) { Roman.write(number) }
        }
    }

    @Test
    fun `a row is read leniently - a letter smaller than the next is taken away, every other added`() {
        assertThat(Roman.read(numeral("IIII"))).isEqualTo(4)
        assertThat(Roman.read(numeral("IC"))).isEqualTo(99)
        assertThat(Roman.read(numeral("VX"))).isEqualTo(5)
        assertThat(Roman.read(numeral("VV"))).isEqualTo(10)
        assertThat(Roman.read(numeral("MMMM"))).isEqualTo(4000)
        assertThat(Roman.read(numeral("IIV"))).isEqualTo(5)
        assertThat(Roman.read(numeral("IVXLCDM"))).isEqualTo(334)
        assertThat(Roman.read(numeral("MDCLXVI"))).isEqualTo(1666)
        assertThat(Roman.read(emptyList())).isEqualTo(0)
    }

    @Test
    fun `a row badly written is not standard, and neither is one above 3999 or an empty one`() {
        for (text in listOf("IIII", "VV", "IC", "VX", "IIV", "MMMM", "XXXX", "LL", "IM", "")) {
            assertWithMessage(text).that(Roman.isStandard(numeral(text))).isFalse()
        }
    }

    @Test
    fun `every row of letters reads as a positive number`() {
        // All 7 + 49 + 343 + 2401 + 16 807 rows of one to five letters.
        var rows = listOf(emptyList<Int>())
        repeat(5) {
            rows = rows.flatMap { row -> Roman.LETTERS.indices.map { row + it } }
            for (row in rows) assertWithMessage(Roman.text(row)).that(Roman.read(row)).isAtLeast(1)
        }
    }

    @Test
    fun `a letter is its place among I V X L C D M`() {
        assertThat(Roman.LETTERS).isEqualTo("IVXLCDM")
        assertThat(
            Roman.LETTERS.indices.map(Roman::valueOf),
        ).containsExactly(1L, 5L, 10L, 50L, 100L, 500L, 1000L).inOrder()
        assertThat(Roman.letter(0)).isEqualTo('I')
        assertThat(Roman.letter(6)).isEqualTo('M')
        assertThat(Roman.text(listOf(6, 4, 5, 2, 1))).isEqualTo("MCDXV")
        assertThrows(IllegalArgumentException::class.java) { Roman.letter(7) }
        assertThrows(IllegalArgumentException::class.java) { Roman.valueOf(-1) }
        assertThrows(IllegalArgumentException::class.java) { Roman.read(listOf(0, 9)) }
    }
}
