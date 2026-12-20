package com.callbackdev.thatsthenumber.feature.game.riddle

import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.game.GameTags
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.start
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.tried
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The first Riddle's lines drawn (PLANNING.md §4.17, §7.21): in the rule's place, on the board and
 * on the keypad, told to TalkBack; the rule back once the game is over; in the three languages, at
 * twice the text size and on an open foldable.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class FirstRiddleScreenTest {
    @get:Rule val compose = createComposeRule()

    private fun draw(state: RiddleUiState, dark: Boolean = false) {
        compose.setContent { ThatsTheNumberTheme(darkTheme = dark) { RiddleScreen(state, RiddleActions()) } }
    }

    private fun lesson(): String = compose.onNodeWithTag(GameTags.LESSON).fetchSemanticsNode().config
        .getOrNull(SemanticsProperties.ContentDescription).orEmpty().joinToString()

    private fun live(): LiveRegionMode? =
        compose.onNodeWithTag(GameTags.LESSON).fetchSemanticsNode().config.getOrNull(SemanticsProperties.LiveRegion)

    @Test
    fun `the goal, in the rule's place`() {
        draw(RiddleUiState.of(start(Level.BASE), teaching = true))
        assertThat(lesson()).isEqualTo(
            "A number is hidden from 1 to 100, and the clues speak of it. " +
                "Try one: each attempt missed says higher or lower.",
        )
        assertThat(live()).isEqualTo(LiveRegionMode.Polite)
        compose.onNodeWithText("A number from 1 to 100, in 5 attempts.", substring = true).assertDoesNotExist()
        compose.assertAccessible()
        compose.writeScreenshot("first-riddle-goal")
    }

    @Test
    fun `on the board, after an attempt missed`() {
        draw(RiddleUiState.of(start(Level.INTERMEDIATE).tried(50), teaching = true))
        assertThat(lesson()).isEqualTo("The numbers it rules out are greyed, and a row all ruled out folds away.")
        compose.onNodeWithTag(GameTags.LESSON_BOX).assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("first-riddle-direction")
    }

    @Test
    fun `crossing out`() {
        draw(RiddleUiState.of(start(Level.BASE).tried(50, 20), crossOut = true, teaching = true), dark = true)
        assertThat(lesson()).isEqualTo("A number crossed out is a note for you, never an attempt.")
        compose.assertAccessible()
        compose.writeScreenshot("first-riddle-cross-dark")
    }

    @Test
    fun `on the keypad, after an attempt missed`() {
        draw(RiddleUiState.of(start(Level.ADVANCED).tried(500), teaching = true))
        assertThat(lesson()).isEqualTo("The numbers still possible stand above the keys, between two bounds.")
        compose.assertAccessible()
        compose.writeScreenshot("first-riddle-range")
    }

    @Test
    fun `over, the rule stands again, quiet`() {
        draw(RiddleUiState.of(start(Level.BASE).tried(50, 31), teaching = true))
        assertThat(lesson()).startsWith("A number from 1 to 100")
        assertThat(live()).isNull()
        compose.onNodeWithTag(GameTags.LESSON_BOX).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian`() {
        draw(RiddleUiState.of(start(Level.ADVANCED), teaching = true))
        assertThat(lesson()).isEqualTo(
            "C’è un numero nascosto da 100 a 999, e gli indizi parlano di lui. " +
                "Provane uno: ogni tentativo sbagliato dice se è più alto o più basso.",
        )
        compose.assertAccessible()
        compose.writeScreenshot("first-riddle-goal-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        draw(RiddleUiState.of(start(Level.BASE).tried(50, 20), teaching = true))
        assertThat(lesson()).isEqualTo(
            "Cada intento fallado trae también una pista. Todas juntas dejan un solo número.",
        )
        compose.assertAccessible()
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size`() {
        draw(RiddleUiState.of(start(Level.INTERMEDIATE), teaching = true))
        compose.walkPage(hasTestTag(GameTags.PAGE), "first-riddle-large-text")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `the keypad at twice the text size`() {
        draw(RiddleUiState.of(start(Level.ADVANCED).tried(500), teaching = true))
        compose.walkPage(hasTestTag(GameTags.PAGE), "first-riddle-keypad-large-text")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `on an open foldable`() {
        draw(RiddleUiState.of(start(Level.BASE).tried(50), teaching = true))
        compose.walkPage(hasTestTag(GameTags.PAGE), "first-riddle-foldable")
    }
}
