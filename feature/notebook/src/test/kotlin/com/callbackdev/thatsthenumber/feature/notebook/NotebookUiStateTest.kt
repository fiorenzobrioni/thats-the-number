package com.callbackdev.thatsthenumber.feature.notebook

import com.callbackdev.thatsthenumber.core.domain.notebook.Notebook
import com.callbackdev.thatsthenumber.core.model.NumberFact
import com.callbackdev.thatsthenumber.feature.notebook.Pages.Ended
import com.callbackdev.thatsthenumber.feature.notebook.Pages.firstHundred
import com.callbackdev.thatsthenumber.feature.notebook.Pages.month
import com.google.common.truth.Truth.assertThat
import org.junit.Test
import java.time.LocalDate

/** The Notebook's state from the counted games and what the page holds (PLANNING.md §4.14, §7.16), with no database. */
class NotebookUiStateTest {
    @Test
    fun `the page opens on the hundred of the number met last, with that number opened`() {
        val page = NotebookUiState.of(month)
        assertThat(page.size).isEqualTo(14)
        assertThat(page.page.hundred).isEqualTo(0)
        assertThat(page.page.range).isEqualTo(1..100)
        assertThat(page.opened?.number).isEqualTo(12)
        assertThat(page.opened?.entry?.timesMet).isEqualTo(3)
        assertThat(page.opened?.card?.number).isEqualTo(12)
        assertThat(page.page.cells.single { it.opened }.number).isEqualTo(12)
        assertThat(page.previous).isNull()
        assertThat(page.next).isEqualTo(1)
    }

    @Test
    fun `a hundred's cells are its numbers, each in its standing, a number not met with none`() {
        val page = NotebookUiState.of(month).page
        assertThat(page.cells.map { it.number }).isEqualTo((1..100).toList())
        assertThat(page.cells.filter { it.met }.associate { it.number to it.standing }).isEqualTo(firstHundred)
        assertThat(page.met).isEqualTo(10)
        assertThat(page.cells.single { it.number == 2 }.met).isFalse()
    }

    @Test
    fun `the tenth hundred has ninety-nine numbers, and the pages stop at 999`() {
        val page = NotebookUiState.of(month, hundred = 9)
        assertThat(page.page.range).isEqualTo(901..999)
        assertThat(page.page.cells).hasSize(99)
        assertThat(page.next).isNull()
        assertThat(page.previous).isEqualTo(8)
        // A hundred asked for past the last is brought back to it.
        assertThat(NotebookUiState.of(month, hundred = 40).page.hundred).isEqualTo(9)
    }

    @Test
    fun `a number past 999 gives its hundred a page`() {
        val far = Pages.notebook(Triple(1729, LocalDate.of(2027, 2, 1), Ended.FOUND))
        val page = NotebookUiState.of(far)
        assertThat(page.page.range).isEqualTo(1700..1799)
        assertThat(page.opened?.number).isEqualTo(1729)
        assertThat(page.next).isNull()
        assertThat(page.previous).isEqualTo(Notebook.hundredOf(1729) - 1)
    }

    @Test
    fun `once the page has opened, the number opened is the one touched, or none`() {
        assertThat(NotebookUiState.of(month, hundred = 0, opened = null).opened).isNull()
        assertThat(NotebookUiState.of(month, hundred = 0, opened = 28).opened?.number).isEqualTo(28)
        // Not met, or on another hundred: nothing is opened.
        assertThat(NotebookUiState.of(month, hundred = 0, opened = 2).opened).isNull()
        assertThat(NotebookUiState.of(month, hundred = 1, opened = 28).opened).isNull()
        assertThat(NotebookUiState.of(month, hundred = 1, opened = 144).page.cells.single { it.opened }.number)
            .isEqualTo(144)
    }

    @Test
    fun `a lens rings every number of the hundred it holds for, met or not, and counts the ones met`() {
        val page = NotebookUiState.of(month, lens = NumberFact.PRIME)
        val primes =
            listOf(2, 3, 5, 7, 11, 13, 17, 19, 23, 29, 31, 37, 41, 43, 47, 53, 59, 61, 67, 71, 73, 79, 83, 89, 97)
        assertThat(page.page.cells.filter { it.lensed }.map { it.number }).isEqualTo(primes)
        // 5, 17, 89 and 97: 17 missed is met too.
        assertThat(page.lens).isEqualTo(LensUi(NumberFact.PRIME, 25, 4))
        val perfect = NotebookUiState.of(month, hundred = 1, lens = NumberFact.PERFECT)
        assertThat(perfect.lens).isEqualTo(LensUi(NumberFact.PERFECT, 0, 0))
        assertThat(perfect.page.cells.none { it.lensed }).isTrue()
    }

    @Test
    fun `a number typed is found on its hundred when met`() {
        val page = NotebookUiState.of(month)
        assertThat(page.find(144)).isEqualTo(1)
        assertThat(page.find(840)).isEqualTo(8)
        assertThat(page.find(212)).isEqualTo(2)
        assertThat(page.find(213)).isNull()
    }

    @Test
    fun `the field keeps one to three digits, never a 0 first`() {
        assertThat(NotebookUiState.typed("144")).isEqualTo("144")
        assertThat(NotebookUiState.typed("0")).isEmpty()
        assertThat(NotebookUiState.typed("007")).isEqualTo("7")
        assertThat(NotebookUiState.typed("1a2-3")).isEqualTo("123")
        assertThat(NotebookUiState.typed("1729")).isEqualTo("172")
        assertThat(NotebookUiState.typed(" 12 ")).isEqualTo("12")
    }

    @Test
    fun `an empty notebook shows its first hundred, nothing met and nothing opened`() {
        val page = NotebookUiState.of(Notebook.of(emptyList()))
        assertThat(page.empty).isTrue()
        assertThat(page.page.hundred).isEqualTo(0)
        assertThat(page.page.met).isEqualTo(0)
        assertThat(page.opened).isNull()
    }

    @Test
    fun `one of the Lattice's seven numbers has a door to its grids, and no other`() {
        // The ladder's seven have it, 12 among them, and 13 has none.
        val games = (1..40).map { Triple(it, LocalDate.of(2027, 1, 14), Ended.FOUND) }
        val notebook = Pages.notebook(*games.toTypedArray())
        fun door(number: Int) =
            checkNotNull(NotebookUiState.of(notebook, 0, number, solved = mapOf(12 to 3, 8 to 20)).opened).grids
        assertThat((1..40).filter { door(it) != null }).containsExactly(6, 8, 12, 18, 24, 30, 36)
        assertThat(door(12)).isEqualTo(GridsUi(3, 150))
        assertThat(door(8)).isEqualTo(GridsUi(20, 20))
        assertThat(door(36)).isEqualTo(GridsUi(0, 150))
    }
}
