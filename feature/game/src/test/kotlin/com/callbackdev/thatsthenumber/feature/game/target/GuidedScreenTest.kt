package com.callbackdev.thatsthenumber.feature.game.target

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.game.Guided
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.game.GameTags
import com.callbackdev.thatsthenumber.feature.game.target.Targets.step
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The guided first game's page drawn from its states (PLANNING.md §4.17, §7.21): its top bar, the
 * lesson of every moment in the rule's place, told to TalkBack; the win with its two lines above
 * the end card, "Start playing" alone and the card of 13; in the three languages, dark, at twice the
 * text size and on an open foldable.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class GuidedScreenTest {
    @get:Rule val compose = createComposeRule()

    private val touched = mutableListOf<String>()
    private val begun: TargetState = Target.start(Guided.setup)
    private val won: TargetState = begun.step(8, Operation.PLUS, 3).step(11, Operation.PLUS, 2)

    private fun draw(state: TargetUiState, dark: Boolean = false) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) {
                TargetScreen(
                    state,
                    TargetActions(
                        onBack = { touched += "back" },
                        onStartPlaying = { touched += "start playing" },
                    ),
                )
            }
        }
    }

    /** What the lesson's place says to TalkBack, and whether it is told as it changes. */
    private fun lesson(): String = compose.onNodeWithTag(GameTags.LESSON).fetchSemanticsNode().config
        .getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString()

    private fun lessonLive(): LiveRegionMode? =
        compose.onNodeWithTag(GameTags.LESSON).fetchSemanticsNode().config.getOrNull(SemanticsProperties.LiveRegion)

    @Test
    fun `as it opens - its top bar, and the goal in the rule's place`() {
        draw(TargetUiState.of(begun))
        compose.onNodeWithContentDescription("Target · First game").assertIsDisplayed()
        assertThat(lesson()).isEqualTo("Build 13 from these numbers. Two of them and an operation make a new one.")
        assertThat(lessonLive()).isEqualTo(LiveRegionMode.Polite)
        compose.onNodeWithTag(GameTags.LESSON_BOX).assertIsDisplayed()
        // The lesson stands where the rule stands in every other game: the rule is not said too.
        compose.onNodeWithText("Reach the target. Each number once; not all are needed.").assertDoesNotExist()
        compose.onNodeWithContentDescription("Target: 13").assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("guided-goal")
    }

    @Test
    fun `every moment's lesson, as the page draws it`() {
        var state by mutableStateOf(TargetUiState.of(begun))
        compose.setContent { ThatsTheNumberTheme { TargetScreen(state, TargetActions()) } }
        val near = begun.step(8, Operation.PLUS, 3)
        val far = begun.step(7, Operation.TIMES, 8)
        val fives = begun.step(8, Operation.MINUS, 3).step(7, Operation.MINUS, 2)
        val moments = listOf(
            TargetUiState.of(begun, chosen = 3) to "Now an operation, then a second number.",
            TargetUiState.of(near, chosen = near.table.indexOf(11)) to
                "The two became one, in their place. Each number is used once.",
            TargetUiState.of(fives, chosen = 0, operation = Operation.MINUS, refused = true) to
                "A step refused costs nothing.",
            TargetUiState.of(far, chosen = far.table.indexOf(56)) to
                "From here 13 is more than a step away. Undo takes a step back; Help shows one.",
        )
        for ((page, said) in moments) {
            state = page
            compose.waitForIdle()
            assertThat(lesson()).isEqualTo(said)
            compose.assertAccessible()
        }
        compose.writeScreenshot("guided-far")
    }

    @Test
    fun `the win - its two lines stay above the card, which offers only to start playing`() {
        draw(TargetUiState.of(won))
        assertThat(lesson()).isEqualTo(
            "Not every number was needed. That is all there is to it. Two numbers a day: one to build, one to find.",
        )
        compose.onNodeWithText("That’s the number.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Built in 2 steps.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag(GameTags.SHARE).assertDoesNotExist()
        compose.onNodeWithTag(GameTags.NEXT_PRACTICE).assertDoesNotExist()
        compose.onNodeWithTag(GameTags.NEXT_ANOTHER).assertDoesNotExist()
        compose.onNodeWithTag(GameTags.NEXT_LEVEL).assertDoesNotExist()
        compose.onNodeWithTag(GameTags.NEXT_START).performScrollTo().assertIsDisplayed().performClick()
        assertThat(touched).containsExactly("start playing")
        compose.onNodeWithContentDescription("The card of 13").assertExists()
        compose.walkPage(hasTestTag(GameTags.PAGE), "guided-won")
    }

    @Test
    fun `given up - the target and a way, no lesson, and the playing starts all the same`() {
        draw(TargetUiState.of(Target.giveUp(begun.step(7, Operation.TIMES, 8))))
        assertThat(lesson()).isEqualTo("Reach the target. Each number once; not all are needed.")
        assertThat(lessonLive()).isNull()
        compose.onNodeWithText("The target was 13.").assertIsDisplayed()
        compose.onNodeWithTag(GameTags.NEXT_START).performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag(GameTags.SHARE).assertDoesNotExist()
        compose.assertAccessible()
    }

    @Test
    fun `dark`() {
        draw(TargetUiState.of(begun, chosen = 3), dark = true)
        compose.onNodeWithTag(GameTags.LESSON_BOX).assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("guided-operation-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian`() {
        draw(TargetUiState.of(begun.step(7, Operation.TIMES, 8)))
        compose.onNodeWithContentDescription("Bersaglio · Prima partita").assertIsDisplayed()
        assertThat(lesson()).isEqualTo(
            "Da qui 13 è a più di un passo. Annulla torna indietro di un passo; Aiuto te ne mostra uno.",
        )
        compose.assertAccessible()
        compose.writeScreenshot("guided-far-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        draw(TargetUiState.of(begun))
        compose.onNodeWithContentDescription("Diana · Primera partida").assertIsDisplayed()
        assertThat(lesson()).isEqualTo("Construye 13 con estos números. Dos de ellos y una operación hacen uno nuevo.")
        compose.assertAccessible()
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, the end`() {
        draw(TargetUiState.of(won))
        compose.onNodeWithText("Empezar a jugar").performScrollTo().assertIsDisplayed()
        compose.assertAccessible()
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size nothing is cut`() {
        draw(TargetUiState.of(begun.step(7, Operation.TIMES, 8)))
        compose.walkPage(hasTestTag(GameTags.PAGE), "guided-far-large")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size the win is walked whole`() {
        draw(TargetUiState.of(won))
        compose.walkPage(hasTestTag(GameTags.PAGE), "guided-won-large")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `on an open foldable`() {
        draw(TargetUiState.of(begun))
        compose.walkPage(hasTestTag(GameTags.PAGE), "guided-foldable")
    }
}
