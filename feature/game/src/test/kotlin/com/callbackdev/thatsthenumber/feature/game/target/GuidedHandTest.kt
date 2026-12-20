package com.callbackdev.thatsthenumber.feature.game.target

import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.game.Guided
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.game.GameTags
import com.callbackdev.thatsthenumber.feature.game.target.Targets.step
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

/**
 * The guided game's lessons as they arrive (PLANNING.md §7.6, §7.21), the clock the test's, as in
 * `TargetHandTest`: a new lesson rises into the rule's place on the game's spring while its words are
 * told at once; under reduced motion it stands in its place from the first frame; a page opened anew
 * shows its moment's lesson at rest.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class GuidedHandTest {
    @get:Rule val compose = createComposeRule()

    private var state by mutableStateOf<TargetUiState?>(null)
    private var drawing by mutableIntStateOf(0)
    private var onPage: TargetUiState? = null

    private val begun: TargetState = Target.start(Guided.setup)

    private fun draw(first: TargetUiState, reduced: Boolean = false) {
        state = first
        compose.mainClock.autoAdvance = false
        compose.setContent {
            ThatsTheNumberTheme(reducedMotion = reduced) {
                key(drawing) {
                    val current = checkNotNull(state)
                    SideEffect { onPage = current }
                    TargetScreen(current, TargetActions())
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

    private fun give(next: TargetUiState) {
        state = next
        told()
        check(onPage === next) { "the page was not drawn with the state it was given" }
    }

    private fun openAgain() {
        drawing++
        told()
    }

    private fun pass(millis: Long) = compose.mainClock.advanceTimeBy(millis)

    /** The lesson's box as it is drawn now: the newest, while the last one leaves. */
    private fun box(): Rect = compose.onAllNodesWithTag(GameTags.LESSON_BOX).fetchSemanticsNodes().last().boundsInRoot

    private fun said(): String = compose.onNodeWithTag(GameTags.LESSON).fetchSemanticsNode().config
        .getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString()

    private fun near(a: Float, b: Float) = abs(a - b) < 1.5f

    /** 8 + 3 made, the 11 chosen in the 3's place, as the view model makes it. */
    private fun afterStep(): TargetUiState {
        val next = begun.step(8, Operation.PLUS, 3)
        return TargetUiState.of(next, chosen = next.table.indexOf(11))
    }

    @Test
    fun `a new lesson rises into its place, and is told at once`() {
        draw(TargetUiState.of(begun, chosen = 3))
        give(afterStep())
        frame()
        assertThat(said()).isEqualTo("The two became one, in their place. Each number is used once.")
        val arriving = box()
        compose.writeScreenshot("guided-hand-arriving")
        pass(1_500)
        val rested = box()
        assertWithMessage("the lesson rises from under its place").that(arriving.top > rested.top + 1.5f).isTrue()
        assertThat(compose.onAllNodesWithTag(GameTags.LESSON_BOX).fetchSemanticsNodes()).hasSize(1)
    }

    @Test
    fun `under reduced motion it stands in its place from the first frame`() {
        draw(TargetUiState.of(begun, chosen = 3), reduced = true)
        give(afterStep())
        frame()
        val arriving = box()
        pass(1_500)
        val rested = box()
        assertThat(near(arriving.top, rested.top)).isTrue()
    }

    @Test
    fun `a page opened anew shows its moment's lesson at rest`() {
        draw(afterStep())
        pass(1_500)
        val rested = box()
        openAgain()
        frame()
        assertThat(near(box().top, rested.top)).isTrue()
        assertThat(compose.onAllNodesWithTag(GameTags.LESSON_BOX).fetchSemanticsNodes()).hasSize(1)
    }
}
