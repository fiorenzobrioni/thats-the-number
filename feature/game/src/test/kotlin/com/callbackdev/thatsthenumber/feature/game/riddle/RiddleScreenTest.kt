package com.callbackdev.thatsthenumber.feature.game.riddle

import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.pressKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.game.GameTags
import com.callbackdev.thatsthenumber.feature.game.Said
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.free
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.start
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.tried
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The Riddle's page drawn from its states (PLANNING.md §7.4, §7.5, §7.8, §7.9): the day's game at
 * the three levels, attempts missed, a refusal, numbers crossed out, the keypad and a hardware
 * keyboard, a number found and missed, a free game asked about and left, a practice; in the three
 * languages, dark, on a 320dp phone, a board of 200 at twice the text size and on an open
 * foldable; each checked for TalkBack's labels and a finger's targets.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class RiddleScreenTest {
    @get:Rule val compose = createComposeRule()

    private val touched = mutableListOf<String>()

    private val actions = RiddleActions(
        onBack = { touched += "back" },
        onNumber = { touched += "number $it" },
        onCrossOut = { touched += "cross out" },
        onDigit = { touched += "digit $it" },
        onDelete = { touched += "delete" },
        onTry = { touched += "try" },
        onLevel = { touched += "level $it" },
        onLeave = { touched += "leave" },
        onKeep = { touched += "keep" },
        onPractice = { touched += "practice" },
        onAnother = { touched += "another" },
    )

    private fun draw(state: RiddleUiState, dark: Boolean = false) {
        compose.setContent { ThatsTheNumberTheme(darkTheme = dark) { RiddleScreen(state, actions) } }
    }

    /** The day's Base after 50 and 20: two misses, the rows out of the bounds folded. */
    private fun baseUnderWay(): RiddleUiState = RiddleUiState.of(start(Level.BASE).tried(50, 20), crossed = setOf(24))

    private fun baseWon(dayToPlay: Level? = Level.INTERMEDIATE, practice: Boolean = false) =
        RiddleUiState.of(start(Level.BASE).tried(50, 20, 31), dayToPlay = dayToPlay, practice = practice)

    private fun baseLost() =
        RiddleUiState.of(start(Level.BASE).tried(50, 20, 40, 25, 35), dayToPlay = Level.INTERMEDIATE)

    /** The day's Advanced after 550 and 950, three digits typed. */
    private fun advancedUnderWay(typed: String = "93"): RiddleUiState =
        RiddleUiState.of(start(Level.ADVANCED).tried(550, 950), typed = typed)

    @Test
    fun `the day's Base, as it opens`() {
        draw(RiddleUiState.of(start(Level.BASE)))
        compose.onNodeWithContentDescription("Riddle · #28").assertIsDisplayed()
        compose.onNodeWithText(
            "A number from 1 to 100, in 5 attempts. Each attempt missed says higher or lower, and brings a new clue.",
        ).assertIsDisplayed()
        compose.onNodeWithContentDescription("Clue 1: It is odd.").assertIsDisplayed()
        compose.onNodeWithContentDescription("Clue 2: It is less than 40.").assertIsDisplayed()
        compose.onNodeWithContentDescription("At the next attempt missed.").assertIsDisplayed()
        compose.onNodeWithText("5 of 5 left").assertIsDisplayed()
        compose.onNodeWithContentDescription("No attempt yet").assertIsDisplayed()
        compose.onNodeWithContentDescription("1").assertExists()
        compose.onNodeWithContentDescription("100").assertExists()
        compose.onNodeWithTag(GameTags.CROSS_OUT).performScrollTo().assertIsOff()
        compose.onNodeWithTag(GameTags.KEYPAD).assertDoesNotExist()
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-base")
    }

    @Test
    fun `attempts missed are read with what they told`() {
        draw(baseUnderWay())
        compose.onNodeWithContentDescription("50: the number is lower. 20: the number is higher.").assertIsDisplayed()
        compose.onNodeWithText("3 of 5 left").assertIsDisplayed()
        compose.onNodeWithContentDescription("Clue 4: It is not a multiple of 5.").assertIsDisplayed()
        compose.onNodeWithContentDescription("50, the number is lower").assertIsDisplayed()
        compose.onNodeWithContentDescription("24, crossed out").assertIsDisplayed()
        // The rows ruled out whole are folded away: 1 to 20 and 51 to 100.
        compose.onNodeWithTag(GameTags.cell(20)).assertDoesNotExist()
        compose.onNodeWithTag(GameTags.cell(51)).assertDoesNotExist()
        compose.onNodeWithContentDescription("41, ruled out").assertDoesNotExist()
        compose.onNodeWithContentDescription("49").assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("riddle-base-under-way")
    }

    @Test
    fun `every touch is asked of the model`() {
        draw(baseUnderWay())
        compose.onNodeWithTag(GameTags.cell(33)).performClick()
        compose.onNodeWithTag(GameTags.cell(50)).performClick()
        compose.onNodeWithTag(GameTags.CROSS_OUT).performScrollTo().performClick()
        compose.onNodeWithText("Advanced").performClick()
        compose.onNodeWithTag(GameTags.BACK).performClick()
        assertThat(touched).containsExactly("number 33", "number 50", "cross out", "level ADVANCED", "back").inOrder()
    }

    @Test
    fun `a refusal says why on the line`() {
        val game = start(Level.BASE).tried(50, 20)
        draw(RiddleUiState.of(game, said = Said(RiddleLine.Below(50), 1, listOf(70))))
        compose.onNodeWithTag(GameTags.LINE).assertTextEquals("You know it is below 50.")
        compose.writeScreenshot("riddle-refused")
    }

    @Test
    fun `cross out on`() {
        draw(RiddleUiState.of(start(Level.BASE).tried(50), crossOut = true, crossed = setOf(7, 8, 9, 13)))
        compose.onNodeWithTag(GameTags.CROSS_OUT).performScrollTo().assertIsOn()
        compose.onNodeWithContentDescription("13, crossed out").assertExists()
        compose.assertAccessible()
        compose.writeScreenshot("riddle-cross-out")
    }

    @Test
    fun `the day's Intermediate`() {
        draw(RiddleUiState.of(start(Level.INTERMEDIATE).tried(100)))
        compose.onNodeWithContentDescription("100: the number is lower.").assertIsDisplayed()
        compose.onNodeWithContentDescription("Clue 2: It has 2 digits.").assertIsDisplayed()
        compose.onNodeWithTag(GameTags.cell(101)).assertDoesNotExist()
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-intermediate")
    }

    @Test
    fun `the keypad types the advanced level's number`() {
        draw(advancedUnderWay())
        compose.onNodeWithTag(GameTags.BETWEEN).assertTextEquals("Between 551 and 949")
        compose.onNodeWithContentDescription("Typed: 93").assertIsDisplayed()
        compose.onNodeWithTag(GameTags.TRY).assertIsNotEnabled()
        compose.onNodeWithTag(GameTags.DELETE).assertIsEnabled()
        compose.onNodeWithTag(GameTags.digit(0)).assertIsEnabled()
        compose.onNodeWithTag(GameTags.BOARD).assertDoesNotExist()
        compose.onNodeWithTag(GameTags.CROSS_OUT).assertDoesNotExist()
        compose.onNodeWithTag(GameTags.digit(4)).performClick()
        compose.onNodeWithTag(GameTags.DELETE).performClick()
        compose.onNodeWithTag(GameTags.TRY).performClick()
        // Try is quiet until three digits are typed: it takes no touch.
        assertThat(touched).containsExactly("digit 4", "delete").inOrder()
        compose.assertAccessible()
        compose.writeScreenshot("riddle-advanced")
    }

    @Test
    fun `three digits typed, Try is there, the digits quiet`() {
        draw(advancedUnderWay(typed = "924"))
        compose.onNodeWithTag(GameTags.TRY).assertIsEnabled()
        compose.onNodeWithTag(GameTags.digit(5)).assertIsNotEnabled()
        compose.onNodeWithTag(GameTags.TRY).performClick()
        assertThat(touched).containsExactly("try")
    }

    @Test
    fun `nothing typed, 0 is quiet`() {
        draw(RiddleUiState.of(start(Level.ADVANCED)))
        compose.onNodeWithContentDescription("Nothing typed").assertIsDisplayed()
        compose.onNodeWithTag(GameTags.digit(0)).assertIsNotEnabled()
        compose.onNodeWithTag(GameTags.DELETE).assertIsNotEnabled()
        compose.onNodeWithTag(GameTags.BETWEEN).assertTextEquals("Between 100 and 999")
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-advanced-opening")
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `a hardware keyboard types the digits, Backspace and Enter`() {
        draw(advancedUnderWay(typed = ""))
        compose.waitForIdle()
        compose.onRoot().performKeyInput {
            pressKey(Key.Nine)
            pressKey(Key.NumPad2)
            pressKey(Key.Backspace)
            pressKey(Key.Enter)
            pressKey(Key.A)
        }
        assertThat(touched).containsExactly("digit 9", "digit 2", "delete", "try").inOrder()
    }

    @Test
    fun `a number found, with the day's next level`() {
        draw(baseWon())
        compose.onNodeWithText("That’s the number.").assertIsDisplayed()
        compose.onNodeWithTag(GameTags.END_NUMBER).performScrollTo().assertTextEquals("31")
        // A prime: no line of factors under it.
        compose.onNodeWithText("31").assertExists()
        compose.onNodeWithText("Found in 3 attempts, with 4 clues.").performScrollTo().assertIsDisplayed()
        // Every clue is shown, and nothing more to come.
        compose.onNodeWithContentDescription("Clue 6: It ends in 1.").assertExists()
        compose.onNodeWithTag(GameTags.NEXT_CLUE).assertDoesNotExist()
        compose.onNodeWithTag(GameTags.BOARD).assertDoesNotExist()
        compose.onNodeWithText("Play Intermediate").performScrollTo().performClick()
        compose.onNodeWithText("Play it again, as practice").performScrollTo().performClick()
        assertThat(touched).containsExactly("level INTERMEDIATE", "practice").inOrder()
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-found")
    }

    @Test
    fun `found at once, a prime`() {
        draw(RiddleUiState.of(Riddle.start(free(Level.INTERMEDIATE)).tried(43)))
        compose.onNodeWithText("Found in one attempt, with one clue.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithContentDescription("Riddle · Intermediate").assertIsDisplayed()
        compose.onNodeWithText("Another one").performScrollTo().assertIsDisplayed()
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-found-prime")
    }

    @Test
    fun `missed, every clue shown`() {
        draw(baseLost())
        compose.onNodeWithText("It was 31.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("All the clues together led only there.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Play Intermediate").performScrollTo().assertIsDisplayed()
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-lost")
    }

    @Test
    fun `the keypad's game found`() {
        draw(RiddleUiState.of(start(Level.ADVANCED).tried(550, 950, 924), dayToPlay = null))
        compose.onNodeWithTag(GameTags.KEYPAD).assertDoesNotExist()
        compose.onNodeWithText("Found in 3 attempts, with 3 clues.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag(GameTags.NEXT_LEVEL).assertDoesNotExist()
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-advanced-found")
    }

    @Test
    fun `a practice says so on its line and its card`() {
        draw(baseWon(practice = true))
        compose.onNodeWithContentDescription("Riddle · #28 · practice").assertIsDisplayed()
        compose.onNodeWithText("Practice: the day keeps its first result.").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `a free game asks whether to leave it, in the board's place`() {
        draw(RiddleUiState.of(Riddle.start(free(Level.BASE)).tried(50), asking = true))
        compose.onNodeWithText("Leave this one?").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag(GameTags.BOARD).assertDoesNotExist()
        compose.onNodeWithText("Keep playing").performScrollTo().performClick()
        compose.onNodeWithText("Leave it").performScrollTo().performClick()
        assertThat(touched).containsExactly("keep", "leave").inOrder()
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-free-asked")
    }

    @Test
    fun `a free game left says so`() {
        draw(RiddleUiState.of(Riddle.leave(Riddle.start(free(Level.ADVANCED)).tried(500))))
        compose.onNodeWithText("Left").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Another one").performScrollTo().performClick()
        assertThat(touched).containsExactly("another")
        compose.writeScreenshot("riddle-free-left")
    }

    @Test
    fun `dark`() {
        draw(baseUnderWay(), dark = true)
        compose.writeScreenshot("riddle-base-under-way-dark")
    }

    @Test
    fun `the keypad, dark`() {
        draw(advancedUnderWay(), dark = true)
        compose.writeScreenshot("riddle-advanced-dark")
    }

    @Test
    fun `found, dark`() {
        draw(baseWon(), dark = true)
        compose.writeScreenshot("riddle-found-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian`() {
        draw(baseUnderWay())
        compose.onNodeWithContentDescription("Indovinello · #28").assertIsDisplayed()
        compose.onNodeWithContentDescription("Indizio 3: Non è un multiplo di 3.").assertIsDisplayed()
        compose.onNodeWithText("Ne restano 3 su 5").assertIsDisplayed()
        compose.onNodeWithContentDescription("50, il numero è più basso").assertIsDisplayed()
        compose.onNodeWithContentDescription("24, escluso da te").assertIsDisplayed()
        compose.onNodeWithText("Escludi").performScrollTo().assertIsDisplayed()
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-base-it")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, the keypad and the end`() {
        draw(advancedUnderWay())
        compose.onNodeWithTag(GameTags.BETWEEN).assertTextEquals("Tra 551 e 949")
        compose.writeScreenshot("riddle-advanced-it")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, found and missed`() {
        draw(baseWon())
        compose.onNodeWithText("Trovato in 3 tentativi, con 4 indizi.").performScrollTo().assertIsDisplayed()
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-found-it")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, missed`() {
        draw(baseLost())
        compose.onNodeWithText("Era 31.").performScrollTo().assertIsDisplayed()
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-lost-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        draw(baseUnderWay())
        compose.onNodeWithContentDescription("Adivinanza · #28").assertIsDisplayed()
        compose.onNodeWithContentDescription("Pista 3: No es múltiplo de 3.").assertIsDisplayed()
        compose.onNodeWithText("Quedan 3 de 5").assertIsDisplayed()
        compose.onNodeWithText("Tachar").performScrollTo().assertIsDisplayed()
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-base-es")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, the keypad`() {
        draw(advancedUnderWay())
        compose.onNodeWithTag(GameTags.BETWEEN).assertTextEquals("Entre 551 y 949")
        compose.writeScreenshot("riddle-advanced-es")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, found`() {
        draw(baseWon())
        compose.onNodeWithText("Encontrado en 3 intentos, con 4 pistas.").performScrollTo().assertIsDisplayed()
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-found-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w320dp-h568dp-xhdpi")
    fun `ten cells across are whole on a 320dp phone`() {
        draw(RiddleUiState.of(start(Level.INTERMEDIATE)))
        val width = compose.onRoot().fetchSemanticsNode().boundsInRoot.width
        val row = (191..200).map { compose.onNodeWithTag(GameTags.cell(it)).fetchSemanticsNode().boundsInRoot }
        row.forEach {
            assertThat(it.left).isAtLeast(0f)
            assertThat(it.right).isAtMost(width)
        }
        for (a in row.indices) {
            for (b in a + 1 until row.size) assertThat(row[a].overlaps(row[b])).isFalse()
        }
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-intermediate-320")
    }

    @Test
    @Config(qualifiers = "en-rGB-w320dp-h568dp-xhdpi")
    fun `the keypad on a 320dp phone`() {
        draw(advancedUnderWay())
        compose.assertAccessible()
        compose.writeScreenshot("riddle-advanced-320")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `a board of 200 at twice the text size`() {
        draw(RiddleUiState.of(start(Level.INTERMEDIATE)))
        // A cell's figures are sized by the cell: three digits still stand in it.
        val cell = compose.onNodeWithTag(GameTags.cell(200)).fetchSemanticsNode()
        assertThat(cell.config[SemanticsProperties.ContentDescription]).containsExactly("200")
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-intermediate-large-text")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `the keypad at twice the text size`() {
        draw(advancedUnderWay())
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-advanced-large-text")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `found, at twice the text size`() {
        draw(baseWon())
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-found-large-text")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `on an open foldable`() {
        draw(baseUnderWay())
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-foldable")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `the keypad on an open foldable`() {
        draw(advancedUnderWay())
        compose.walkPage(hasTestTag(GameTags.PAGE), "riddle-advanced-foldable")
    }
}
