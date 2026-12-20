package com.callbackdev.thatsthenumber.core.domain.game

import com.callbackdev.thatsthenumber.core.domain.level.FreePlay
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddlePlay
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetPlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.Operation.MINUS
import com.callbackdev.thatsthenumber.core.model.Operation.PLUS
import com.callbackdev.thatsthenumber.core.model.Operation.TIMES
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.TargetPuzzle
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.TargetStep
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** The lines a moment asks for (PLANNING.md §4.17, §4.12): the guided game's and the first Riddle's. */
class LessonsTest {
    private val start = Target.start(Guided.setup)

    private fun TargetState.step(first: Int, op: Operation, second: Int) =
        (Target.play(this, TargetStep(first, op, second)) as TargetPlay.Accepted).state

    @Test
    fun `before the first step - the goal, then the operation once a number is chosen`() {
        assertThat(Lessons.target(start, chosen = null, refused = false)).containsExactly(Lesson.GOAL)
        assertThat(Lessons.target(start, chosen = 2, refused = false)).containsExactly(Lesson.OPERATION)
    }

    @Test
    fun `a refusal says it costs nothing, until the next touch`() {
        assertThat(Lessons.target(start, chosen = 0, refused = true)).containsExactly(Lesson.REFUSED)
        val stepped = start.step(0, PLUS, 1)
        assertThat(Lessons.target(stepped, chosen = 0, refused = true)).containsExactly(Lesson.REFUSED)
    }

    @Test
    fun `each of the nine good first steps says the step, each of the nine others says how far`() {
        var near = 0
        var far = 0
        for (i in 0 until 4) {
            for (j in i + 1 until 4) {
                for (op in listOf(PLUS, MINUS, TIMES)) {
                    val played = Target.play(start, TargetStep(i, op, j)) as? TargetPlay.Accepted ?: continue
                    when (Lessons.target(played.state, chosen = j - 1, refused = false).single()) {
                        Lesson.STEP -> near++
                        Lesson.FAR -> far++
                        else -> error("a step says the step or how far")
                    }
                }
            }
        }
        assertThat(near).isEqualTo(9)
        assertThat(far).isEqualTo(9)
    }

    @Test
    fun `the win says it all - and that a number was left, when one was`() {
        val won = start.step(0, PLUS, 1).step(0, PLUS, 2) // 2 + 3 = 5; 5 + 8 = 13, 7 left
        assertThat(Lessons.target(won, chosen = null, refused = false))
            .containsExactly(Lesson.UNUSED, Lesson.DONE).inOrder()
        // The guided puzzle has no win of three steps; another base puzzle shows a win with none left.
        val other = Target.start(Guided.setup.copy(puzzle = TargetPuzzle(listOf(2, 3, 4, 5), 11)))
        val all = other.step(0, MINUS, 2).step(0, TIMES, 1).step(0, PLUS, 1) // 4 − 2 = 2; 3 × 2 = 6; 6 + 5 = 11
        assertThat(all.table).containsExactly(11)
        assertThat(Lessons.target(all, chosen = null, refused = false)).containsExactly(Lesson.DONE)
    }

    @Test
    fun `a step that wins never says how far, and a game given up says nothing`() {
        val far = start.step(0, TIMES, 3) // 2 × 8 = 16: 16 − 3 = 13 is one step away
        assertThat(Lessons.target(far, chosen = 2, refused = false)).containsExactly(Lesson.STEP)
        assertThat(Lessons.target(Target.giveUp(far), chosen = null, refused = false)).isEmpty()
    }

    @Test
    fun `one number left that is not the target is as far as can be`() {
        val far = start.step(0, MINUS, 1).step(0, MINUS, 1).step(0, MINUS, 1) // 3−2=1, 7−1=6, 8−6=2
        assertThat(far.table).containsExactly(2)
        assertThat(Lessons.target(far, chosen = 0, refused = false)).containsExactly(Lesson.FAR)
    }

    @Test
    fun `the first Riddle on the board - its goal, the direction, then the clue`() {
        var game: RiddleState = Riddle.start(FreePlay.setup(GameKind.RIDDLE, Level.BASE, 0)) // hides 84
        assertThat(Lessons.riddle(game, crossing = false)).containsExactly(Lesson.RIDDLE_GOAL)
        game = (Riddle.play(game, 50) as RiddlePlay.Accepted).state
        assertThat(Lessons.riddle(game, crossing = false)).containsExactly(Lesson.DIRECTION)
        assertThat(Lessons.riddle(game, crossing = true)).containsExactly(Lesson.CROSS)
        game = (Riddle.play(game, 70) as RiddlePlay.Accepted).state
        assertThat(Lessons.riddle(game, crossing = false)).containsExactly(Lesson.CLUE)
        game = (Riddle.play(game, 84) as RiddlePlay.Accepted).state
        assertThat(Lessons.riddle(game, crossing = false)).isEmpty()
    }

    @Test
    fun `the first Riddle on the keypad says the range, never the board's fold`() {
        var game: RiddleState = Riddle.start(FreePlay.setup(GameKind.RIDDLE, Level.ADVANCED, 0))
        val miss = (100..999).first { it != game.puzzle.number }
        game = (Riddle.play(game, miss) as RiddlePlay.Accepted).state
        assertThat(Lessons.riddle(game, crossing = false)).containsExactly(Lesson.RANGE)
    }
}
