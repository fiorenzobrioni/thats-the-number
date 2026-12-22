package com.callbackdev.thatsthenumber.feature.lattice

import com.callbackdev.thatsthenumber.core.domain.lattice.Clashes
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeGrids
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeNotesOf
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattices
import com.callbackdev.thatsthenumber.core.model.Clash
import com.callbackdev.thatsthenumber.core.model.LatticeHint
import com.callbackdev.thatsthenumber.core.model.LatticeLine
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.LatticeReason
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Relation
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.almost
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.clashing
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.filled
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.grid
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.noted
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.open
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.put
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.quietlyWrong
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.solved
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

/** The grid's page made from its game alone (PLANNING.md §7.28), on the ladder's own grids. */
class LatticeUiStateTest {
    @Test
    fun `every cell carries what the grid says of it, at every moment of a game`() {
        for (number in LatticeLadder.NUMBERS) {
            val start = grid(number, LatticeLadder.levels(number).last(), 1)
            val frame = Lattices.of(number)
            for (count in 0..start.open().size step 5) {
                val state = start.filled(count)
                val page = LatticeUiState.of(state)
                assertThat(page.cells.map { it.number ?: 0 }).isEqualTo(state.numbers)
                assertThat(page.cells.filter { it.given }.map { it.cell }.toSet()).isEqualTo(state.grid.given)
                assertThat(page.cells.none { it.chosen || it.inLine || it.same || it.marked || it.named }).isTrue()
                for (cell in page.cells) assertThat(cell.row * frame.side + cell.column).isEqualTo(cell.cell)
                assertThat(page.keys.flatten().map { it.divisor }.sorted()).isEqualTo(frame.divisors)
                assertThat(page.keys.flatten().sumOf { it.left }).isEqualTo(state.toFill)
            }
        }
    }

    @Test
    fun `a border says the same from its two cells, and is respected once both stand by it`() {
        val state = grid(12, Level.INTERMEDIATE, 0).filled(14)
        val page = LatticeUiState.of(state)
        for (border in page.borders) {
            val second = border.first + if (border.across) 1 else 6
            val from = page.cells[border.first].sides.single {
                it.side == if (border.across) Side.RIGHT else Side.BELOW
            }
            val back = page.cells[second].sides.single { it.side == if (border.across) Side.LEFT else Side.ABOVE }
            val a = state.grid.solution[border.first]
            val b = state.grid.solution[second]
            assertThat(border.says).isEqualTo(from.says)
            assertThat(from.says == Relation.DIVIDES).isEqualTo(b % a == 0)
            assertThat(back.says == Relation.DIVIDES).isEqualTo(a % b == 0)
            assertThat(from.says == Relation.NEITHER).isEqualTo(back.says == Relation.NEITHER)
            assertThat(border.respected).isEqualTo(state.numbers[border.first] != 0 && state.numbers[second] != 0)
            assertThat(border.clashing).isFalse()
        }
        assertThat(page.cells.first().sides.map { it.side }).containsExactly(Side.RIGHT, Side.BELOW).inOrder()
        assertThat(page.cells[7].sides.map { it.side })
            .containsExactly(Side.RIGHT, Side.BELOW, Side.LEFT, Side.ABOVE).inOrder()
    }

    @Test
    fun `the cell chosen lights its row, its column and its number`() {
        val state = grid().filled(18)
        val page = LatticeUiState.of(state, chosen = 8)
        assertThat(page.cells.single { it.chosen }.cell).isEqualTo(8)
        assertThat(page.cells.filter { it.inLine }.map { it.cell })
            .containsExactly(6, 7, 9, 10, 11, 2, 14, 20, 26, 32)
        val same = page.cells.filter { it.same }
        assertThat(same.map { it.number }.toSet()).containsExactly(state.numbers[8])
        assertThat(same).hasSize(2)
        // An open cell has no number for others to share.
        assertThat(LatticeUiState.of(state, chosen = 30).cells.none { it.same }).isTrue()
    }

    @Test
    fun `the notes are the hand's or the app's`() {
        val state = grid().filled(6).noted(3)
        val hand = LatticeUiState.of(state).cells.map { it.notes }
        assertThat(hand).isEqualTo(state.notes)
        assertThat(hand.count { it.isNotEmpty() }).isEqualTo(3)
        val app = LatticeUiState.of(state, writer = LatticeNotes.APP).cells.map { it.notes }
        assertThat(app).isEqualTo(
            LatticeNotesOf.app(state).mapIndexed { cell, notes -> if (state.numbers[cell] == 0) notes else emptySet() },
        )
    }

    @Test
    fun `a clash marks its cells and its border, and is said`() {
        val state = grid().filled(8)
        val (twice, number) = state.clashing<Clash.Twice>()
        val page = LatticeUiState.of(state.put(twice, number))
        assertThat(page.line).isInstanceOf(LatticeSaying.Twice::class.java)
        assertThat((page.line as LatticeSaying.Twice).number).isEqualTo(number)
        assertThat(page.cells.filter { it.marked }.map { it.number }.toSet()).containsExactly(number)
        assertThat(page.borders.none { it.clashing }).isTrue()

        val (cell, divisor) = state.clashing<Clash.Sign>()
        val sign = LatticeUiState.of(state.put(cell, divisor))
        val said = sign.line as LatticeSaying.Sign
        assertThat(said.multiple % said.divisor).isNotEqualTo(0)
        assertThat(sign.borders.filter { it.clashing }).isNotEmpty()
        assertThat(sign.borders.none { it.clashing && it.respected }).isTrue()
        assertThat(sign.cells[cell].marked).isTrue()
    }

    @Test
    fun `of several clashes the last number set's is said, a line's before a border's`() {
        val state = grid().filled(8)
        val (first, one) = state.clashing<Clash.Sign>()
        val twice = state.put(first, one)
        // A second clash, a line's, away from the first; then the first cell's number set anew.
        val (second, two) = twice.open().reversed().firstNotNullOf { cell ->
            state.grid.solution.distinct().firstOrNull { number ->
                val clashes = Clashes.of(twice.put(cell, number)).filter { cell in it.cells }
                clashes.isNotEmpty() && clashes.all { it is Clash.Twice } && clashes.none { first in it.cells }
            }?.let { cell to it }
        }
        val both = twice.put(second, two)
        assertThat(LatticeUiState.of(both).line).isInstanceOf(LatticeSaying.Twice::class.java)
        val again = both.put(first, one).put(first, one)
        assertThat(LatticeUiState.of(again).line).isInstanceOf(LatticeSaying.Sign::class.java)
        // Every one of them is marked, whichever is said.
        assertThat(LatticeUiState.of(again).cells.filter { it.marked }.map { it.cell }).containsAtLeast(first, second)
    }

    @Test
    fun `an answer is said over a clash, and a clash over the rule`() {
        val state = grid().filled(8)
        val (cell, number) = state.clashing<Clash.Twice>()
        val clashing = state.put(cell, number)
        assertThat(LatticeUiState.of(clashing, answer = LatticeSaying.Given).line).isEqualTo(LatticeSaying.Given)
        assertThat(LatticeUiState.of(clashing).line).isInstanceOf(LatticeSaying.Twice::class.java)
        assertThat(LatticeUiState.of(state).line).isNull()
    }

    @Test
    fun `the help speaks of the cell chosen, and names the cells that led there until the next move`() {
        val state = LatticeGame.helped(12, Level.ADVANCED) {
            (it.hint as? LatticeHint.Next)?.after is LatticeReason.Group
        }
        val hint = state.hint as LatticeHint.Next
        val group = hint.after as LatticeReason.Group
        val here = LatticeUiState.of(state, chosen = hint.cell)
        assertThat(here.line).isEqualTo(LatticeSaying.Help(hint.divisor, hint.told, group))
        assertThat(here.helpSpoken).isTrue()
        assertThat(here.cells.filter { it.named }.map { it.cell }.toSet()).isEqualTo(group.cells)
        val away = LatticeUiState.of(state, chosen = state.open().first { it != hint.cell })
        assertThat(away.line).isNull()
        assertThat(away.helpSpoken).isFalse()
        assertThat(away.cells.count { it.named }).isEqualTo(group.cells.size)
        val set = LatticeUiState.of(state.put(hint.cell, hint.divisor), chosen = hint.cell)
        assertThat(set.cells.none { it.named }).isTrue()
    }

    @Test
    fun `wrong numbers found are marked as a clash is`() {
        val state = Lattice.check(grid().filled(4).quietlyWrong())
        val page = LatticeUiState.of(state)
        assertThat(page.line).isEqualTo(LatticeSaying.Wrong(1))
        assertThat(page.cells.filter { it.marked }.map { it.cell }.toSet()).isEqualTo(Lattice.wrong(state))
    }

    @Test
    fun `the line over the grid counts what is open, and says a full grid that clashes`() {
        val state = grid()
        assertThat(LatticeUiState.of(state).fill).isEqualTo(LatticeFill.Open(36))
        val almost = state.almost()
        assertThat(LatticeUiState.of(almost).fill).isEqualTo(LatticeFill.Open(1))
        val last = almost.open().single()
        val wrong = almost.put(last, state.grid.solution.first { it != state.grid.solution[last] })
        assertThat(LatticeUiState.of(wrong).fill).isEqualTo(LatticeFill.Full)
    }

    @Test
    fun `a grid solved is seen whole, with nothing chosen on it and every border at rest`() {
        val page = LatticeUiState.of(grid().solved(), chosen = 4, answer = LatticeSaying.Given)
        assertThat(page.solved).isTrue()
        assertThat(page.chosen).isNull()
        assertThat(page.fill).isNull()
        assertThat(page.line).isNull()
        assertThat(page.cells.none { it.chosen || it.inLine || it.same || it.marked }).isTrue()
        assertThat(page.borders.all { it.respected }).isTrue()
    }

    @Test
    fun `the place under the board keeps room for whatever the help may say on the ladder`() {
        for (number in LatticeLadder.NUMBERS) {
            for (level in LatticeLadder.levels(number)) {
                val room = sayingsOf(number, level).filterIsInstance<LatticeSaying.Help>()
                    .map { it.told to kind(it.after) }.toSet()
                for (grid in LatticeGrids.all(number, level).take(10)) {
                    var state = Lattice.start(grid)
                    while (!state.status.finished) {
                        val hint = Lattice.help(state).hint as LatticeHint.Next
                        assertWithMessage("$number $level ${grid.place}: $hint").that(room)
                            .contains(hint.told to kind(hint.after))
                        state = state.put(hint.cell, hint.divisor)
                    }
                }
            }
        }
    }

    /** What had to be seen first, as its words tell it apart. */
    private fun kind(after: LatticeReason.Leading?): Pair<LatticeLine?, Int> = when (after) {
        null -> null to 0
        LatticeReason.Borders -> null to 1
        is LatticeReason.Group -> after.line to after.cells.size
    }
}
