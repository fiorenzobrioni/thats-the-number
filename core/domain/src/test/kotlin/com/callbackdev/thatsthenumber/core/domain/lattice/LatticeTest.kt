package com.callbackdev.thatsthenumber.core.domain.lattice

import com.callbackdev.thatsthenumber.core.model.LatticeHint
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeMove.Clear
import com.callbackdev.thatsthenumber.core.model.LatticeMove.Note
import com.callbackdev.thatsthenumber.core.model.LatticeMove.Put
import com.callbackdev.thatsthenumber.core.model.LatticeMove.Strike
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.LatticeReason
import com.callbackdev.thatsthenumber.core.model.LatticeRefusal
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.LatticeStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test

/** A grid played (PLANNING.md §4.11, §4.12's «The Lattice's moves» and «The Lattice's help»). */
class LatticeTest {
    /** The first base grid of 12 (its numbers are drawn in [LatticesTest]): 3 given in cells 14 and 31. */
    private val grid = LatticeGrids.at(12, Level.BASE, 0)
    private val start = Lattice.start(grid)

    private fun LatticeState.play(vararg moves: LatticeMove): LatticeState = moves.fold(this) { state, move ->
        (Lattice.play(state, move) as LatticePlay.Moved).state
    }

    private fun LatticeState.refusal(move: LatticeMove): LatticeRefusal? =
        (Lattice.play(this, move) as? LatticePlay.Refused)?.refusal

    /** The grid filled with its solution but for [open]. */
    private fun filledBut(vararg open: Int): LatticeState = start.play(
        *start.numbers.indices.filter { start.numbers[it] == 0 && it !in open }
            .map { Put(it, grid.solution[it]) }.toTypedArray(),
    )

    @Test
    fun `a grid begins with its given numbers alone`() {
        assertThat(start.numbers.indices.filter { start.numbers[it] != 0 }).containsExactly(14, 31)
        assertThat(start.numbers[14]).isEqualTo(3)
        assertThat(start.toFill).isEqualTo(34)
        assertThat(start.toPlace(3)).isEqualTo(4)
        assertThat(start.status).isEqualTo(LatticeStatus.PLAYING)
        val broken = grid.copy(solution = grid.solution.reversed().drop(1) + 1)
        assertThrows(IllegalArgumentException::class.java) { Lattice.start(broken) }
    }

    @Test
    fun `a number is set, put over another, and cleared by the same one or by Clear`() {
        val four = start.play(Put(0, 4))
        assertThat(four.numbers[0]).isEqualTo(4)
        assertThat(four.toFill).isEqualTo(33)
        assertThat(four.toPlace(4)).isEqualTo(5)
        val two = four.play(Put(0, 2))
        assertThat(two.numbers[0]).isEqualTo(2)
        assertThat(two.play(Put(0, 2)).numbers).isEqualTo(start.numbers)
        assertThat(two.play(Clear(0)).numbers).isEqualTo(start.numbers)
        assertThat(two.play(Clear(0)).moves).containsExactly(Put(0, 4), Put(0, 2), Clear(0)).inOrder()
    }

    @Test
    fun `a number placed too many times is never less than none to place`() {
        val sevens = start.play(*(0..5).map { Put(it, 3) }.toTypedArray())
        assertThat(sevens.toPlace(3)).isEqualTo(0)
    }

    @Test
    fun `a number set takes the cell's notes, and itself from the notes of its row and column`() {
        val noted = start.play(Note(0, 1), Note(0, 2), Note(1, 2), Note(1, 4), Note(12, 2), Note(7, 2), Note(3, 6))
        val set = noted.play(Put(0, 2))
        assertThat(set.notes[0]).isEmpty()
        assertThat(set.notes[1]).containsExactly(4)
        assertThat(set.notes[12]).isEmpty()
        // Neither of its row nor of its column.
        assertThat(set.notes[7]).containsExactly(2)
        assertThat(set.notes[3]).containsExactly(6)
        // The undo brings them all back; the number taken away does not.
        assertThat(Lattice.undo(set)).isEqualTo(noted)
        assertThat(set.play(Clear(0)).notes).isEqualTo(set.notes)
    }

    @Test
    fun `a note is written and taken away, and Clear takes the notes and the strikes of an open cell`() {
        val noted = start.play(Note(0, 2), Note(0, 4), Note(0, 2))
        assertThat(noted.notes[0]).containsExactly(4)
        val struck = noted.play(Strike(0, 2))
        val cleared = struck.play(Clear(0))
        assertThat(cleared.notes[0]).isEmpty()
        assertThat(cleared.strikes[0]).isEmpty()
        assertThat(Lattice.undo(cleared)).isEqualTo(struck)
        // Clear takes the number first, and the strikes stay under it.
        val under = start.play(Strike(0, 2), Put(0, 1), Clear(0))
        assertThat(under.strikes[0]).containsExactly(2)
    }

    @Test
    fun `what is no move is refused and says why, and nothing is kept`() {
        for (move in listOf(Put(14, 3), Put(14, 4), Clear(14), Note(14, 2), Strike(14, 2))) {
            assertThat(start.refusal(move)).isEqualTo(LatticeRefusal.GIVEN)
        }
        val one = start.play(Put(0, 1))
        assertThat(one.refusal(Note(0, 2))).isEqualTo(LatticeRefusal.HOLDS_A_NUMBER)
        assertThat(one.refusal(Strike(0, 2))).isEqualTo(LatticeRefusal.HOLDS_A_NUMBER)
        assertThat(start.refusal(Clear(0))).isEqualTo(LatticeRefusal.NOTHING_TO_CLEAR)
        // Cell 0 divides the one on its right: it is not 12, and the app writes no 12 there.
        assertThat(start.refusal(Strike(0, 12))).isEqualTo(LatticeRefusal.NO_SUCH_NOTE)
        assertThat(start.refusal(Note(0, 12))).isNull()
        assertThrows(IllegalArgumentException::class.java) { Lattice.play(start, Put(36, 1)) }
        assertThrows(IllegalArgumentException::class.java) { Lattice.play(start, Put(0, 5)) }
        assertThrows(IllegalArgumentException::class.java) { Lattice.play(start, Note(0, 0)) }
        assertThrows(IllegalArgumentException::class.java) { Lattice.play(start, Strike(0, 24)) }
    }

    @Test
    fun `the app's notes are what the numbers and the borders leave, less the strikes, and each kind is kept`() {
        val state = start.play(Note(0, 12), Strike(0, 2))
        val app = LatticeNotesOf.shown(state, LatticeNotes.APP)
        // Cell 0 divides both its neighbours, so it is not 12; 2 is struck.
        assertThat(app[0]).containsExactly(1, 3, 4, 6)
        assertThat(app[14]).isEmpty()
        // The given 3 leaves its row and its column.
        assertThat(app[12]).doesNotContain(3)
        assertThat(app[2]).doesNotContain(3)
        assertThat(LatticeNotesOf.shown(state, LatticeNotes.HAND)[0]).containsExactly(12)
        // The setting changed and changed back has lost nothing: both are in the state.
        assertThat(state.play(Strike(0, 2)).strikes).isEqualTo(start.strikes)
        assertThat(state.play(Strike(0, 2)).notes).isEqualTo(state.notes)
        // A number set narrows them, as step 1 reads it.
        assertThat(LatticeNotesOf.app(state.play(Put(1, 4)))[0]).containsExactly(1)
    }

    @Test
    fun `undo takes back the last move whichever it is, start again all, and both keep the helps`() {
        assertThat(Lattice.undo(start)).isEqualTo(start)
        assertThat(Lattice.startAgain(start)).isEqualTo(start)
        val moves = listOf(Note(0, 1), Put(0, 1), Strike(1, 4), Put(1, 2), Put(1, 4), Clear(1), Clear(1))
        val states = moves.runningFold(Lattice.help(start).play(Put(20, 6))) { state, move -> state.play(move) }
        for ((before, after) in states.zipWithNext()) assertThat(Lattice.undo(after)).isEqualTo(before)
        val again = Lattice.startAgain(states.last())
        assertThat(again).isEqualTo(start.copy(helps = 1))
    }

    @Test
    fun `the last number solves the grid, and a full one with a clash stays under way until it is put right`() {
        val last = filledBut(35)
        assertThat(last.toFill).isEqualTo(1)
        val wrong = last.play(Put(35, 6))
        assertThat(wrong.toFill).isEqualTo(0)
        assertThat(wrong.status).isEqualTo(LatticeStatus.PLAYING)
        assertThat(Clashes.of(wrong)).isNotEmpty()
        assertThat(Lattice.wrong(wrong)).containsExactly(35)
        val solved = wrong.play(Put(35, 12))
        assertThat(solved.status).isEqualTo(LatticeStatus.SOLVED)
        assertThat(solved.numbers).isEqualTo(grid.solution)
        // Over, it takes nothing more and gives nothing back.
        assertThat(solved.refusal(Clear(35))).isEqualTo(LatticeRefusal.SOLVED)
        assertThat(solved.refusal(Put(14, 3))).isEqualTo(LatticeRefusal.SOLVED)
        assertThat(Lattice.undo(solved)).isEqualTo(solved)
        assertThat(Lattice.startAgain(solved)).isEqualTo(solved)
        assertThrows(IllegalArgumentException::class.java) { Lattice.help(solved) }
        assertThrows(IllegalArgumentException::class.java) { Lattice.check(solved) }
    }

    @Test
    fun `a grid is taken up equal to the one played, at every move of a whole game`() {
        for (number in LatticeLadder.NUMBERS) {
            val grid = LatticeGrids.at(number, LatticeLadder.levels(number).last(), 3)
            var state = Lattice.start(grid)
            var told = 0
            while (!state.status.finished) {
                val next = Lattice.help(state).hint as LatticeHint.Next
                val notes = LatticeNotesOf.app(state)[next.cell]
                // A game as a hand plays one: notes and strikes first, a wrong number now and then.
                val moves = buildList {
                    add(Note(next.cell, next.divisor))
                    if (told % 2 == 0) notes.firstOrNull { it != next.divisor }?.let { add(Strike(next.cell, it)) }
                    if (told % 5 == 0) add(Put(next.cell, grid.solution.first { it != next.divisor }))
                    add(Put(next.cell, next.divisor))
                }
                for (move in moves) {
                    state = state.play(move)
                    assertThat(Lattice.resume(grid, state.moves, state.helps)).isEqualTo(state)
                }
                told++
            }
            assertThat(state.numbers).isEqualTo(grid.solution)
        }
    }

    @Test
    fun `moves that are not a game of the grid are refused`() {
        fun refused(vararg moves: LatticeMove) {
            assertThrows(IllegalArgumentException::class.java) { Lattice.resume(grid, moves.toList(), 0) }
        }
        refused(Clear(0))
        refused(Put(14, 3))
        refused(Put(0, 1), Note(0, 2))
        refused(Put(99, 1))
        refused(Put(0, 7))
        val whole = filledBut(35).play(Put(35, 12)).moves
        assertThat(Lattice.resume(grid, whole, 2).status).isEqualTo(LatticeStatus.SOLVED)
        refused(*(whole + Clear(0)).toTypedArray())
        assertThrows(IllegalArgumentException::class.java) { Lattice.resume(grid, emptyList(), -1) }
    }

    @Test
    fun `the help tells the next number and why, is counted once, and its number is a move like any other`() {
        val helped = Lattice.help(start)
        assertThat(helped.hint).isEqualTo(LatticeHint.Next(20, 6, LatticeReason.OnlyHereFits, after = null))
        assertThat(helped.helps).isEqualTo(1)
        assertThat(helped.numbers).isEqualTo(start.numbers)
        // Asked again with nothing played, and with a check between that finds nothing: still one.
        assertThat(Lattice.help(Lattice.check(helped))).isEqualTo(helped)
        val set = helped.play(Put(20, 6))
        assertThat(set.helps).isEqualTo(1)
        assertThat(set.hint).isNull()
        assertThat(Lattice.help(set).helps).isEqualTo(2)
        // The same cell after another move is asked anew, and counted.
        assertThat(Lattice.help(helped.play(Note(0, 1))).helps).isEqualTo(2)
    }

    @Test
    fun `the help with a wrong number shows it and names no cell`() {
        // 2 in cell 0 divides the 4 to come on its right and the 4 below: nothing clashes.
        val state = start.play(Put(0, 2), Put(1, 4))
        assertThat(Clashes.of(state)).isEmpty()
        val helped = Lattice.help(state)
        assertThat(helped.hint).isEqualTo(LatticeHint.Wrong(setOf(0)))
        assertThat(helped.helps).isEqualTo(1)
        assertThat(Lattice.help(helped.play(Put(0, 1))).hint).isInstanceOf(LatticeHint.Next::class.java)
        // A full grid with a clash is helped the same way.
        val full = filledBut(35).play(Put(35, 6))
        assertThat(Lattice.help(full).hint).isEqualTo(LatticeHint.Wrong(setOf(35)))
    }

    @Test
    fun `a check costs nothing when all is right, and is one help when it finds a wrong number`() {
        assertThat(Lattice.check(start)).isEqualTo(start)
        val right = start.play(Put(0, 1), Put(1, 4))
        assertThat(Lattice.check(right)).isEqualTo(right)
        val wrong = right.play(Put(2, 6), Put(5, 3))
        val checked = Lattice.check(wrong)
        assertThat(checked.hint).isEqualTo(LatticeHint.Wrong(setOf(2, 5)))
        assertThat(checked.helps).isEqualTo(1)
        // The same numbers shown again with nothing played, by a check or by the help: still one.
        assertThat(Lattice.check(checked)).isEqualTo(checked)
        assertThat(Lattice.help(checked)).isEqualTo(checked)
        assertThat(Lattice.check(checked.play(Clear(2))).helps).isEqualTo(2)
    }

    @Test
    fun `the help reads the grid as it stands, not in the order it was made`() {
        // The right numbers of any half of the cells, on every grid of the hardest levels: the next is told.
        val random = java.util.Random(12)
        for (number in LatticeLadder.NUMBERS) {
            for (grid in LatticeGrids.all(number, LatticeLadder.levels(number).last())) {
                val numbers = grid.solution.mapIndexed { cell, divisor ->
                    if (cell in grid.given || random.nextBoolean()) divisor else 0
                }
                if (numbers.all { it != 0 }) continue
                val next = checkNotNull(Reasoner(grid, numbers).next()) { "$number, ${grid.place + 1}" }
                assertThat(next.divisor).isEqualTo(grid.solution[next.cell])
                assertThat(numbers[next.cell]).isEqualTo(0)
            }
        }
    }
}
