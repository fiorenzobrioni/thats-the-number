package com.callbackdev.thatsthenumber.core.domain.slide

import com.callbackdev.thatsthenumber.core.domain.daily.SeededRandom
import com.callbackdev.thatsthenumber.core.model.JoinRule
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.Push.LEFT
import com.callbackdev.thatsthenumber.core.model.Push.RIGHT
import com.callbackdev.thatsthenumber.core.model.QuotientsBoard
import com.callbackdev.thatsthenumber.core.model.SlideBoard
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideSetup
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

/** A Quotients board that can no longer be emptied (PLANNING.md §4.10; Open 76). */
class HopelessTest {
    private fun quotients(text: String) = Slide.start(
        SlideSetup(
            SlideMode.QUOTIENTS,
            Level.BASE,
            date = null,
            place = 0,
            puzzle = QuotientsBoard(SlideTest.board(text), 1, listOf(LEFT)),
        ),
    )

    private fun play(state: SlideState, push: Push) = (Slide.push(state, push) as SlidePlay.Moved).state

    @Test
    fun `values that can all go, and values that cannot, whatever their places`() {
        for (tiles in listOf(
            emptyList(),
            listOf(6, 6),
            listOf(12, 3, 4),
            // The pair of 2s must not vanish: 4 over 2 makes the 2 that takes the other.
            listOf(2, 2, 4),
            // A 1 goes into any tile and leaves it as it was.
            listOf(1, 7, 7),
            listOf(1, 1),
            listOf(24, 4, 3, 2),
        )) {
            assertWithMessage("$tiles").that(Emptying.possible(tiles)).isTrue()
        }
        for (tiles in listOf(listOf(4), listOf(1), listOf(5, 7), listOf(12, 3), listOf(2, 2, 2), listOf(6, 4, 9))) {
            assertWithMessage("$tiles").that(Emptying.possible(tiles)).isFalse()
        }
    }

    @Test
    fun `a board is hopeless from the push that makes it so, and an undo brings it back`() {
        val game = quotients("12 0 0 0 / 3 0 0 0 / 4 0 0 0 / 0 0 6 6")
        assertThat(Slide.hopeless(game)).isFalse()
        val sixes = play(game, LEFT)
        assertThat(sixes.board.toString()).isEqualTo("12 0 0 0 / 3 0 0 0 / 4 0 0 0 / 0 0 0 0")
        assertThat(Slide.hopeless(sixes)).isFalse()

        // 16, 4, 2, 2: the 2s must each divide; side by side they vanish, and 16 and 4 leave a 4.
        val pair = quotients("0 0 0 16 / 0 0 0 0 / 2 2 0 0 / 0 0 0 4")
        assertThat(Slide.hopeless(pair)).isFalse()
        val gone = play(pair, LEFT)
        assertThat(gone.board.toString()).isEqualTo("16 0 0 0 / 0 0 0 0 / 0 0 0 0 / 4 0 0 0")
        assertThat(Slide.hopeless(gone)).isTrue()
        // Still so after another push; not once it is undone, nor when the game is over.
        assertThat(Slide.hopeless(play(gone, RIGHT))).isTrue()
        assertThat(Slide.hopeless(Slide.undo(gone))).isFalse()
        assertThat(Slide.hopeless(Slide.seeTheWay(gone))).isFalse()
    }

    @Test
    fun `values that could go but whose places keep them apart are not called hopeless`() {
        // Four of each on a full board no push changes: their values alone would all go.
        val full = quotients("2 3 5 7 / 3 5 7 2 / 5 7 2 3 / 7 2 3 5")
        assertThat(Slide.blocked(full)).isTrue()
        assertThat(Slide.hopeless(full)).isFalse()
    }

    @Test
    fun `no other mode is ever hopeless`() {
        assertThat(Slide.hopeless(Slide.start(SlideGames.classic(1)))).isFalse()
        assertThat(Slide.hopeless(Slide.start(SlideGames.free(SlideMode.PROBLEM, Level.BASE, 0)))).isFalse()
    }

    @Test
    fun `no board of the files is hopeless along its way`() {
        for (level in Level.entries) {
            for ((place, board) in Quotients.all(level).withIndex()) {
                var state = Slide.start(SlideGames.of(SlideMode.QUOTIENTS, level, null, place))
                for (push in board.way) {
                    assertWithMessage("$level, $place: ${state.board}").that(Slide.hopeless(state)).isFalse()
                    state = play(state, push)
                }
            }
        }
    }

    @Test
    fun `a board called hopeless is emptied by no pushes at all`() {
        val random = SeededRandom(76)
        var called = 0
        for (level in Level.entries) {
            for (place in 0 until 100) {
                var state = Slide.start(SlideGames.of(SlideMode.QUOTIENTS, level, null, place))
                while (!state.status.finished && !Slide.hopeless(state)) {
                    val push = Push.entries[random.nextInt(4)]
                    state = (Slide.push(state, push) as? SlidePlay.Moved)?.state ?: continue
                    if (state.moves > 40) break
                }
                // Every board its pushes can reach, when few enough tiles are left to walk them all.
                if (Slide.hopeless(state) && state.board.tiles <= 5) {
                    called++
                    assertWithMessage("$level, $place: ${state.board}").that(emptied(state.board)).isFalse()
                }
            }
        }
        assertThat(called).isGreaterThan(50)
    }

    /** Whether any run of pushes empties [board], every board reached looked at once. */
    private fun emptied(board: SlideBoard): Boolean {
        val seen = hashSetOf(board)
        val open = ArrayDeque(listOf(board))
        while (open.isNotEmpty()) {
            val next = open.removeFirst()
            if (next.isEmpty) return true
            for (push in Push.entries) {
                val after = Slides.push(next, push, JoinRule.QUOTIENT).board
                if (seen.add(after)) open += after
            }
        }
        return false
    }
}
