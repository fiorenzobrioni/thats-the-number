package com.callbackdev.thatsthenumber.feature.game.target

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.sound.Feel
import com.callbackdev.thatsthenumber.core.designsystem.sound.GameSound
import com.callbackdev.thatsthenumber.core.designsystem.sound.LocalFeel
import com.callbackdev.thatsthenumber.core.designsystem.sound.LocalSoundPlayer
import com.callbackdev.thatsthenumber.core.designsystem.sound.SoundPlayer
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.testing.spoken
import com.callbackdev.thatsthenumber.core.testing.voiceIsPolite
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.game.GameTags
import com.callbackdev.thatsthenumber.feature.game.Said
import com.callbackdev.thatsthenumber.feature.game.target.Targets.places
import com.callbackdev.thatsthenumber.feature.game.target.Targets.start
import com.callbackdev.thatsthenumber.feature.game.target.Targets.step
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
 * Target's hand (PLANNING.md §7.6 to §7.8): how the page moves as a game is played, what is felt,
 * and what TalkBack is told as things happen. The clock is the test's: each moment is looked at
 * when it comes, the places read off the drawing.
 *
 * With the clock stopped nothing tells the page that its state was written, as the phone does in
 * the app: the test tells it ([give]), and the frame after that draws it. A moment is counted from
 * there, so a test never looks at one before it has come.
 *
 * The pictures of the moments in between go to `build/screenshots`, for a person to look at.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class TargetHandTest {
    @get:Rule val compose = createComposeRule()

    private var state by mutableStateOf<TargetUiState?>(null)
    private var drawing by mutableIntStateOf(0)

    /** The state the page was last drawn with. */
    private var onPage: TargetUiState? = null
    private lateinit var view: View

    /** What the page asked to be heard, in order (PLANNING.md §6.6). */
    private val heard = mutableListOf<GameSound>()

    /**
     * The page of [first], the clock stopped: the test moves the time, and the page with [state].
     * [reduced] is the motion the page is drawn under (the player's "less", true, or "full", false);
     * [feel] the player's two switches.
     */
    private fun draw(first: TargetUiState, reduced: Boolean = false, feel: Feel = Feel()) {
        state = first
        compose.mainClock.autoAdvance = false
        compose.setContent {
            view = LocalView.current
            ThatsTheNumberTheme(reducedMotion = reduced) {
                CompositionLocalProvider(
                    LocalFeel provides feel,
                    LocalSoundPlayer provides SoundPlayer {
                        heard += it
                    },
                ) {
                    // A new drawing is a page opened anew: what it sees then is at rest.
                    key(drawing) {
                        val current = checkNotNull(state)
                        SideEffect { onPage = current }
                        TargetScreen(current, TargetActions())
                    }
                }
            }
        }
        frame()
    }

    private fun frame() = compose.mainClock.advanceTimeByFrame()

    /** What the test wrote is told to the page, and the next frame draws it. */
    private fun told() {
        Snapshot.sendApplyNotifications()
        frame()
    }

    /** The page is given [next], as its view model gives it a new state, and has drawn it when this returns. */
    private fun give(next: TargetUiState) {
        state = next
        told()
        check(onPage === next) { "the page was not drawn with the state it was given" }
    }

    /** The page opened anew on the state it has: the game left and come back to. */
    private fun openAgain() {
        drawing++
        told()
    }

    private fun pass(millis: Long) = compose.mainClock.advanceTimeBy(millis)

    private fun felt(): Int = shadowOf(view).lastHapticFeedbackPerformed()

    private fun announced(): String? = compose.spoken()

    /** Where the tile [key] stands now, as it is drawn. */
    private fun tile(key: String): Rect = compose.onNodeWithTag(GameTags.tile(key)).fetchSemanticsNode().boundsInRoot

    private fun exists(tag: String): Boolean = compose.onNodeWithTag(tag).isDisplayedOrExists()

    private fun androidx.compose.ui.test.SemanticsNodeInteraction.isDisplayedOrExists(): Boolean =
        runCatching { fetchSemanticsNode() }.isSuccess

    private fun near(a: Float, b: Float) = abs(a - b) < 1.5f

    /** The day's Intermediate, as the page opens it. */
    private fun opening(): TargetState = start(Level.INTERMEDIATE)

    /** 25 + 6 made from [game], as the view model makes it: the 31 chosen in the 6's place. */
    private fun afterStep(game: TargetState): TargetUiState {
        val next = game.step(25, Operation.PLUS, 6)
        return TargetUiState.of(next, chosen = next.table.indexOf(31))
    }

    @Test
    fun `a step slides the numbers that stay to their new places`() {
        val game = opening()
        draw(TargetUiState.of(game))
        // Five numbers are three and two; after the step four stand in one row.
        val before = tile("n3")
        give(afterStep(game))
        val leaving = tile("n3")
        assertWithMessage("the 10 starts from where it stood").that(near(leaving.top, before.top)).isTrue()
        compose.writeScreenshot("hand-step-moving")
        pass(1_500)
        val after = tile("n3")
        assertWithMessage("the 10 has gone to its new row").that(near(after.top, before.top)).isFalse()
        // The result arrived in its own place, under its own key.
        assertThat(exists(GameTags.tile("s0"))).isTrue()
        compose.writeScreenshot("hand-step-done")
    }

    @Test
    fun `under reduced motion a step puts every number in its place at once`() {
        val game = opening()
        draw(TargetUiState.of(game), reduced = true)
        val before = tile("n3")
        give(afterStep(game))
        frame()
        val now = tile("n3")
        pass(1_500)
        val after = tile("n3")
        assertThat(near(now.top, after.top) && near(now.left, after.left)).isTrue()
        assertThat(near(after.top, before.top)).isFalse()
    }

    @Test
    fun `a step is told to TalkBack as it is made, and a page opened anew tells nothing`() {
        val game = opening()
        draw(TargetUiState.of(game))
        assertThat(announced()).isNull()
        give(afterStep(game))
        // The page's voice is seen silent for a look before it says its first sentence.
        pass(VOICE_MILLIS)
        assertThat(announced()).isEqualTo("25 plus 6 makes 31")
        assertThat(compose.voiceIsPolite()).isTrue()
        openAgain()
        frame()
        assertThat(announced()).isNull()
    }

    @Test
    fun `a step refused shakes the two numbers touched and is felt, each time it is refused`() {
        val game = opening()
        val (first, second) = game.places(25, 6)
        draw(TargetUiState.of(game, chosen = first, operation = Operation.DIVIDED))
        val rest = tile("n4")
        val other = tile("n2")
        give(TargetUiState.of(game, chosen = first, said = Said(TargetLine.NotWhole(25, 6), 1, listOf(first, second))))
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.REJECT)
        pass(48)
        assertWithMessage("the 25 is shaken").that(near(tile("n4").left, rest.left)).isFalse()
        assertWithMessage("a number not touched stays").that(near(tile("n2").left, other.left)).isTrue()
        compose.writeScreenshot("hand-refused-shaking")
        pass(1_500)
        assertThat(near(tile("n4").left, rest.left)).isTrue()

        // The same step refused again is a moment of its own.
        give(TargetUiState.of(game, chosen = first, said = Said(TargetLine.NotWhole(25, 6), 2, listOf(first, second))))
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.REJECT)
        pass(48)
        assertThat(near(tile("n4").left, rest.left)).isFalse()
    }

    @Test
    fun `a refusal on the page when it is drawn is at rest and felt no more`() {
        val game = opening()
        val (first, second) = game.places(25, 6)
        draw(TargetUiState.of(game, chosen = first, said = Said(TargetLine.NotWhole(25, 6), 1, listOf(first, second))))
        val rest = tile("n4")
        pass(48)
        assertThat(near(tile("n4").left, rest.left)).isTrue()
        assertThat(felt()).isNotEqualTo(HapticFeedbackConstants.REJECT)
    }

    @Test
    fun `under reduced motion a refusal is felt and nothing shakes`() {
        val game = opening()
        val (first, second) = game.places(25, 6)
        draw(TargetUiState.of(game, chosen = first), reduced = true)
        val rest = tile("n4")
        give(TargetUiState.of(game, chosen = first, said = Said(TargetLine.NotWhole(25, 6), 1, listOf(first, second))))
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.REJECT)
        pass(48)
        assertThat(near(tile("n4").left, rest.left)).isTrue()
    }

    @Test
    fun `an operation touched before a number is felt as a refusal`() {
        val game = opening()
        draw(TargetUiState.of(game))
        give(TargetUiState.of(game, said = Said(TargetLine.ChooseFirst, 1)))
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.REJECT)
    }

    @Test
    fun `a number found lifts first, then the end card rises and the win is felt`() {
        val game = opening().step(25, Operation.PLUS, 6).step(31, Operation.TIMES, 6)
        draw(TargetUiState.of(game, chosen = game.table.indexOf(186), operation = Operation.MINUS))
        val panel = compose.onNodeWithTag(GameTags.TARGET).fetchSemanticsNode().boundsInRoot
        give(TargetUiState.of(game.step(186, Operation.MINUS, 10), dayToPlay = Level.ADVANCED))
        // The play stays while the number settles and lifts; the end card has not come.
        assertThat(exists(GameTags.END_CARD)).isFalse()
        assertThat(exists(GameTags.OPERATIONS)).isTrue()
        pass(500)
        val lifted = compose.onNodeWithTag(GameTags.TARGET).fetchSemanticsNode().boundsInRoot
        assertWithMessage("the target's panel lifts with the number found").that(lifted.top).isLessThan(panel.top)
        compose.writeScreenshot("hand-found-lifting")
        assertThat(exists(GameTags.END_CARD)).isFalse()
        pass(600)
        assertThat(exists(GameTags.END_CARD)).isTrue()
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.CONFIRM)
        compose.writeScreenshot("hand-found-rising")
        pass(1_500)
        compose.writeScreenshot("hand-found-at-rest")
    }

    @Test
    fun `under reduced motion the end card comes at once`() {
        val game = opening().step(25, Operation.PLUS, 6).step(31, Operation.TIMES, 6)
        draw(TargetUiState.of(game), reduced = true)
        give(TargetUiState.of(game.step(186, Operation.MINUS, 10)))
        frame()
        assertThat(exists(GameTags.END_CARD)).isTrue()
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.CONFIRM)
    }

    @Test
    fun `a game given up ends at once, and is not felt as a win`() {
        val game = opening().step(25, Operation.PLUS, 6)
        draw(TargetUiState.of(game))
        give(TargetUiState.of(Target.giveUp(game)))
        frame()
        assertThat(exists(GameTags.END_CARD)).isTrue()
        assertThat(felt()).isNotEqualTo(HapticFeedbackConstants.CONFIRM)
    }

    @Test
    fun `a game over taken up is at rest from the first frame`() {
        val won = Targets.intermediateWon()
        draw(TargetUiState.of(won, dayToPlay = Level.ADVANCED))
        assertThat(exists(GameTags.END_CARD)).isTrue()
        assertThat(exists(GameTags.OPERATIONS)).isFalse()
        assertThat(felt()).isNotEqualTo(HapticFeedbackConstants.CONFIRM)
        assertThat(announced()).isNull()
    }

    @Test
    fun `a milestone reached rises into its place and is told, and a page opened anew shows it at rest`() {
        val game = opening().step(25, Operation.PLUS, 6).step(31, Operation.TIMES, 6)
        draw(TargetUiState.of(game, chosen = game.table.indexOf(186), operation = Operation.MINUS))
        val won = game.step(186, Operation.MINUS, 10)
        give(TargetUiState.of(won, dayToPlay = Level.ADVANCED))
        pass(3_000)
        // The milestone comes when the database has answered the move: after the end, on a page at rest.
        val note = GameTags.milestone(Milestone.BOTH_IN_A_DAY.name)
        give(TargetUiState.of(won, dayToPlay = Level.ADVANCED, milestones = listOf(Milestone.BOTH_IN_A_DAY)))
        val coming = compose.onNodeWithTag(note).fetchSemanticsNode().boundsInRoot
        compose.writeScreenshot("hand-milestone-coming")
        pass(2_000)
        val atRest = compose.onNodeWithTag(note).fetchSemanticsNode().boundsInRoot
        assertWithMessage("the note rises into its place").that(coming.top).isGreaterThan(atRest.top + 1.5f)
        compose.writeScreenshot("hand-milestone-at-rest")
        // Opened anew the page may stand scrolled elsewhere: the note is read against the card under it.
        val gap = cardTop() - atRest.top
        openAgain()
        val reopened = compose.onNodeWithTag(note).fetchSemanticsNode().boundsInRoot
        assertWithMessage("a page opened anew shows the note where it rests")
            .that(near(cardTop() - reopened.top, gap)).isTrue()
    }

    private fun cardTop(): Float = compose.onNodeWithTag(GameTags.END_CARD).fetchSemanticsNode().boundsInRoot.top

    @Test
    fun `under reduced motion a milestone does not move`() {
        val won = Targets.intermediateWon()
        val game = opening().step(25, Operation.PLUS, 6).step(31, Operation.TIMES, 6)
        draw(TargetUiState.of(game), reduced = true)
        give(TargetUiState.of(won))
        pass(3_000)
        val note = GameTags.milestone(Milestone.WHOLE_DAY.name)
        give(TargetUiState.of(won, milestones = listOf(Milestone.WHOLE_DAY)))
        val coming = compose.onNodeWithTag(note).fetchSemanticsNode().boundsInRoot
        pass(2_000)
        val atRest = compose.onNodeWithTag(note).fetchSemanticsNode().boundsInRoot
        assertWithMessage(
            "under reduced motion the note fades in where it rests",
        ).that(near(coming.top, atRest.top)).isTrue()
    }

    @Test
    fun `a number touched is felt and heard as a key`() {
        draw(TargetUiState.of(opening()))
        compose.onNodeWithTag(GameTags.tile("n0")).performClick()
        frame()
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.KEYBOARD_TAP)
        assertThat(heard).containsExactly(GameSound.KEY)
    }

    @Test
    fun `a step is heard once as it is made, an undo never, a page opened anew not again`() {
        val game = opening()
        draw(TargetUiState.of(game))
        give(afterStep(game))
        assertThat(heard).containsExactly(GameSound.STEP)
        give(TargetUiState.of(game))
        openAgain()
        give(afterStep(game))
        assertThat(heard).containsExactly(GameSound.STEP, GameSound.STEP).inOrder()
        openAgain()
        frame()
        assertThat(heard).hasSize(2)
    }

    @Test
    fun `a refusal is heard each time, the win once its number has lifted, a game given up never`() {
        val game = opening()
        val (first, second) = game.places(25, 6)
        draw(TargetUiState.of(game, chosen = first))
        give(TargetUiState.of(game, chosen = first, said = Said(TargetLine.NotWhole(25, 6), 1, listOf(first, second))))
        give(TargetUiState.of(game, chosen = first, said = Said(TargetLine.NotWhole(25, 6), 2, listOf(first, second))))
        assertThat(heard).containsExactly(GameSound.REFUSAL, GameSound.REFUSAL)

        heard.clear()
        val near = game.step(25, Operation.PLUS, 6).step(31, Operation.TIMES, 6)
        give(TargetUiState.of(near))
        heard.clear()
        give(TargetUiState.of(near.step(186, Operation.MINUS, 10)))
        assertThat(heard).containsExactly(GameSound.STEP)
        pass(1_100)
        assertThat(heard).containsExactly(GameSound.STEP, GameSound.WIN).inOrder()
    }

    @Test
    fun `a game given up is not heard as a win`() {
        val game = opening().step(25, Operation.PLUS, 6)
        draw(TargetUiState.of(game))
        give(TargetUiState.of(Target.giveUp(game)))
        pass(1_500)
        assertThat(heard).isEmpty()
    }

    @Test
    fun `under less motion the win is heard and felt at once`() {
        val game = opening().step(25, Operation.PLUS, 6).step(31, Operation.TIMES, 6)
        draw(TargetUiState.of(game), reduced = true)
        give(TargetUiState.of(game.step(186, Operation.MINUS, 10)))
        frame()
        assertThat(heard).containsExactly(GameSound.STEP, GameSound.WIN).inOrder()
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.CONFIRM)
    }

    @Test
    fun `under full motion the win is heard and felt once the number has lifted`() {
        val game = opening().step(25, Operation.PLUS, 6).step(31, Operation.TIMES, 6)
        draw(TargetUiState.of(game), reduced = false)
        give(TargetUiState.of(game.step(186, Operation.MINUS, 10)))
        frame()
        assertThat(heard).containsExactly(GameSound.STEP)
        pass(1_100)
        assertThat(heard).containsExactly(GameSound.STEP, GameSound.WIN).inOrder()
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.CONFIRM)
    }

    @Test
    fun `a milestone is heard once as its note arrives, and not on a page opened anew`() {
        val won = Targets.intermediateWon()
        val game = opening().step(25, Operation.PLUS, 6).step(31, Operation.TIMES, 6)
        draw(TargetUiState.of(game), reduced = true)
        give(TargetUiState.of(won))
        pass(3_000)
        heard.clear()
        give(TargetUiState.of(won, milestones = listOf(Milestone.WHOLE_DAY, Milestone.BOTH_IN_A_DAY)))
        pass(1_000)
        assertThat(heard).containsExactly(GameSound.MILESTONE)
        openAgain()
        pass(1_000)
        assertThat(heard).containsExactly(GameSound.MILESTONE)
    }

    @Test
    fun `with the switches off nothing is heard and nothing is felt`() {
        val game = opening()
        val (first, second) = game.places(25, 6)
        draw(TargetUiState.of(game), feel = Feel(sound = false, haptics = false))
        compose.onNodeWithTag(GameTags.tile("n0")).performClick()
        frame()
        give(afterStep(game))
        give(TargetUiState.of(game, chosen = first, said = Said(TargetLine.NotWhole(25, 6), 1, listOf(first, second))))
        frame()
        assertThat(heard).isEmpty()
        assertThat(felt()).isNotEqualTo(HapticFeedbackConstants.KEYBOARD_TAP)
        assertThat(felt()).isNotEqualTo(HapticFeedbackConstants.REJECT)
    }

    private companion object {
        /** The page's voice says its first sentence after one look of the phone's, silent. */
        const val VOICE_MILLIS = 250L
    }
}
