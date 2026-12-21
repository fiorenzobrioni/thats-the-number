package com.callbackdev.thatsthenumber.feature.game

import android.app.Application
import android.content.Intent
import android.graphics.Bitmap
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.components.CardTags
import com.callbackdev.thatsthenumber.core.designsystem.share.PictureShape
import com.callbackdev.thatsthenumber.core.designsystem.share.PictureSpec
import com.callbackdev.thatsthenumber.core.designsystem.share.ResultPicture
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.game.riddle.RiddleActions
import com.callbackdev.thatsthenumber.feature.game.riddle.RiddleScreen
import com.callbackdev.thatsthenumber.feature.game.riddle.RiddleUiState
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.tried
import com.callbackdev.thatsthenumber.feature.game.share.pictureSpec
import com.callbackdev.thatsthenumber.feature.game.share.shareText
import com.callbackdev.thatsthenumber.feature.game.target.TargetActions
import com.callbackdev.thatsthenumber.feature.game.target.TargetScreen
import com.callbackdev.thatsthenumber.feature.game.target.TargetUiState
import com.callbackdev.thatsthenumber.feature.game.target.Targets
import com.callbackdev.thatsthenumber.feature.game.target.Targets.intermediateWon
import com.callbackdev.thatsthenumber.feature.game.target.Targets.step
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import java.time.LocalDate

/**
 * The end page of Phase 2 (PLANNING.md §7.5, §7.15, §7.19): a milestone said between the line and
 * the card, "Share the result" for a counted game and never a practice, the number's card under the
 * end card with its note; the share sheet's text handed to the chooser, and the picture drawn and
 * read, never a numeral of the puzzle. The games are the days' own, through the real engine.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class EndPageTest {
    @get:Rule val compose = createComposeRule()

    private val first = LocalDate.of(2026, 12, 18)

    /** #28's Intermediate won in three steps, with the day's Advanced still to play. */
    private fun targetWon(milestones: List<Milestone> = emptyList(), practice: Boolean = false) =
        TargetUiState.of(intermediateWon(), dayToPlay = Level.ADVANCED, milestones = milestones, practice = practice)

    /** #1's base Target, 3, 6, 7, 7 → 55, won: 55 has a note. */
    private fun firstBaseWon() = TargetUiState.of(
        Target.start(Targets.daily(Level.BASE, first)).step(7, Operation.TIMES, 7).step(49, Operation.PLUS, 6),
    )

    private fun draw(state: TargetUiState, dark: Boolean = false) {
        compose.setContent { ThatsTheNumberTheme(darkTheme = dark) { TargetScreen(state, TargetActions()) } }
    }

    @Test
    fun `a milestone reached is said between the line and the card, and the card stands under it`() {
        draw(targetWon(listOf(Milestone.BOTH_IN_A_DAY)))
        compose.onNodeWithTag(GameTags.milestone(Milestone.BOTH_IN_A_DAY.name))
            .assertExists()
            .assertContentDescriptionIs("Milestone: Both in a day. Target and Riddle won on the same day.")
        compose.onNodeWithTag(GameTags.SHARE).performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag(CardTags.CARD).performScrollTo()
        compose.onNodeWithContentDescription("The card of 176").assertExists()
        compose.onNodeWithText("Below 176 they add up to 196: more than 176, so it is abundant.").assertExists()
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "end-target-milestone")
    }

    @Test
    fun `a practice offers no share, and a page with no milestone says none`() {
        draw(targetWon(practice = true))
        compose.onNodeWithTag(GameTags.SHARE).assertDoesNotExist()
        compose.onNodeWithTag(GameTags.milestone(Milestone.BOTH_IN_A_DAY.name)).assertDoesNotExist()
        compose.onNodeWithTag(CardTags.CARD).assertExists()
    }

    @Test
    fun `the card carries the number's note`() {
        draw(firstBaseWon())
        compose.onNodeWithTag(CardTags.NOTE).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("55 is a Fibonacci number and triangular", substring = true).assertExists()
        compose.writeScreenshot("end-target-note")
    }

    @Test
    fun `the share sheet hands the chooser the text, and the picture is shown as it will be sent`() {
        draw(targetWon())
        compose.onNodeWithTag(GameTags.SHARE).performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithTag(GameTags.SHEET).assertExists()
        // The picture is drawn away from the page's thread, and shown once it is.
        compose.waitUntil(10_000) {
            compose.onAllNodes(hasTestTag(GameTags.PICTURE)).fetchSemanticsNodes().isNotEmpty()
        }
        compose.onNodeWithContentDescription("The picture to share: your game, without the number.").assertIsDisplayed()
        compose.writeScreenshot("end-share-sheet")
        compose.onNodeWithTag(GameTags.SHARE_TEXT).performScrollTo().performClick()
        val chooser = shadowOf(ApplicationProvider.getApplicationContext<Application>()).nextStartedActivity
        assertThat(chooser.action).isEqualTo(Intent.ACTION_CHOOSER)
        @Suppress("DEPRECATION")
        val sent = chooser.getParcelableExtra<Intent>(Intent.EXTRA_INTENT)
        assertThat(sent?.getStringExtra(Intent.EXTRA_TEXT))
            .isEqualTo("That’s The Number · Target #28 · Intermediate\nBuilt in 3 steps\n➕ ✖️ ➖")
    }

    @Test
    fun `the pictures say the game's shape and never a numeral of its puzzle`() {
        val target = intermediateWon()
        val riddle = Riddle.start(Riddles.daily(Level.BASE)).tried(50, 20, 31)
        val specs = mutableMapOf<String, PictureSpec>()
        val texts = mutableMapOf<String, String>()
        var context: android.content.Context? = null
        compose.setContent {
            ThatsTheNumberTheme {
                Surface {
                    context = LocalContext.current
                    Capture("target", target, specs, texts)
                    Capture("riddle", riddle, specs, texts)
                }
            }
        }
        compose.waitForIdle()
        val targetSpec = specs.getValue("target")
        assertThat(targetSpec.line).isEqualTo("Target · #28 · Intermediate")
        assertThat(targetSpec.date).isEqualTo("Thursday, 14 January 2027")
        assertThat(targetSpec.shape)
            .isEqualTo(PictureShape.Steps(listOf(Operation.PLUS, Operation.TIMES, Operation.MINUS)))
        assertThat(targetSpec.score).isEqualTo("3 steps")
        val riddleSpec = specs.getValue("riddle")
        assertThat(riddleSpec.score).isEqualTo("3/5")
        assertThat((riddleSpec.shape as PictureShape.Attempts).total).isEqualTo(5)
        // Neither the words nor the text carry a numeral of the puzzle: 6, 10, 25, 176; 50, 20, 31.
        val numerals = Regex("\\d+")
        for (written in targetSpec.texts + texts.getValue("target")) {
            assertThat(numerals.findAll(written).map { it.value }.toList()).containsNoneOf("6", "10", "25", "176")
        }
        for (written in riddleSpec.texts + texts.getValue("riddle")) {
            assertThat(numerals.findAll(written).map { it.value }.toList()).containsNoneOf("50", "20", "31")
        }
        // Drawn at its own size, for a person to look at.
        for ((name, spec) in specs) {
            val bitmap = ResultPicture.draw(checkNotNull(context), spec)
            assertThat(bitmap.width).isEqualTo(ResultPicture.WIDTH)
            assertThat(bitmap.height).isEqualTo(ResultPicture.HEIGHT)
            val dir = File("build/screenshots").apply { mkdirs() }
            File(dir, "picture-$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    @Test
    fun `a Riddle found says its milestone and offers to share it`() {
        val state = RiddleUiState.of(
            Riddle.start(Riddles.daily(Level.BASE)).tried(50, 20, 31),
            milestones = listOf(Milestone.SEVEN_IN_A_ROW, Milestone.NINETY_NUMBERS),
        )
        compose.setContent { ThatsTheNumberTheme { RiddleScreen(state, RiddleActions()) } }
        compose.onNodeWithTag(GameTags.milestone(Milestone.SEVEN_IN_A_ROW.name)).assertExists()
        compose.onNodeWithTag(GameTags.milestone(Milestone.NINETY_NUMBERS.name)).assertExists()
        compose.onNodeWithTag(GameTags.SHARE).performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("The card of 31").assertExists()
        compose.onNodeWithText("A prime: only 1 and itself divide it.").assertExists()
        compose.assertAccessible()
    }

    @Test
    @Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size the end page is whole`() {
        draw(targetWon(listOf(Milestone.WHOLE_DAY)))
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "end-target-large-text")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `on an open foldable`() {
        draw(targetWon(listOf(Milestone.WHOLE_DAY)))
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "end-target-foldable")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, dark`() {
        draw(targetWon(listOf(Milestone.BOTH_IN_A_DAY)), dark = true)
        compose.onNodeWithTag(GameTags.milestone(Milestone.BOTH_IN_A_DAY.name))
            .assertContentDescriptionIs(
                "Traguardo: Tutti e due in un giorno. Bersaglio e Indovinello vinti nello stesso giorno.",
            )
        compose.onNodeWithText("Condividi il risultato").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("La scheda di 176").assertExists()
        compose.walkPage(hasTestTag(GameTags.PAGE), "end-target-it-dark")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        draw(targetWon(listOf(Milestone.SHORTEST_WAY)))
        compose.onNodeWithTag(GameTags.milestone(Milestone.SHORTEST_WAY.name))
            .assertContentDescriptionIs(
                "Hito: El camino más corto. Una Diana avanzada construida por el camino más corto, sin ayuda.",
            )
        compose.onNodeWithText("Compartir el resultado").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("La ficha del 176").assertExists()
    }

    /** The picture's words and the text of [game], as the sheet makes them. */
    @Composable
    private fun Capture(
        name: String,
        game: GameState,
        specs: MutableMap<String, PictureSpec>,
        texts: MutableMap<String, String>,
    ) {
        specs[name] = pictureSpec(game)
        texts[name] = shareText(game)
    }

    private fun androidx.compose.ui.test.SemanticsNodeInteraction.assertContentDescriptionIs(expected: String) =
        assert(hasContentDescription(expected))
}
