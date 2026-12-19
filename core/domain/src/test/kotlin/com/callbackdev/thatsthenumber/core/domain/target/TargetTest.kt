package com.callbackdev.thatsthenumber.core.domain.target

import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.level.FreePlay
import com.callbackdev.thatsthenumber.core.domain.write
import com.callbackdev.thatsthenumber.core.model.Equation
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation.DIVIDED
import com.callbackdev.thatsthenumber.core.model.Operation.MINUS
import com.callbackdev.thatsthenumber.core.model.Operation.PLUS
import com.callbackdev.thatsthenumber.core.model.Operation.TIMES
import com.callbackdev.thatsthenumber.core.model.TargetPuzzle
import com.callbackdev.thatsthenumber.core.model.TargetRefusal
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.TargetStep
import com.google.common.truth.Truth.assertThat
import org.junit.Assert.assertThrows
import org.junit.Test
import java.time.LocalDate

class TargetTest {
    private val first = LocalDate.of(2026, 12, 18)

    /** #1 at the base level: 3, 6, 7, 7 → 55. */
    private val base = checkNotNull(Dailies.of(GameKind.TARGET, Level.BASE, first))

    /** #1 at the intermediate level: 5, 5, 5, 7, 15 → 93. */
    private val intermediate = checkNotNull(Dailies.of(GameKind.TARGET, Level.INTERMEDIATE, first))

    private fun setup(level: Level, numbers: List<Int>, target: Int, mode: GameMode = GameMode.FREE) = GameSetup(
        kind = GameKind.TARGET,
        mode = mode,
        level = level,
        date = if (mode == GameMode.DAILY) first else null,
        dailyNumber = if (mode == GameMode.DAILY) 1 else null,
        puzzle = TargetPuzzle(numbers, target),
    )

    private fun TargetState.then(
        first: Int,
        operation: com.callbackdev.thatsthenumber.core.model.Operation,
        second: Int,
    ): TargetState {
        val play = Target.play(this, TargetStep(first, operation, second))
        return (play as? TargetPlay.Accepted ?: throw AssertionError("refused: $play")).state
    }

    private fun refusal(
        state: TargetState,
        first: Int,
        operation: com.callbackdev.thatsthenumber.core.model.Operation,
        second: Int,
    ) = (Target.play(state, TargetStep(first, operation, second)) as TargetPlay.Refused).refusal

    @Test
    fun `the first day's base puzzle is won in its two steps`() {
        val start = Target.start(base)
        assertThat(start.table).containsExactly(3, 6, 7, 7).inOrder()
        val once = start.then(2, TIMES, 3) // 7 × 7: 49 stands where the second 7 stood
        assertThat(once.table).containsExactly(3, 6, 49).inOrder()
        assertThat(once.equations.single()).isEqualTo(Equation(7, TIMES, 7, 49))
        val won = once.then(1, PLUS, 2) // 6 + 49
        assertThat(won.table).containsExactly(3, 55).inOrder()
        assertThat(won.status).isEqualTo(GameStatus.WON)
        assertThat(write(won.equations)).isEqualTo("7 x 7 = 49; 49 + 6 = 55")
        assertThat(won.moves).isEqualTo(2)
    }

    @Test
    fun `the result stands in the place of the second number touched, and the first leaves`() {
        val start = Target.start(intermediate) // 5 5 5 7 15
        assertThat(start.then(4, PLUS, 0).table).containsExactly(20, 5, 5, 7).inOrder()
        assertThat(start.then(0, PLUS, 4).table).containsExactly(5, 5, 7, 20).inOrder()
        assertThat(start.then(3, MINUS, 1).table).containsExactly(5, 2, 5, 15).inOrder()
    }

    @Test
    fun `a subtraction and a division touched smaller first are played larger first`() {
        val start = Target.start(setup(Level.INTERMEDIATE, listOf(2, 3, 4, 7, 20), 99))
        val minus = start.then(0, MINUS, 3) // 2 − 7, played 7 − 2
        assertThat(minus.equations.single()).isEqualTo(Equation(7, MINUS, 2, 5))
        val divided = start.then(2, DIVIDED, 4) // 4 ÷ 20, played 20 ÷ 4
        assertThat(divided.equations.single()).isEqualTo(Equation(20, DIVIDED, 4, 5))
        assertThat(start.then(1, TIMES, 3).equations.single()).isEqualTo(Equation(7, TIMES, 3, 21))
    }

    @Test
    fun `a zero and an inexact division are refused, said, and cost nothing`() {
        val start = Target.start(intermediate) // 5 5 5 7 15
        assertThat(refusal(start, 0, MINUS, 1)).isEqualTo(TargetRefusal.MakesZero)
        assertThat(refusal(start, 3, DIVIDED, 4)).isEqualTo(TargetRefusal.NotWhole(15, 7))
        assertThat(refusal(start, 4, DIVIDED, 3)).isEqualTo(TargetRefusal.NotWhole(15, 7))
        assertThat(start.then(4, DIVIDED, 0).table).containsExactly(3, 5, 5, 7).inOrder()
    }

    @Test
    fun `the same place twice and an operation not of the level are refused`() {
        val start = Target.start(base)
        assertThat(refusal(start, 1, PLUS, 1)).isEqualTo(TargetRefusal.SamePlace)
        assertThat(refusal(start, 1, DIVIDED, 0)).isEqualTo(TargetRefusal.NotAtThisLevel)
    }

    @Test
    fun `a multiplication and a division by 1 are played - they change nothing but the count`() {
        val start = Target.start(setup(Level.INTERMEDIATE, listOf(1, 2, 3, 4, 10), 77))
        val times = start.then(0, TIMES, 3)
        assertThat(times.table).containsExactly(2, 3, 4, 10).inOrder()
        assertThat(start.then(3, DIVIDED, 0).table).containsExactly(4, 2, 3, 10).inOrder()
    }

    @Test
    fun `a result equal to the target ends the game at once, with numbers left on the table`() {
        val won = Target.start(setup(Level.BASE, listOf(2, 3, 4, 5), 20)).then(2, TIMES, 3)
        assertThat(won.status).isEqualTo(GameStatus.WON)
        assertThat(won.table).containsExactly(2, 3, 20).inOrder()
        assertThat(refusal(won, 0, PLUS, 1)).isEqualTo(TargetRefusal.Finished)
    }

    @Test
    fun `a table of one number that is not the target stays under way, and the help says it cannot be reached`() {
        val one = Target.start(base).then(0, PLUS, 1).then(0, PLUS, 1).then(0, PLUS, 1) // 3+6+7+7 = 23
        assertThat(one.table).containsExactly(23)
        assertThat(one.status).isEqualTo(GameStatus.PLAYING)
        val (helped, help) = Target.help(one)
        assertThat(help).isEqualTo(TargetHelp.Unreachable)
        assertThat(helped.helps).isEqualTo(1)
    }

    @Test
    fun `undo takes the last step away, start again all of them, and the helps stay counted`() {
        val start = Target.start(intermediate)
        assertThat(Target.undo(start)).isEqualTo(start)
        val two = start.then(4, PLUS, 0).then(2, TIMES, 3) // 15 + 5 = 20, then 5 × 7 = 35
        val (helped, _) = Target.help(two)
        val undone = Target.undo(helped)
        assertThat(undone.steps).hasSize(1)
        assertThat(undone.table).containsExactly(20, 5, 5, 7).inOrder()
        assertThat(undone.helps).isEqualTo(1)
        val again = Target.startAgain(helped)
        assertThat(again.steps).isEmpty()
        assertThat(again.table).isEqualTo(start.table)
        assertThat(again.helps).isEqualTo(1)
    }

    @Test
    fun `undo after a win is not offered - the game stays as it is`() {
        val won = Target.start(base).then(2, TIMES, 3).then(1, PLUS, 2)
        assertThat(Target.undo(won)).isEqualTo(won)
        assertThat(Target.startAgain(won)).isEqualTo(won)
    }

    @Test
    fun `the help is the first step of a shortest way from the table as it stands, and plays nothing`() {
        val start = Target.start(base)
        val (helped, help) = Target.help(start)
        assertThat(helped.steps).isEmpty()
        assertThat(helped.helps).isEqualTo(1)
        val next = help as TargetHelp.Next
        assertThat(next.equation).isEqualTo(Equation(7, TIMES, 7, 49))
        assertThat(next.step).isEqualTo(TargetStep(2, TIMES, 3))
        assertThat(helped.then(next.step.first, next.step.operation, next.step.second).equations.single())
            .isEqualTo(next.equation)
    }

    @Test
    fun `the help after a step goes on from where the player stands`() {
        val moved = Target.start(base).then(2, TIMES, 3) // 7 × 7 = 49: 3 6 49
        val next = Target.help(moved).second as TargetHelp.Next
        assertThat(next.equation).isEqualTo(Equation(49, PLUS, 6, 55))
        assertThat(next.step).isEqualTo(TargetStep(2, PLUS, 1))
        assertThat(moved.then(next.step.first, next.step.operation, next.step.second).status).isEqualTo(GameStatus.WON)
    }

    @Test
    fun `a step that leaves the target out of reach is the player's to undo - the help says so`() {
        val astray = Target.start(base).then(0, PLUS, 1) // 3 + 6 = 9: 9 7 7, and 55 is out of reach
        assertThat(Target.help(astray).second).isEqualTo(TargetHelp.Unreachable)
        assertThat(Target.help(Target.undo(astray)).second).isInstanceOf(TargetHelp.Next::class.java)
    }

    @Test
    fun `given up with no step played is lost, and nothing is played after`() {
        val lost = Target.giveUp(Target.start(base))
        assertThat(lost.status).isEqualTo(GameStatus.LOST)
        assertThat(lost.givenUp).isTrue()
        assertThat(lost.left).isFalse()
        assertThat(refusal(lost, 0, PLUS, 1)).isEqualTo(TargetRefusal.Finished)
        assertThrows(IllegalArgumentException::class.java) { Target.help(lost) }
        assertThrows(IllegalArgumentException::class.java) { Target.giveUp(lost) }
    }

    @Test
    fun `a free game under way is left as lost, a daily never, a game with no step gives way instead`() {
        val free = Target.start(FreePlay.setup(GameKind.TARGET, Level.BASE, 0))
        val left = Target.leave(free.then(0, PLUS, 1))
        assertThat(left.status).isEqualTo(GameStatus.LOST)
        assertThat(left.left).isTrue()
        assertThat(left.givenUp).isFalse()
        assertThrows(IllegalArgumentException::class.java) { Target.leave(free) }
        assertThrows(IllegalArgumentException::class.java) { Target.leave(Target.start(base).then(0, PLUS, 1)) }
        assertThrows(IllegalArgumentException::class.java) { Target.leave(left) }
    }

    @Test
    fun `a game taken up is its steps played anew, with its helps, given up or left`() {
        val played = Target.help(Target.start(intermediate).then(4, PLUS, 0)).first.then(2, TIMES, 3)
        val resumed = Target.resume(intermediate, played.steps, played.helps, givenUp = false, left = false)
        assertThat(resumed).isEqualTo(played)
        val givenUp = Target.resume(intermediate, played.steps, 1, givenUp = true, left = false)
        assertThat(givenUp).isEqualTo(Target.giveUp(played))
        val free = FreePlay.setup(GameKind.TARGET, Level.BASE, 0)
        val step = TargetStep(0, PLUS, 1)
        assertThat(Target.resume(free, listOf(step), 0, givenUp = false, left = true).left).isTrue()
    }

    @Test
    fun `steps that cannot be the game's are an error, never a game made up`() {
        fun resume(vararg steps: TargetStep) = Target.resume(base, steps.toList(), 0, givenUp = false, left = false)
        assertThrows(IllegalArgumentException::class.java) { resume(TargetStep(0, PLUS, 4)) }
        assertThrows(IllegalArgumentException::class.java) { resume(TargetStep(2, PLUS, 2)) }
        assertThrows(IllegalArgumentException::class.java) { resume(TargetStep(2, MINUS, 3)) }
        // Won after two steps: a third is after the game was over.
        assertThrows(IllegalArgumentException::class.java) {
            resume(TargetStep(2, TIMES, 3), TargetStep(1, PLUS, 2), TargetStep(0, PLUS, 1))
        }
        assertThrows(IllegalArgumentException::class.java) {
            Target.resume(base, emptyList(), 0, givenUp = true, left = true)
        }
    }

    @Test
    fun `a place off the table cannot be touched`() {
        assertThrows(IllegalArgumentException::class.java) { Target.play(Target.start(base), TargetStep(0, PLUS, 4)) }
    }

    @Test
    fun `a puzzle that is not its level's is refused at the start`() {
        assertThrows(IllegalArgumentException::class.java) {
            Target.start(setup(Level.BASE, listOf(1, 2, 3, 4, 5), 20))
        }
        assertThrows(IllegalArgumentException::class.java) { Target.start(setup(Level.BASE, listOf(1, 2, 3, 20), 20)) }
    }

    @Test
    fun `the largest product of the advanced level is an Int, and past it the arithmetic throws`() {
        val numbers = listOf(10, 10, 10, 10, 75, 100)
        var state = Target.start(setup(Level.ADVANCED, numbers, 999))
        repeat(5) { state = state.then(0, TIMES, 1) }
        assertThat(state.table).containsExactly(75_000_000)
        assertThrows(ArithmeticException::class.java) { equationOf(Int.MAX_VALUE, TIMES, 2) }
        assertThrows(ArithmeticException::class.java) { equationOf(Int.MAX_VALUE, PLUS, 1) }
    }

    @Test
    fun `the shortest way the end card shows is the reference's`() {
        assertThat(Target.shortestWay(base)?.let(::write)).isEqualTo("7 x 7 = 49; 49 + 6 = 55")
        assertThat(Target.shortestWay(intermediate)?.let(::write)).isEqualTo("15 + 5 = 20; 20 x 5 = 100; 100 - 7 = 93")
    }
}
