package com.callbackdev.thatsthenumber.core.domain.game

import com.callbackdev.thatsthenumber.core.domain.daily.Seeds
import com.callbackdev.thatsthenumber.core.domain.target.Solver
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetLevel
import com.callbackdev.thatsthenumber.core.domain.target.TargetPlay
import com.callbackdev.thatsthenumber.core.domain.target.TargetPool
import com.callbackdev.thatsthenumber.core.model.Equation
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation.MINUS
import com.callbackdev.thatsthenumber.core.model.Operation.PLUS
import com.callbackdev.thatsthenumber.core.model.Operation.TIMES
import com.callbackdev.thatsthenumber.core.model.TargetStep
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

/**
 * The guided first game (PLANNING.md §4.17; Open 60): its puzzle is one of the base pool's, and the
 * nine first steps `tools/measure/guided.py` counts are the ones that leave 13 one step away. From 1.0.0 it is
 * fixed for good (§6.3): see `ContractTest`.
 */
class GuidedTest {
    private val ops = TargetLevel.BASE.operations

    @Test
    fun `its puzzle is a base puzzle - two steps, never one`() {
        assertThat(Guided.PUZZLE.numbers).containsExactly(2, 3, 7, 8).inOrder()
        assertThat(Guided.PUZZLE.target).isEqualTo(13)
        assertThat(TargetPool.puzzles).contains(Guided.PUZZLE)
        assertThat(Solver.reaches(Guided.PUZZLE.numbers, 13, 1, ops)).isFalse()
        assertThat(Solver.shortest(Guided.PUZZLE.numbers, 13, 2, ops)).hasSize(2)
    }

    @Test
    fun `half of its eighteen first steps leave 13 one step away - the nine the measure names`() {
        val first = firstSteps(Guided.PUZZLE.numbers)
        assertThat(first).hasSize(18)
        val good = first.filter { (_, table) -> Solver.reaches(table, 13, 1, ops) }.map { it.first }
        assertThat(good).containsExactly(
            Equation(3, PLUS, 2, 5),
            Equation(3, TIMES, 2, 6),
            Equation(7, MINUS, 2, 5),
            Equation(8, PLUS, 2, 10),
            Equation(8, MINUS, 2, 6),
            Equation(8, TIMES, 2, 16),
            Equation(7, TIMES, 3, 21),
            Equation(8, PLUS, 3, 11),
            Equation(8, PLUS, 7, 15),
        )
    }

    @Test
    fun `it is a base Target of no day, played and won as any`() {
        val setup = Guided.setup
        assertThat(setup.kind).isEqualTo(GameKind.TARGET)
        assertThat(setup.mode).isEqualTo(GameMode.GUIDED)
        assertThat(setup.level).isEqualTo(Level.BASE)
        assertThat(setup.date).isNull()
        var game = Target.start(setup)
        game = (Target.play(game, TargetStep(0, PLUS, 1)) as TargetPlay.Accepted).state // 2 + 3 = 5, in 3's place
        game = (Target.play(game, TargetStep(0, PLUS, 2)) as TargetPlay.Accepted).state // 5 + 8 = 13
        assertThat(game.status).isEqualTo(GameStatus.WON)
        assertThat(game.table).containsExactly(7, 13).inOrder()
    }

    @Test
    fun `a guided game of another kind, level or with a day is no guided game`() {
        assertThrows(IllegalArgumentException::class.java) {
            Guided.setup.copy(level = Level.INTERMEDIATE)
        }
        assertThrows(IllegalArgumentException::class.java) {
            GameSetup(GameKind.TARGET, GameMode.GUIDED, Level.BASE, LocalDate.of(2026, 12, 20), 3, Guided.PUZZLE)
        }
    }

    @Test
    fun `it has no seed - nothing draws it`() {
        assertThrows(IllegalArgumentException::class.java) {
            Seeds.base(GameKind.TARGET, GameMode.GUIDED, Level.BASE)
        }
    }

    /** Every first step the game plays on [numbers]: its equation, and the table it leaves. */
    private fun firstSteps(numbers: List<Int>): List<Pair<Equation, List<Int>>> {
        val game = Target.start(Guided.setup.copy(puzzle = Guided.PUZZLE.copy(numbers = numbers)))
        val out = mutableListOf<Pair<Equation, List<Int>>>()
        for (i in numbers.indices) {
            for (j in i + 1 until numbers.size) {
                for (op in listOf(PLUS, MINUS, TIMES)) {
                    val played = Target.play(game, TargetStep(i, op, j)) as? TargetPlay.Accepted ?: continue
                    out += played.equation to played.state.table
                }
            }
        }
        return out
    }
}
