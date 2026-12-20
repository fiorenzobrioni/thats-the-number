package com.callbackdev.thatsthenumber.feature.game.riddle

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.game.GameTags
import com.callbackdev.thatsthenumber.feature.game.Said
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.start
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.tried
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

/**
 * The Riddle's hand (PLANNING.md §7.6 to §7.8): how the page moves as a game is played, what is
 * felt, and what TalkBack is told as things happen. The clock is the test's: each moment is looked
 * at when it comes, the places read off the drawing, as `TargetHandTest` does.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class RiddleHandTest {
    @get:Rule val compose = createComposeRule()

    private var state by mutableStateOf<RiddleUiState?>(null)
    private var drawing by mutableIntStateOf(0)
    private var onPage: RiddleUiState? = null
    private lateinit var view: View

    private fun draw(first: RiddleUiState, reduced: Boolean = false) {
        state = first
        compose.mainClock.autoAdvance = false
        compose.setContent {
            view = LocalView.current
            ThatsTheNumberTheme(reducedMotion = reduced) {
                key(drawing) {
                    val current = checkNotNull(state)
                    SideEffect { onPage = current }
                    RiddleScreen(current, RiddleActions())
                }
            }
        }
        frame()
    }

    private fun frame() = compose.mainClock.advanceTimeByFrame()

    private fun told() {
        Snapshot.sendApplyNotifications()
        frame()
    }

    private fun give(next: RiddleUiState) {
        state = next
        told()
        check(onPage === next) { "the page was not drawn with the state it was given" }
    }

    private fun openAgain() {
        drawing++
        told()
    }

    private fun pass(millis: Long) = compose.mainClock.advanceTimeBy(millis)

    private fun felt(): Int = shadowOf(view).lastHapticFeedbackPerformed()

    private fun announced(): String? = compose.onNodeWithTag(GameTags.ANNOUNCER).fetchSemanticsNode().config
        .getOrNull(SemanticsProperties.ContentDescription)?.joinToString()

    private fun place(tag: String): Rect = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    private fun exists(tag: String): Boolean = runCatching { compose.onNodeWithTag(tag).fetchSemanticsNode() }.isSuccess

    private fun near(a: Float, b: Float) = abs(a - b) < 1.5f

    private fun opening(): RiddleState = start(Level.BASE)

    @Test
    fun `an attempt turns its cell, says its direction and its clue, then folds the rows ruled out`() {
        val game = opening()
        draw(RiddleUiState.of(game))
        val still = place(GameTags.cell(50))
        give(RiddleUiState.of(game.tried(50)))
        pass(32)
        assertWithMessage("the cell turns").that(place(GameTags.cell(50)).width).isLessThan(still.width - 2f)
        assertThat(announced()).isEqualTo("50: the number is lower. New clue: It is not a multiple of 3.")
        assertWithMessage("the rows wait for the turn").that(exists(GameTags.cell(51))).isTrue()
        compose.writeScreenshot("hand-riddle-turning")
        pass(2_000)
        assertThat(near(place(GameTags.cell(50)).width, still.width)).isTrue()
        assertWithMessage("the rows ruled out whole are gone").that(exists(GameTags.cell(51))).isFalse()
        assertThat(exists(GameTags.cell(49))).isTrue()
        compose.writeScreenshot("hand-riddle-folded")
    }

    @Test
    fun `the clue an attempt brings rises into its place`() {
        val game = opening()
        draw(RiddleUiState.of(game))
        give(RiddleUiState.of(game.tried(50)))
        pass(16)
        val rising = place(GameTags.clue(2))
        pass(2_000)
        val settled = place(GameTags.clue(2))
        assertWithMessage("the new clue comes from below").that(rising.top).isGreaterThan(settled.top)
        assertWithMessage("a clue that was there stays").that(exists(GameTags.clue(1))).isTrue()
    }

    @Test
    fun `a page opened on a game under way is at rest`() {
        val game = opening().tried(50)
        draw(RiddleUiState.of(game))
        val cell = place(GameTags.cell(50))
        pass(16)
        assertThat(near(place(GameTags.cell(50)).width, cell.width)).isTrue()
        assertThat(exists(GameTags.cell(51))).isFalse()
        assertThat(announced()).isNull()
        openAgain()
        frame()
        assertThat(announced()).isNull()
    }

    @Test
    fun `an attempt refused shakes its cell and is felt, each time it is refused`() {
        val game = opening().tried(50)
        draw(RiddleUiState.of(game))
        val rest = place(GameTags.cell(45))
        val other = place(GameTags.cell(44))
        give(RiddleUiState.of(game, said = Said(RiddleLine.Tried(45), 1, listOf(45))))
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.REJECT)
        pass(48)
        assertWithMessage("the 45 is shaken").that(near(place(GameTags.cell(45)).left, rest.left)).isFalse()
        assertWithMessage("a number not touched stays").that(near(place(GameTags.cell(44)).left, other.left)).isTrue()
        pass(1_500)
        assertThat(near(place(GameTags.cell(45)).left, rest.left)).isTrue()

        give(RiddleUiState.of(game, said = Said(RiddleLine.Tried(45), 2, listOf(45))))
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.REJECT)
        pass(48)
        assertThat(near(place(GameTags.cell(45)).left, rest.left)).isFalse()
    }

    @Test
    fun `under reduced motion a refusal is felt and nothing shakes`() {
        val game = opening().tried(50)
        draw(RiddleUiState.of(game), reduced = true)
        val rest = place(GameTags.cell(45))
        give(RiddleUiState.of(game, said = Said(RiddleLine.Tried(45), 1, listOf(45))))
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.REJECT)
        pass(48)
        assertThat(near(place(GameTags.cell(45)).left, rest.left)).isTrue()
    }

    @Test
    fun `a number typed and refused shakes where it is typed`() {
        val game = start(Level.ADVANCED).tried(550)
        draw(RiddleUiState.of(game, typed = "500"))
        val rest = place(GameTags.TYPED)
        give(RiddleUiState.of(game, typed = "500", said = Said(RiddleLine.Above(550), 1, listOf(500))))
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.REJECT)
        pass(48)
        assertThat(near(place(GameTags.TYPED).left, rest.left)).isFalse()
        assertThat(
            compose.onNodeWithTag(GameTags.LINE).fetchSemanticsNode().config[SemanticsProperties.Text].joinToString(),
        )
            .isEqualTo("You know it is above 550.")
    }

    @Test
    fun `a number found lifts first, then the end card rises and the win is felt`() {
        val game = opening().tried(50, 20)
        draw(RiddleUiState.of(game))
        give(RiddleUiState.of(game.tried(31), dayToPlay = Level.INTERMEDIATE))
        assertThat(exists(GameTags.END_CARD)).isFalse()
        assertThat(exists(GameTags.BOARD)).isTrue()
        pass(500)
        assertWithMessage("the cell found lifts above its row")
            .that(place(GameTags.cell(31)).top).isLessThan(place(GameTags.cell(32)).top - 2f)
        compose.writeScreenshot("hand-riddle-found-lifting")
        assertThat(exists(GameTags.END_CARD)).isFalse()
        pass(600)
        assertThat(exists(GameTags.END_CARD)).isTrue()
        assertThat(exists(GameTags.BOARD)).isFalse()
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.CONFIRM)
        pass(1_500)
        compose.writeScreenshot("hand-riddle-found-at-rest")
    }

    @Test
    fun `under reduced motion the end card comes at once`() {
        val game = opening().tried(50, 20)
        draw(RiddleUiState.of(game), reduced = true)
        give(RiddleUiState.of(game.tried(31)))
        frame()
        assertThat(exists(GameTags.END_CARD)).isTrue()
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.CONFIRM)
    }

    @Test
    fun `the last attempt missed ends at once, said, and is not felt as a win`() {
        val game = opening().tried(50, 20, 40, 25)
        draw(RiddleUiState.of(game))
        give(RiddleUiState.of(game.tried(35)))
        frame()
        assertThat(exists(GameTags.END_CARD)).isTrue()
        assertThat(felt()).isNotEqualTo(HapticFeedbackConstants.CONFIRM)
        // The direction is told; no clue is new once every one is shown at the end.
        assertThat(announced()).isEqualTo("35: the number is lower.")
    }

    @Test
    fun `a game over taken up is at rest from the first frame`() {
        draw(RiddleUiState.of(opening().tried(50, 20, 31), dayToPlay = Level.ADVANCED))
        assertThat(exists(GameTags.END_CARD)).isTrue()
        assertThat(exists(GameTags.BOARD)).isFalse()
        assertThat(felt()).isNotEqualTo(HapticFeedbackConstants.CONFIRM)
        assertThat(announced()).isNull()
    }
}
