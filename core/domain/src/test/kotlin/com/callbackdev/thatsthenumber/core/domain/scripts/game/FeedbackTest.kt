package com.callbackdev.thatsthenumber.core.domain.scripts.game

import com.callbackdev.thatsthenumber.core.domain.scripts.digits
import com.callbackdev.thatsthenumber.core.domain.scripts.numeral
import com.callbackdev.thatsthenumber.core.domain.scripts.script.Roman
import com.callbackdev.thatsthenumber.core.model.scripts.Mark
import com.callbackdev.thatsthenumber.core.model.scripts.Mark.ABSENT
import com.callbackdev.thatsthenumber.core.model.scripts.Mark.ELSEWHERE
import com.callbackdev.thatsthenumber.core.model.scripts.Mark.RIGHT
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test

class FeedbackTest {
    @Test
    fun `the plan's row - 420 against 1386 is right, absent, right, absent, elsewhere`() {
        // Hidden 2 · 3 · 3 · 7 · 11, row 2 · 2 · 3 · 5 · 7: the second 2 has no 2 left to answer it.
        assertThat(Feedback.marks(listOf(2, 2, 3, 5, 7), listOf(2, 3, 3, 7, 11)))
            .containsExactly(RIGHT, ABSENT, RIGHT, ABSENT, ELSEWHERE).inOrder()
    }

    @Test
    fun `the hidden row itself is right in every place, and a row with nothing of it absent in every place`() {
        assertThat(Feedback.marks(listOf(2, 3, 3, 7, 11), listOf(2, 3, 3, 7, 11)))
            .containsExactly(RIGHT, RIGHT, RIGHT, RIGHT, RIGHT).inOrder()
        assertThat(Feedback.marks(listOf(5, 5, 13, 17, 19), listOf(2, 3, 3, 7, 11)))
            .containsExactly(ABSENT, ABSENT, ABSENT, ABSENT, ABSENT).inOrder()
    }

    @Test
    fun `a prime three times in the row and twice in the hidden number - two are answered, the third is absent`() {
        // Hidden 2 · 3 · 3 · 7 · 11 has two 3s. Row 3 · 3 · 3 · 5 · 7: the 3s in the second and the
        // third place are right, and the first 3 finds no 3 left.
        assertThat(Feedback.marks(listOf(3, 3, 3, 5, 7), listOf(2, 3, 3, 7, 11)))
            .containsExactly(ABSENT, RIGHT, RIGHT, ABSENT, ELSEWHERE).inOrder()
        // Hidden 3 · 3 · 5 · 7 · 7, row 2 · 3 · 3 · 3 · 7: one 3 right, one elsewhere, and the third
        // absent, counted left to right.
        assertThat(Feedback.marks(listOf(2, 3, 3, 3, 7), listOf(3, 3, 5, 7, 7)))
            .containsExactly(ABSENT, RIGHT, ELSEWHERE, ABSENT, RIGHT).inOrder()
    }

    @Test
    fun `a tile in its place is answered before one elsewhere, whichever comes first in the row`() {
        // Hidden 2 · 5 · 5 · 5 · 7 has one 7, at the end. Row 7 · 7 · 7 · 7 · 7: only the last is right.
        assertThat(Feedback.marks(listOf(7, 7, 7, 7, 7), listOf(2, 5, 5, 5, 7)))
            .containsExactly(ABSENT, ABSENT, ABSENT, ABSENT, RIGHT).inOrder()
    }

    @Test
    fun `a numeral's repeated letters are counted`() {
        // Hidden DCCXVII (717) has two C. Row CCCXVII (317) has three: the two in their places are
        // right, and the first has no C left to answer it.
        assertThat(marks("CCCXVII", "DCCXVII"))
            .containsExactly(ABSENT, RIGHT, RIGHT, RIGHT, RIGHT, RIGHT, RIGHT).inOrder()
        // Hidden CLXIX (169), row XXXIX (39): the X in the third place and the last are right, and
        // CLXIX has no third X for the two at the start.
        assertThat(marks("XXXIX", "CLXIX")).containsExactly(ABSENT, ABSENT, RIGHT, RIGHT, RIGHT).inOrder()
        // Hidden MMDXI (2511), row MDCXI (1611): the D is there, one place to the right.
        assertThat(marks("MDCXI", "MMDXI")).containsExactly(RIGHT, ELSEWHERE, ABSENT, RIGHT, RIGHT).inOrder()
        // Hidden XVIII (18), row XXIII (23): one X only, so the second is absent.
        assertThat(marks("XXIII", "XVIII")).containsExactly(RIGHT, ABSENT, RIGHT, RIGHT, RIGHT).inOrder()
    }

    @Test
    fun `the digits of 1001 - two 1s and two 0s, each counted`() {
        // Row 1100: a 1 and a 0 in their places, and the other 1 and the other 0 in each other's.
        assertThat(Feedback.marks(digits("1100"), digits("1001")))
            .containsExactly(RIGHT, ELSEWHERE, RIGHT, ELSEWHERE).inOrder()
        // Row 1111: only the two 1s in their places are right, the others have no 1 left.
        assertThat(Feedback.marks(digits("1111"), digits("1001")))
            .containsExactly(RIGHT, ABSENT, ABSENT, RIGHT).inOrder()
        // Row 0110, 1001 backwards in pairs: everything is there, nothing in its place.
        assertThat(Feedback.marks(digits("0110"), digits("1001")))
            .containsExactly(ELSEWHERE, ELSEWHERE, ELSEWHERE, ELSEWHERE).inOrder()
        // Row 1010: the first two in their places, the last two in each other's.
        assertThat(Feedback.marks(digits("1010"), digits("1001")))
            .containsExactly(RIGHT, RIGHT, ELSEWHERE, ELSEWHERE).inOrder()
        // Hidden 1001, row 2000: one 0 right in the second place, one in the third, and no third 0.
        assertThat(Feedback.marks(digits("2000"), digits("1001")))
            .containsExactly(ABSENT, RIGHT, RIGHT, ABSENT).inOrder()
    }

    @Test
    fun `the marks never say more tiles of a kind than the hidden row holds`() {
        // Every row of four digits from 0 to 3 against every hidden one: 256 times 256.
        val rows = (0 until 256).map { n -> List(4) { place -> (n shr (2 * place)) and 3 } }
        for (hidden in rows) {
            for (row in rows) {
                val marks = Feedback.marks(row, hidden)
                for (symbol in 0..3) {
                    val found = row.indices.count { row[it] == symbol && marks[it].found }
                    val expected = minOf(row.count { it == symbol }, hidden.count { it == symbol })
                    assertWithMessage("$row against $hidden, the $symbol").that(found).isEqualTo(expected)
                }
                for (place in row.indices) {
                    assertThat(marks[place] == RIGHT).isEqualTo(row[place] == hidden[place])
                }
            }
        }
    }

    @Test
    fun `a row of another length than the hidden one has no marks`() {
        assertThrows(IllegalArgumentException::class.java) { Feedback.marks(listOf(2, 3), listOf(2, 3, 5)) }
    }

    @Test
    fun `a key takes its symbol's best mark over the rows played`() {
        val hidden = listOf(2, 3, 3, 7, 11)
        val first = listOf(2, 2, 3, 5, 7)
        // The 2 is right once and absent once: right. The 7 is elsewhere, the 5 absent.
        assertThat(Feedback.keys(listOf(first), hidden))
            .containsExactly(2, RIGHT, 3, RIGHT, 5, ABSENT, 7, ELSEWHERE)
        // A second row finds the 7 in its place: elsewhere before, right from now on.
        val second = listOf(5, 5, 5, 7, 11)
        assertThat(Feedback.keys(listOf(first, second), hidden))
            .containsExactly(2, RIGHT, 3, RIGHT, 5, ABSENT, 7, RIGHT, 11, RIGHT)
    }

    @Test
    fun `a key's mark never goes back - right stays right when a later row has the tile elsewhere`() {
        val hidden = numeral("CLXIX")
        val rows = listOf(numeral("CXLIX"), numeral("XCIII"))
        // CXLIX (149), then XCIII (93). The C is right, then elsewhere; the X elsewhere and right
        // in the first row, elsewhere in the second; the I right, then absent twice.
        val keys = Feedback.keys(rows, hidden).mapKeys { Roman.letter(it.key) }
        assertThat(keys).containsExactly('C', RIGHT, 'X', RIGHT, 'L', ELSEWHERE, 'I', RIGHT)
    }

    @Test
    fun `a key never played has no mark`() {
        assertThat(Feedback.keys(emptyList(), listOf(2, 3, 3, 7, 11))).isEmpty()
        assertThat(Feedback.keys(listOf(listOf(2, 2, 2, 2, 2)), listOf(2, 3, 3, 7, 11)).keys).containsExactly(2)
    }

    @Test
    fun `the marks are in order of strength`() {
        assertThat(Mark.entries).containsExactly(ABSENT, ELSEWHERE, RIGHT).inOrder()
        assertThat(ABSENT.found).isFalse()
        assertThat(ELSEWHERE.found).isTrue()
        assertThat(RIGHT.found).isTrue()
    }

    private fun marks(row: String, hidden: String): List<Mark> = Feedback.marks(numeral(row), numeral(hidden))
}
