package com.callbackdev.thatsthenumber.core.domain.notebook

import com.callbackdev.thatsthenumber.core.domain.FactsReference
import com.callbackdev.thatsthenumber.core.domain.progress.Records.FIRST
import com.callbackdev.thatsthenumber.core.domain.progress.Records.daily
import com.callbackdev.thatsthenumber.core.domain.progress.Records.free
import com.callbackdev.thatsthenumber.core.model.GameKind.RIDDLE
import com.callbackdev.thatsthenumber.core.model.GameKind.TARGET
import com.callbackdev.thatsthenumber.core.model.GameStatus.LOST
import com.callbackdev.thatsthenumber.core.model.Level.ADVANCED
import com.callbackdev.thatsthenumber.core.model.Level.BASE
import com.callbackdev.thatsthenumber.core.model.Level.INTERMEDIATE
import com.callbackdev.thatsthenumber.core.model.NotebookEntry
import com.callbackdev.thatsthenumber.core.model.NumberFact
import com.callbackdev.thatsthenumber.core.model.NumberStanding
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

/** The Notebook (PLANNING.md §4.14, §4.12): computed from the counted games, in pages of a hundred. */
class NotebookTest {
    @Test
    fun `a number met by a Target and a Riddle, at two levels, found, missed and helped`() {
        val games = listOf(
            daily(TARGET, BASE, FIRST, number = 55, helps = 1),
            daily(RIDDLE, INTERMEDIATE, FIRST.plusDays(3), number = 55, status = LOST),
            free(RIDDLE, BASE, on = FIRST.plusDays(5), number = 55),
        )
        val notebook = Notebook.of(games)
        assertThat(notebook.size).isEqualTo(1)
        val entry = notebook.entries.getValue(55)
        assertThat(entry).isEqualTo(NotebookEntry(55, FIRST, FIRST.plusDays(5), 1, 1, 1))
        assertThat(entry.timesMet).isEqualTo(3)
        assertThat(entry.standing).isEqualTo(NumberStanding.FOUND)
    }

    @Test
    fun `a standing is the best the number had`() {
        val helped = Notebook.of(listOf(daily(TARGET, BASE, FIRST, number = 55, helps = 2)))
        assertThat(helped.entries.getValue(55).standing).isEqualTo(NumberStanding.FOUND_WITH_HELP)
        val missed = Notebook.of(listOf(daily(TARGET, BASE, FIRST, number = 55, status = LOST)))
        assertThat(missed.entries.getValue(55).standing).isEqualTo(NumberStanding.MISSED)
        // A free game left enters as missed: its number was shown.
        val left = Notebook.of(listOf(free(RIDDLE, BASE, number = 12, status = LOST, left = true, moves = 1)))
        assertThat(left.entries.getValue(12).standing).isEqualTo(NumberStanding.MISSED)
    }

    @Test
    fun `a number's day is a daily's date, a free game's start, a day caught up its own date`() {
        val games = listOf(
            daily(RIDDLE, BASE, FIRST.plusDays(2), number = 30, lateBy = 6),
            free(RIDDLE, BASE, on = FIRST.plusDays(1), number = 30),
        )
        val entry = Notebook.of(games).entries.getValue(30)
        assertThat(entry.firstMet).isEqualTo(FIRST.plusDays(1))
        assertThat(entry.lastMet).isEqualTo(FIRST.plusDays(2))
    }

    @Test
    fun `the latest number is the game ended last, the later id between two ended at once`() {
        val a = daily(TARGET, BASE, FIRST, number = 55, finishedAt = 9000)
        val b = daily(RIDDLE, BASE, FIRST, number = 31, finishedAt = 9000)
        val c = daily(RIDDLE, INTERMEDIATE, FIRST, number = 90, finishedAt = 2000)
        assertThat(Notebook.of(listOf(b, c, a)).latest).isEqualTo(31)
        assertThat(Notebook.of(emptyList()).latest).isNull()
    }

    @Test
    fun `ten pages to 999, the last of ninety-nine, a page past it with a number met there`() {
        val notebook = Notebook.of(
            listOf(daily(RIDDLE, BASE, FIRST, number = 7), daily(RIDDLE, ADVANCED, FIRST, number = 999)),
        )
        assertThat(notebook.hundreds).isEqualTo(10)
        assertThat(notebook.page(0).map { it.number }).isEqualTo((1..100).toList())
        assertThat(notebook.page(9).map { it.number }).isEqualTo((901..999).toList())
        assertThat(notebook.page(0).first { it.number == 7 }.standing).isEqualTo(NumberStanding.FOUND)
        assertThat(notebook.page(0).first { it.number == 8 }.standing).isNull()
        assertThat(notebook.page(9).last().standing).isEqualTo(NumberStanding.FOUND)
        assertThrows(IllegalArgumentException::class.java) { notebook.page(10) }
        // A later game's number past 999 brings its page.
        val past = Notebook.of(listOf(free(RIDDLE, ADVANCED, number = 1024)))
        assertThat(past.hundreds).isEqualTo(11)
        assertThat(past.page(10).map { it.number }).isEqualTo((1000..1099).toList())
    }

    @Test
    fun `a number's page`() {
        assertThat(Notebook.hundredOf(1)).isEqualTo(0)
        assertThat(Notebook.hundredOf(100)).isEqualTo(0)
        assertThat(Notebook.hundredOf(101)).isEqualTo(1)
        assertThat(Notebook.hundredOf(999)).isEqualTo(9)
        assertThat(Notebook.hundredOf(1000)).isEqualTo(10)
        assertThrows(IllegalArgumentException::class.java) { Notebook.hundredOf(0) }
    }

    @Test
    fun `each lens on the first hundred is the reference's, met or not`() {
        val notebook = Notebook.of(
            listOf(daily(RIDDLE, BASE, FIRST, number = 31), daily(RIDDLE, BASE, FIRST, number = 36)),
        )
        val counts = NumberFact.entries.associateWith { notebook.lens(it, 0).numbers.size }
        assertThat(counts).containsExactly(
            NumberFact.PRIME, 25,
            NumberFact.SQUARE, 9,
            NumberFact.CUBE, 3,
            NumberFact.TRIANGULAR, 12,
            NumberFact.FIBONACCI, 9,
            NumberFact.POWER_OF_TWO, 6,
            NumberFact.PERFECT, 2,
            NumberFact.ABUNDANT, 22,
            NumberFact.PALINDROME, 9,
        )
        assertThat(notebook.lens(NumberFact.PRIME, 0).met).isEqualTo(1)
        assertThat(notebook.lens(NumberFact.SQUARE, 0).met).isEqualTo(1)
        assertThat(notebook.lens(NumberFact.TRIANGULAR, 0).met).isEqualTo(1)
        assertThat(notebook.lens(NumberFact.CUBE, 0).met).isEqualTo(0)
        // The unit is in no lens.
        assertThat(NumberFact.entries.none { 1 in notebook.lens(it, 0).numbers }).isTrue()
        // The ten pages' lenses together are the reference's counts to 999.
        for (fact in NumberFact.entries) {
            assertThat((0 until 10).sumOf { notebook.lens(fact, it).numbers.size })
                .isEqualTo(FactsReference.TO_999.getValue(fact).count)
        }
    }
}
