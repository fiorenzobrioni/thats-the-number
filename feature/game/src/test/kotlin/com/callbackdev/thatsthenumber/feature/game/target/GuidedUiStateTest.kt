package com.callbackdev.thatsthenumber.feature.game.target

import com.callbackdev.thatsthenumber.core.designsystem.page.WhatNext
import com.callbackdev.thatsthenumber.core.domain.game.Guided
import com.callbackdev.thatsthenumber.core.domain.game.Lesson
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.feature.game.target.Targets.places
import com.callbackdev.thatsthenumber.feature.game.target.Targets.start
import com.callbackdev.thatsthenumber.feature.game.target.Targets.step
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * The guided first game's page as a state (PLANNING.md §4.17, §7.21): the lesson of every moment,
 * read from the game and the hand alone, so a game taken up shows its moment's; its end, with
 * "Start playing" alone and nothing to share. 2, 3, 7, 8 → 13.
 */
class GuidedUiStateTest {
    private val begun: TargetState = Target.start(Guided.setup)

    private fun lessons(game: TargetState, chosen: Int? = null, refused: Boolean = false): List<Lesson> =
        TargetUiState.of(game, chosen = chosen, refused = refused).lessons

    @Test
    fun `before the first step, the goal, and with a number chosen the operation`() {
        assertThat(lessons(begun)).containsExactly(Lesson.GOAL)
        assertThat(lessons(begun, chosen = begun.table.indexOf(8))).containsExactly(Lesson.OPERATION)
    }

    @Test
    fun `a step refused says it costs nothing, until the next touch`() {
        // 8 − 3 and 7 − 2 leave two fives: their difference would be zero.
        val fives = begun.step(8, Operation.MINUS, 3).step(7, Operation.MINUS, 2)
        assertThat(fives.table).containsExactly(5, 5)
        val (first, _) = fives.places(5, 5)
        assertThat(lessons(fives, chosen = first, refused = true)).containsExactly(Lesson.REFUSED)
        assertThat(lessons(fives, chosen = first)).containsExactly(Lesson.FAR)
    }

    @Test
    fun `after a step, the target one step away or more`() {
        val near = begun.step(8, Operation.PLUS, 3)
        assertThat(lessons(near, chosen = near.table.indexOf(11))).containsExactly(Lesson.STEP)
        val far = begun.step(7, Operation.TIMES, 8)
        assertThat(lessons(far, chosen = far.table.indexOf(56))).containsExactly(Lesson.FAR)
        // Taken up at rest, nothing chosen: the same moment, the same line.
        assertThat(lessons(far)).containsExactly(Lesson.FAR)
    }

    @Test
    fun `the win says a number was left, then that this is all`() {
        val won = begun.step(8, Operation.PLUS, 3).step(11, Operation.PLUS, 2)
        val page = TargetUiState.of(won)
        assertThat(page.lessons).containsExactly(Lesson.UNUSED, Lesson.DONE).inOrder()
        assertThat(page.shareable).isFalse()
        assertThat(page.end?.won).isTrue()
        assertThat(
            page.end?.next,
        ).isEqualTo(WhatNext(practice = false, level = null, another = false, startPlaying = true))
    }

    @Test
    fun `a guided game given up says no lesson, and still starts the playing`() {
        val given = TargetUiState.of(Target.giveUp(begun.step(7, Operation.TIMES, 8)))
        assertThat(given.lessons).isEmpty()
        assertThat(given.end?.won).isFalse()
        assertThat(given.end?.next?.startPlaying).isTrue()
        assertThat(given.shareable).isFalse()
    }

    @Test
    fun `any other game says no lesson, even after a refusal`() {
        val daily = start(Level.BASE)
        assertThat(TargetUiState.of(daily, refused = true).lessons).isEmpty()
        assertThat(TargetUiState.of(daily).guided).isFalse()
        assertThat(TargetUiState.of(begun).guided).isTrue()
    }
}
