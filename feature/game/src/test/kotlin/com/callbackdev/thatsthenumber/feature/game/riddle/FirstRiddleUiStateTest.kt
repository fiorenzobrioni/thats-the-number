package com.callbackdev.thatsthenumber.feature.game.riddle

import com.callbackdev.thatsthenumber.core.domain.game.Lesson
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.start
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.tried
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/**
 * The first Riddle's lines as a state (PLANNING.md §4.17, §7.21): the moment's one, on the board and
 * on the keypad, from the day's games of 14 January 2027 (Base hides 31, Intermediate 90, Advanced
 * 924); none in any other Riddle, and none once the game is over.
 */
class FirstRiddleUiStateTest {
    private fun lessons(page: RiddleUiState) = page.lessons

    @Test
    fun `on the board - the goal, the direction, the clues, the crossing out`() {
        val base = start(Level.BASE)
        assertThat(lessons(RiddleUiState.of(base, teaching = true))).containsExactly(Lesson.RIDDLE_GOAL)
        assertThat(lessons(RiddleUiState.of(base.tried(50), teaching = true))).containsExactly(Lesson.DIRECTION)
        assertThat(lessons(RiddleUiState.of(base.tried(50, 20), teaching = true))).containsExactly(Lesson.CLUE)
        assertThat(lessons(RiddleUiState.of(base.tried(50), crossOut = true, teaching = true)))
            .containsExactly(Lesson.CROSS)
        val intermediate = start(Level.INTERMEDIATE)
        assertThat(lessons(RiddleUiState.of(intermediate.tried(50), teaching = true)))
            .containsExactly(Lesson.DIRECTION)
    }

    @Test
    fun `on the keypad - the goal, then the range, never the board's lines`() {
        val advanced = start(Level.ADVANCED)
        assertThat(lessons(RiddleUiState.of(advanced, teaching = true))).containsExactly(Lesson.RIDDLE_GOAL)
        assertThat(lessons(RiddleUiState.of(advanced.tried(500), teaching = true))).containsExactly(Lesson.RANGE)
        // No "Cross out" on the keypad: whatever the hand held, its line is never said there.
        assertThat(lessons(RiddleUiState.of(advanced.tried(500), crossOut = true, teaching = true)))
            .containsExactly(Lesson.RANGE)
        assertThat(lessons(RiddleUiState.of(advanced.tried(500, 800), teaching = true))).containsExactly(Lesson.CLUE)
    }

    @Test
    fun `over, won or lost, the rule stands again`() {
        val base = start(Level.BASE)
        assertThat(lessons(RiddleUiState.of(base.tried(31), teaching = true))).isEmpty()
        assertThat(lessons(RiddleUiState.of(base.tried(50, 20, 40, 35, 33), teaching = true))).isEmpty()
    }

    @Test
    fun `any other Riddle says none`() {
        val base = start(Level.BASE)
        for (page in listOf(RiddleUiState.of(base), RiddleUiState.of(base.tried(50), crossOut = true))) {
            assertThat(page.teaching).isFalse()
            assertThat(page.lessons).isEmpty()
        }
    }
}
