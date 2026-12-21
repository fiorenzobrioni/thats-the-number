package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.model.JoinRule
import com.callbackdev.thatsthenumber.core.model.JoinRule.QUOTIENT
import com.callbackdev.thatsthenumber.core.model.JoinRule.SUM
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideBoard
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Assert.assertThrows
import org.junit.Test

/** The push (PLANNING.md §4.10, §4.12's «Slide's pushes»): every case under both rules, in the four directions. */
class SlidesTest {
    /**
     * [values] laid on [push]'s line [line] from its wall, pushed, and read back from the wall: the
     * same case in every direction, on a row for left and right, on a column for up and down.
     */
    private fun pushedLine(values: List<Int>, push: Push, rule: JoinRule, line: Int = 1): Pair<List<Int>, Pushed> {
        val cells = Slides.lines.getValue(push)[line]
        val board = SlideBoard(
            List(SlideBoard.CELLS) { cell ->
                cells.indexOf(cell).let {
                    if (it >=
                        0
                    ) {
                        values[it]
                    } else {
                        0
                    }
                }
            },
        )
        val pushed = Slides.push(board, push, rule)
        return cells.map { pushed.board[it] } to pushed
    }

    private fun assertLine(values: List<Int>, rule: JoinRule, expected: List<Int>) {
        for (push in Push.entries) {
            val (after, _) = pushedLine(values, push, rule)
            assertWithMessage("$values pushed ${push.name}").that(after).isEqualTo(expected)
        }
    }

    @Test
    fun `the lines run from each wall`() {
        assertThat(Slides.lines.getValue(Push.LEFT)[0]).containsExactly(0, 1, 2, 3).inOrder()
        assertThat(Slides.lines.getValue(Push.RIGHT)[0]).containsExactly(3, 2, 1, 0).inOrder()
        assertThat(Slides.lines.getValue(Push.UP)[2]).containsExactly(2, 6, 10, 14).inOrder()
        assertThat(Slides.lines.getValue(Push.DOWN)[2]).containsExactly(14, 10, 6, 2).inOrder()
        for (lines in Slides.lines.values) assertThat(lines.flatten().sorted()).isEqualTo((0 until 16).toList())
    }

    @Test
    fun `under SUM the classic's joins, a tile joining once a push`() {
        assertLine(listOf(2, 2, 2, 2), SUM, listOf(4, 4, 0, 0))
        assertLine(listOf(4, 2, 2, 0), SUM, listOf(4, 4, 0, 0))
        assertLine(listOf(2, 0, 2, 4), SUM, listOf(4, 4, 0, 0))
        assertLine(listOf(8, 4, 4, 0), SUM, listOf(8, 8, 0, 0))
        assertLine(listOf(2, 2, 4, 4), SUM, listOf(4, 8, 0, 0))
        assertLine(listOf(0, 0, 0, 2), SUM, listOf(2, 0, 0, 0))
        assertLine(listOf(2, 4, 8, 16), SUM, listOf(2, 4, 8, 16))
    }

    @Test
    fun `under QUOTIENT equal tiles vanish, a divisor leaves the quotient, a pair that vanishes leaves room`() {
        assertLine(listOf(12, 3, 0, 0), QUOTIENT, listOf(4, 0, 0, 0))
        assertLine(listOf(3, 12, 0, 0), QUOTIENT, listOf(4, 0, 0, 0))
        assertLine(listOf(6, 6, 0, 0), QUOTIENT, listOf(0, 0, 0, 0))
        assertLine(listOf(3, 2, 2, 6), QUOTIENT, listOf(2, 0, 0, 0))
        assertLine(listOf(5, 7, 0, 0), QUOTIENT, listOf(5, 7, 0, 0))
        assertLine(listOf(2, 4, 8, 0), QUOTIENT, listOf(2, 8, 0, 0))
        assertLine(listOf(0, 9, 0, 9), QUOTIENT, listOf(0, 0, 0, 0))
    }

    @Test
    fun `a push says where every tile went, what met, and what it made`() {
        val (_, sum) = pushedLine(listOf(2, 0, 2, 4), Push.LEFT, SUM, line = 0)
        assertThat(sum.slid).containsExactly(Slid(0, 0), Slid(2, 0), Slid(3, 1)).inOrder()
        assertThat(sum.joins).containsExactly(Join(0, 2, 2, 4))
        assertThat(sum.made).isEqualTo(4)
        assertThat(sum.changed).isTrue()

        val (_, quotient) = pushedLine(listOf(3, 2, 2, 6), Push.LEFT, QUOTIENT, line = 0)
        assertThat(quotient.slid).containsExactly(Slid(0, 0), Slid(1, 1), Slid(2, 1), Slid(3, 0)).inOrder()
        assertThat(quotient.joins).containsExactly(Join(1, 2, 2, 0), Join(0, 3, 6, 2)).inOrder()
        assertThat(quotient.joins.first().vanished).isTrue()
        assertThat(quotient.made).isEqualTo(2)

        // The reference's board (tools/reference/slide.py) pushed every way.
        val board = SlideBoard(listOf(3, 2, 2, 6, 12, 3, 0, 0, 2, 4, 8, 0, 5, 7, 0, 0))
        val expected = mapOf(
            Push.LEFT to (listOf(2, 0, 0, 0, 4, 0, 0, 0, 2, 8, 0, 0, 5, 7, 0, 0) to 8),
            Push.UP to (listOf(4, 2, 4, 6, 2, 3, 0, 0, 5, 4, 0, 0, 0, 7, 0, 0) to 8),
            Push.RIGHT to (listOf(0, 3, 2, 3, 0, 0, 0, 4, 0, 0, 2, 2, 0, 0, 5, 7) to 9),
            Push.DOWN to (listOf(0, 2, 0, 0, 3, 3, 0, 0, 6, 4, 0, 0, 5, 7, 4, 6) to 10),
        )
        for ((push, after) in expected) {
            val pushed = Slides.push(board, push, QUOTIENT)
            assertWithMessage(push.name).that(pushed.board.cells to pushed.made).isEqualTo(after)
        }
    }

    @Test
    fun `a push that changes nothing is no move`() {
        for (rule in JoinRule.entries) {
            val (after, pushed) = pushedLine(
                listOf(2, 4, 8, 16).map {
                    if (rule ==
                        QUOTIENT
                    ) {
                        it + 1
                    } else {
                        it
                    }
                },
                Push.UP,
                rule,
            )
            assertThat(pushed.changed).isFalse()
            assertThat(pushed.joins).isEmpty()
            assertThat(pushed.made).isEqualTo(0)
            assertThat(after).isEqualTo(listOf(2, 4, 8, 16).map { if (rule == QUOTIENT) it + 1 else it })
        }
        assertThat(Slides.push(SlideBoard.EMPTY, Push.LEFT, SUM).changed).isFalse()
        // A full board where nothing meets: no push changes it.
        val full = SlideBoard(List(16) { if ((it / 4 + it % 4) % 2 == 0) 2 else 4 })
        assertThat(Slides.anyMove(full, SUM)).isFalse()
    }

    @Test
    fun `a sum past an Int throws`() {
        val huge = SlideBoard(listOf(1 shl 30, 1 shl 30) + List(14) { 0 })
        assertThrows(ArithmeticException::class.java) { Slides.push(huge, Push.LEFT, SUM) }
        // The largest tile a board of sixteen can hold, 2¹⁷, is far from it.
        val largest = SlideBoard(listOf(1 shl 16, 1 shl 16) + List(14) { 0 })
        assertThat(Slides.push(largest, Push.LEFT, SUM).board[0]).isEqualTo(131_072)
    }
}
