package com.callbackdev.thatsthenumber.core.domain.game

import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeGrids
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticePlay
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattices
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.domain.slide.SlideGames
import com.callbackdev.thatsthenumber.core.domain.slide.SlidePlay
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.Relation
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test
import java.time.LocalDate

/** Slide's and the Lattice's first lines (PLANNING.md §4.17, §4.12): each at its moment and at no other. */
class FirstLinesTest {
    // -- Slide --------------------------------------------------------------------------------

    private val day = LocalDate.of(2026, 12, 20)

    private fun SlideState.pushed(push: Push) = (Slide.push(this, push) as SlidePlay.Moved).state

    private fun SlideState.anyPush() = Push.entries.firstNotNullOf { (Slide.push(this, it) as? SlidePlay.Moved)?.state }

    private fun SlideState.alongTheWay() = checkNotNull(setup.way).fold(this) { state, push -> state.pushed(push) }

    @Test
    fun `the classic and Make the 256 say the push, then the join until two tiles have met, then nothing`() {
        for (setup in listOf(SlideGames.classic(37), SlideGames.day(day))) {
            var game = Slide.start(setup)
            assertThat(Lessons.slide(game)).isEqualTo(SlideLesson.PUSH)
            var met = false
            repeat(40) {
                val play = Push.entries.firstNotNullOf { Slide.push(game, it) as? SlidePlay.Moved }
                game = play.state
                met = met || play.pushed.joins.isNotEmpty()
                val lesson = if (met) null else SlideLesson.JOIN
                assertWithMessage("${setup.mode}, push ${game.moves}").that(Lessons.slide(game)).isEqualTo(lesson)
            }
            assertThat(met).isTrue()
        }
    }

    @Test
    fun `a Problem and a board say one line before the first push and one after it, an undo the first again`() {
        val lines = mapOf(
            SlideMode.PROBLEM to (SlideLesson.ENTERS to SlideLesson.MOVES),
            SlideMode.QUOTIENTS to (SlideLesson.PAIR to SlideLesson.APART),
        )
        for ((mode, said) in lines) {
            for (level in Level.entries) {
                val start = Slide.start(SlideGames.free(mode, level, 0))
                assertThat(Lessons.slide(start)).isEqualTo(said.first)
                val one = start.anyPush()
                assertThat(Lessons.slide(one)).isEqualTo(said.second)
                assertThat(Lessons.slide(one.anyPush())).isEqualTo(said.second)
                assertThat(Lessons.slide(Slide.undo(one))).isEqualTo(said.first)
                assertThat(Lessons.slide(Slide.startAgain(one.anyPush()))).isEqualTo(said.first)
            }
        }
    }

    @Test
    fun `a Slide game over says none, won, its way seen, left or ended`() {
        val problem = Slide.start(SlideGames.free(SlideMode.PROBLEM, Level.BASE, 0))
        val board = Slide.start(SlideGames.free(SlideMode.QUOTIENTS, Level.BASE, 0))
        val classic = Slide.start(SlideGames.classic(37)).pushed(Push.LEFT)
        val over = listOf(
            problem.alongTheWay(),
            board.alongTheWay(),
            Slide.seeTheWay(problem),
            Slide.leave(board.anyPush()),
            Slide.end(classic),
        )
        for (game in over) {
            assertThat(game.status).isNotEqualTo(SlideStatus.PLAYING)
            assertWithMessage("${game.setup.mode} ${game.status}").that(Lessons.slide(game)).isNull()
        }
    }

    // -- The Lattice --------------------------------------------------------------------------

    private val none = LatticeLinesDue.of(emptySet())
    private val eight = LatticeLinesDue.of(setOf(8))
    private val past = LatticeLinesDue.of(setOf(12))

    private fun grid(number: Int, level: Level = Level.BASE, place: Int = 0) =
        Lattice.start(LatticeGrids.at(number, level, place))

    /** [count] open cells filled with their own numbers. */
    private fun LatticeState.filled(count: Int): LatticeState =
        numbers.indices.filter { numbers[it] == 0 }.take(count).fold(this) { state, cell ->
            (Lattice.play(state, LatticeMove.Put(cell, grid.solution[cell])) as LatticePlay.Moved).state
        }

    private fun lesson(game: LatticeState, due: LatticeLinesDue, chosen: Int? = null, notesOn: Boolean = false) =
        Lessons.lattice(game, chosen, notesOn, due)

    @Test
    fun `the lines are due by the numbers solved, the silent border's until one that is not a chain`() {
        assertThat(none).isEqualTo(LatticeLinesDue(first = true, silent = true))
        assertThat(eight).isEqualTo(LatticeLinesDue(first = false, silent = true))
        for (number in LatticeLadder.NUMBERS - 8) {
            assertWithMessage("$number").that(LatticeLinesDue.of(setOf(number)))
                .isEqualTo(LatticeLinesDue(first = false, silent = false))
            assertThat(LatticeLinesDue.of(setOf(8, number)).silent).isFalse()
        }
    }

    @Test
    fun `every grid of the ladder has a border with no sign, but the ones of 8`() {
        for (number in LatticeLadder.NUMBERS) {
            for (level in LatticeLadder.levels(number)) {
                for (grid in LatticeGrids.all(number, level)) {
                    assertWithMessage("$number $level")
                        .that(Relation.NEITHER in Lattices.of(grid).relations(grid))
                        .isEqualTo(number != 8)
                }
            }
        }
    }

    @Test
    fun `a first grid of 8 says the cell, the sign, then the help, and never the silent border`() {
        val start = grid(8)
        assertThat(lesson(start, none)).isEqualTo(LatticeLesson.CELL)
        assertThat(lesson(start, none, chosen = 0)).isEqualTo(LatticeLesson.SIGN)
        val open = start.toFill
        for (count in 1 until open) {
            assertWithMessage("$count set").that(lesson(start.filled(count), none, chosen = 0))
                .isEqualTo(LatticeLesson.HELP)
        }
        assertThat(lesson(start.filled(open), none)).isNull()
    }

    @Test
    fun `a first grid of another number says the silent border's from its first number to its third`() {
        for (number in LatticeLadder.NUMBERS - 8) {
            val start = grid(number)
            assertThat(lesson(start, none)).isEqualTo(LatticeLesson.CELL)
            assertThat(lesson(start, none, chosen = 3)).isEqualTo(LatticeLesson.SIGN)
            val said = (1..5).map { lesson(start.filled(it), none, chosen = 3) }
            assertWithMessage("$number").that(said).containsExactly(
                LatticeLesson.SILENT,
                LatticeLesson.SILENT,
                LatticeLesson.SILENT,
                LatticeLesson.HELP,
                LatticeLesson.HELP,
            ).inOrder()
        }
    }

    @Test
    fun `while Notes is on a first grid says what a note is, whatever stands on it`() {
        for (game in listOf(grid(8), grid(8).filled(4), grid(12), grid(12).filled(2))) {
            assertThat(lesson(game, none, chosen = 0, notesOn = true)).isEqualTo(LatticeLesson.NOTE)
        }
        // A note alone is no number set.
        val noted = (Lattice.play(grid(8), LatticeMove.Note(0, 1)) as LatticePlay.Moved).state
        assertThat(lesson(noted, none, chosen = 0)).isEqualTo(LatticeLesson.SIGN)
        assertThat(lesson(grid(6).filled(1), eight, chosen = 0, notesOn = true)).isNull()
    }

    @Test
    fun `after a grid of 8, the first with a silent border says it alone, until a number is set`() {
        for (number in LatticeLadder.NUMBERS - 8) {
            val start = grid(number)
            assertThat(lesson(start, eight)).isEqualTo(LatticeLesson.SILENT)
            assertThat(lesson(start, eight, chosen = 0)).isEqualTo(LatticeLesson.SILENT)
            assertThat(lesson(start.filled(1), eight, chosen = 0)).isNull()
        }
        // Another grid of 8 has none to say.
        assertThat(lesson(grid(8, place = 1), eight)).isNull()
    }

    @Test
    fun `past them no grid says any, and a number taken back is a grid not begun`() {
        for (number in LatticeLadder.NUMBERS) {
            for (count in 0..4) {
                assertThat(lesson(grid(number).filled(count), past, chosen = 0, notesOn = count % 2 == 0)).isNull()
            }
        }
        assertThat(lesson(Lattice.undo(grid(8).filled(1)), none, chosen = 0)).isEqualTo(LatticeLesson.SIGN)
    }
}
