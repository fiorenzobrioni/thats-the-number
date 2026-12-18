package com.callbackdev.thatsthenumber.feature.game

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.game.Game
import com.callbackdev.thatsthenumber.core.model.Family
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.Script
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.game.Games.daily
import com.callbackdev.thatsthenumber.feature.game.Games.digits
import com.callbackdev.thatsthenumber.feature.game.Games.digitsOf
import com.callbackdev.thatsthenumber.feature.game.Games.numeral
import com.callbackdev.thatsthenumber.feature.game.Games.page
import com.callbackdev.thatsthenumber.feature.game.Games.played
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The game page drawn from its states (PLANNING.md §7.3, §7.4, §12): each script being played, a
 * row refused, a number found, a number missed; in the three languages, dark, on a small phone, at
 * twice the text size and on an open foldable; each checked for TalkBack's labels and a finger's
 * targets.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class GameScreenTest {
    @get:Rule val compose = createComposeRule()

    private val typed = mutableListOf<Int>()
    private var entered = 0
    private var deleted = 0
    private var back = 0

    private fun draw(state: GameUiState, dark: Boolean = false) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) {
                GameScreen(
                    state = state,
                    onBack = { back++ },
                    onKey = { typed += it },
                    onDelete = { deleted++ },
                    onEnter = { entered++ },
                )
            }
        }
        compose.waitForIdle()
    }

    /** Factors under way: two rows played against 2 · 5 · 7 · 17 · 17, and 7 then 2 typed. */
    private fun factorsUnderWay() = page(
        daily(Script.FACTORS).played(listOf(2, 2, 3, 5, 7), listOf(2, 3, 5, 7, 17)),
        typed = listOf(7, 2),
    )

    /** Digits under way: 3025 played against 3969, and 3000 refused. */
    private fun digitsRefused() = page(daily(Script.DIGITS).played(digits("3025")), refused = digits("3000"))

    /** Numerals under way: DCCLXXX played against DCCXVII, and DCCI typed. */
    private fun numeralsUnderWay() = page(daily(Script.NUMERALS).played(numeral("DCCLXXX")), typed = numeral("DCCI"))

    private fun factorsFound() = page(daily(Script.FACTORS).played(listOf(2, 2, 3, 5, 7), listOf(2, 5, 7, 17, 17)))

    private fun digitsMissed() = page(
        daily(
            Script.DIGITS,
        ).played(*listOf("1024", "1089", "1156", "1225", "1296", "1369").map(::digits).toTypedArray()),
    )

    private fun refusalLine() = compose.onNodeWithTag(GameTags.REFUSAL)

    /** What the refusal's line says, its formulas' unbreaking spaces read as spaces. */
    private fun refusal(): String = refusalLine().fetchSemanticsNode().config[SemanticsProperties.Text]
        .joinToString("") { it.text }
        .replace('\u00A0', ' ')

    @Test
    fun `Factors being played reads row by row, and its keys type`() {
        draw(factorsUnderWay())
        compose.onNodeWithContentDescription("Factors · #1").assertIsDisplayed()
        // The capitals are drawn: TalkBack gets the words.
        compose.onAllNodesWithText("FACTORS · #1").assertCountEquals(0)
        compose.onNodeWithText("Five primes. A number below 100,000.").assertIsDisplayed()
        compose.onNodeWithContentDescription(
            "2, right place. 2, not in the number. 3, not in the number. 5, elsewhere. 7, elsewhere. 420.",
        ).assertIsDisplayed()
        compose.onNodeWithContentDescription(
            "2, right place. 3, not in the number. 5, elsewhere. 7, elsewhere. 17, right place. 3,570.",
        ).assertIsDisplayed()
        // The row being typed, kept ascending, and its product so far.
        compose.onNodeWithContentDescription("Row 3 of 6, typing: 2. 7. 14.").assertIsDisplayed()
        // The key of the marks, in words.
        for (words in listOf("right place", "elsewhere", "not in the number")) {
            compose.onNodeWithText(words).assertIsDisplayed()
        }
        // Nothing is refused in Factors: no line keeps room above the keys.
        refusalLine().assertDoesNotExist()
        compose.assertAccessible()
        compose.writeScreenshot("game-factors")

        // Each key says its symbol's best mark.
        compose.onNodeWithContentDescription("2, right place").assertIsDisplayed()
        compose.onNodeWithContentDescription("3, not in the number").assertIsDisplayed()
        compose.onNodeWithContentDescription("5, elsewhere").assertIsDisplayed()
        compose.onNodeWithContentDescription("17, right place").assertIsDisplayed()
        compose.onNodeWithContentDescription("11").performClick()
        compose.onNodeWithContentDescription("23").performClick()
        assertThat(typed).containsExactly(11, 23).inOrder()

        // Enter waits for a full row; Delete has something to take.
        compose.onNodeWithContentDescription("Enter").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Delete").assertIsEnabled().performClick()
        assertThat(deleted).isEqualTo(1)
        assertThat(entered).isEqualTo(0)
        compose.onNodeWithContentDescription("Back").performClick()
        assertThat(back).isEqualTo(1)
    }

    @Test
    fun `a row is read as the plan writes it`() {
        // PLANNING.md §7.7's own row, against 2 · 3 · 3 · 7 · 11.
        val setup = GameSetup(Script.FACTORS, GameMode.DAILY, Games.FIRST, 1, hidden = 1386, tiles = 5, attempts = 6)
        draw(page(Game.start(setup).played(listOf(2, 2, 3, 5, 7))))
        compose.onNodeWithContentDescription(
            "2, right place. 2, not in the number. 3, right place. 5, not in the number. 7, elsewhere. 420.",
        ).assertIsDisplayed()
    }

    @Test
    fun `a full row can be entered, and takes no more keys`() {
        draw(page(daily(Script.FACTORS), typed = listOf(2, 3, 5, 7, 11)))
        compose.onNodeWithContentDescription("Row 1 of 6, typing: 2. 3. 5. 7. 11. 2,310.").assertIsDisplayed()
        compose.onNodeWithContentDescription("13").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Enter").assertIsEnabled().performClick()
        assertThat(entered).isEqualTo(1)
        compose.assertAccessible()
    }

    @Test
    fun `a game not yet played has nothing to enter or delete`() {
        draw(page(daily(Script.DIGITS)))
        compose.onNodeWithText("A square").assertIsDisplayed()
        compose.onNodeWithContentDescription("Enter").assertIsNotEnabled()
        compose.onNodeWithContentDescription("Delete").assertIsNotEnabled()
        // A 0 would start the number: quiet until another digit is there.
        compose.onNodeWithContentDescription("0").assertIsNotEnabled()
        compose.onNodeWithContentDescription("1").assertIsEnabled()
        // The line is there before it has anything to say, so the grid does not move when it does.
        assertThat(refusal()).isEqualTo("")
        compose.assertAccessible()
        compose.writeScreenshot("game-digits-start")
    }

    @Test
    fun `Digits says why a row is refused, with the nearest of the family`() {
        draw(digitsRefused())
        compose.onNodeWithContentDescription("Digits · #1").assertIsDisplayed()
        // The row is the number: no value beside it, and none read after it.
        compose.onNodeWithContentDescription(
            "3, right place. 0, not in the number. 2, not in the number. 5, not in the number.",
        ).assertIsDisplayed()
        compose.onNodeWithContentDescription("Row 2 of 6, typing: 3. 0. 0. 0.").assertIsDisplayed()
        assertThat(refusal()).isEqualTo("3,000 is not a square. The nearest: 2,916 = 54² and 3,025 = 55².")
        compose.assertAccessible()
        compose.writeScreenshot("game-digits-refused")
    }

    @Test
    fun `at an end of a family the refusal names one neighbour`() {
        draw(page(daily(Script.DIGITS), refused = digits("1000")))
        assertThat(refusal()).isEqualTo("1,000 is not a square. The nearest: 1,024 = 32².")
    }

    @Test
    fun `each family says what is hidden and why a row is not its own`() {
        draw(page(digitsOf(Family.MULTIPLES_OF_13), refused = digits("8000")))
        compose.onNodeWithText("A multiple of 13").assertIsDisplayed()
        assertThat(
            refusal(),
        ).isEqualTo("8,000 is not a multiple of 13. The nearest: 7,995 = 13 × 615 and 8,008 = 13 × 616.")
    }

    @Test
    fun `a triangular number is written as its sum`() {
        draw(page(digitsOf(Family.TRIANGULAR), refused = digits("3000")))
        compose.onNodeWithText("A triangular number").assertIsDisplayed()
        assertThat(
            refusal(),
        ).isEqualTo("3,000 is not a triangular number. The nearest: 2,926 = 1 + 2 + … + 76 and 3,003 = 1 + 2 + … + 77.")
        compose.writeScreenshot("game-digits-triangular")
    }

    @Test
    fun `a prime is written alone`() {
        draw(page(digitsOf(Family.PRIMES), refused = digits("2000")))
        compose.onNodeWithText("A prime").assertIsDisplayed()
        assertThat(refusal()).isEqualTo("2,000 is not a prime. The nearest: 1,999 and 2,003.")
    }

    @Test
    fun `Numerals reads the row beside it`() {
        draw(numeralsUnderWay())
        compose.onNodeWithContentDescription("Numerals · #1").assertIsDisplayed()
        compose.onNodeWithText("A numeral of 7 letters").assertIsDisplayed()
        compose.onNodeWithContentDescription(
            "D, right place. C, right place. C, right place. L, not in the number. " +
                "X, elsewhere. X, not in the number. X, not in the number. 780.",
        ).assertIsDisplayed()
        compose.onNodeWithContentDescription("Row 2 of 4, typing: D. C. C. I. 701.").assertIsDisplayed()
        compose.onNodeWithContentDescription("X, elsewhere").assertIsDisplayed()
        compose.onNodeWithContentDescription("M").performClick()
        assertThat(typed).containsExactly(6)
        compose.assertAccessible()
        compose.writeScreenshot("game-numerals")
    }

    @Test
    fun `Numerals says how a numeral is written, and where numerals stop`() {
        draw(page(daily(Script.NUMERALS), refused = numeral("DCCIIII")))
        assertThat(refusal()).isEqualTo("DCCIIII is written DCCIV.")
        compose.writeScreenshot("game-numerals-refused")
    }

    @Test
    fun `a row above the largest numeral is told where numerals stop`() {
        draw(page(daily(Script.NUMERALS), refused = numeral("MMMMCXI")))
        assertThat(refusal()).isEqualTo("Numerals stop here at MMMCMXCIX, 3,999.")
    }

    @Test
    fun `a number found is said, large, in its three scripts`() {
        draw(factorsFound())
        compose.onNodeWithText("That’s the number.").assertIsDisplayed()
        compose.onNodeWithTag(GameTags.END_NUMBER).performScrollTo().assertTextEquals("20,230")
        compose.onNodeWithContentDescription("Factors: 2, 5, 7, 17, 17").assertExists()
        compose.onNodeWithContentDescription("Digits: 2, 0, 2, 3, 0").assertExists()
        // No numeral: they stop at 3999.
        compose.onAllNodesWithText("NUMERALS").assertCountEquals(0)
        compose.onNodeWithText("Found in 2 attempts").assertExists()
        // The rows played stay; the keyboard has gone, and the rows not played with it.
        compose.onNodeWithContentDescription(
            "2, right place. 5, right place. 7, right place. 17, right place. 17, right place. 20,230.",
        ).assertExists()
        compose.onNodeWithTag(GameTags.KEYBOARD).assertDoesNotExist()
        compose.onNodeWithTag(GameTags.MARKS_KEY).assertDoesNotExist()
        compose.assertAccessible()
        compose.writeScreenshot("game-found")
    }

    @Test
    fun `a number found at the first attempt, with its numeral`() {
        draw(page(daily(Script.NUMERALS).played(numeral("DCCXVII"))))
        compose.onNodeWithTag(GameTags.END_NUMBER).assertTextEquals("717")
        compose.onNodeWithContentDescription("Factors: 3, 239").assertExists()
        compose.onNodeWithContentDescription("Numerals: D, C, C, X, V, I, I").assertExists()
        compose.onNodeWithText("Found in one attempt").assertExists()
        compose.writeScreenshot("game-found-numerals")
    }

    @Test
    fun `a number missed is told what it was`() {
        draw(digitsMissed())
        compose.onNodeWithText("It was 3,969.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag(GameTags.END_NUMBER).assertTextEquals("3,969")
        compose.onNodeWithContentDescription("Factors: 3, 3, 3, 3, 7, 7").assertExists()
        compose.onNodeWithContentDescription("Numerals: M, M, M, C, M, L, X, I, X").assertExists()
        compose.onNodeWithText("All 6 attempts used").assertExists()
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "game-missed")
    }

    @Test
    fun `dark`() {
        draw(factorsUnderWay(), dark = true)
        compose.assertAccessible()
        compose.writeScreenshot("game-factors-dark")
    }

    @Test
    fun `found, dark`() {
        draw(factorsFound(), dark = true)
        compose.writeScreenshot("game-found-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian`() {
        draw(digitsRefused())
        compose.onNodeWithContentDescription("Cifre · #1").assertIsDisplayed()
        compose.onNodeWithText("Un quadrato").assertIsDisplayed()
        compose.onNodeWithContentDescription(
            "3, al posto giusto. 0, non nel numero. 2, non nel numero. 5, non nel numero.",
        ).assertIsDisplayed()
        assertThat(refusal()).isEqualTo("3.000 non è un quadrato. I più vicini: 2.916 = 54² e 3.025 = 55².")
        compose.onNodeWithContentDescription("3, al posto giusto").assertIsDisplayed()
        compose.onNodeWithContentDescription("Invio").assertIsDisplayed()
        compose.onNodeWithContentDescription("Cancella").assertIsDisplayed()
        compose.onNodeWithContentDescription("Indietro").assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("game-digits-it")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, Factors, Numerals and the end`() {
        draw(factorsFound())
        compose.onNodeWithText("Ecco il numero.").assertIsDisplayed()
        compose.onNodeWithTag(GameTags.END_NUMBER).performScrollTo().assertTextEquals("20.230")
        compose.onNodeWithContentDescription("Fattori: 2, 5, 7, 17, 17").assertExists()
        compose.onNodeWithContentDescription("Cifre: 2, 0, 2, 3, 0").assertExists()
        compose.onNodeWithText("Trovato in 2 tentativi").assertExists()
        compose.writeScreenshot("game-found-it")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, what is hidden and what is refused`() {
        draw(page(daily(Script.NUMERALS), refused = numeral("DCCIIII")))
        compose.onNodeWithContentDescription("Romani · #1").assertIsDisplayed()
        compose.onNodeWithText("Un numero romano di 7 lettere").assertIsDisplayed()
        assertThat(refusal()).isEqualTo("DCCIIII si scrive DCCIV.")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        draw(factorsUnderWay())
        compose.onNodeWithContentDescription("Factores · #1").assertIsDisplayed()
        compose.onNodeWithText("Cinco primos. Un número por debajo de 100.000.").assertIsDisplayed()
        compose.onNodeWithContentDescription(
            "2, en su sitio. 2, no está en el número. 3, no está en el número. 5, en otro sitio. 7, en otro sitio. 420.",
        ).assertIsDisplayed()
        compose.onNodeWithContentDescription("5, en otro sitio").assertIsDisplayed()
        compose.onNodeWithContentDescription("Enviar").assertIsDisplayed()
        compose.onNodeWithContentDescription("Borrar").assertIsDisplayed()
        compose.onNodeWithContentDescription("Atrás").assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("game-factors-es")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, a number missed`() {
        draw(
            page(
                daily(
                    Script.NUMERALS,
                ).played(*listOf("DCCLXXX", "DCCXXII", "DCCXIII", "DCCCXII").map(::numeral).toTypedArray()),
            ),
        )
        compose.onNodeWithText("Era 717.").assertIsDisplayed()
        compose.onNodeWithContentDescription("Romanos: D, C, C, X, V, I, I").assertExists()
        compose.onNodeWithText("Se acabaron los 4 intentos").assertExists()
        compose.writeScreenshot("game-missed-es")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, a prime refused`() {
        draw(page(digitsOf(Family.PRIMES), refused = digits("2180")))
        compose.onNodeWithText("Un número primo").assertIsDisplayed()
        compose.onNodeWithTag(GameTags.REFUSAL).assertIsDisplayed()
        compose.writeScreenshot("game-digits-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w320dp-h568dp-xhdpi")
    fun `a seven-letter numeral's row is whole on a 320dp phone`() {
        draw(page(daily(Script.NUMERALS).played(numeral("DCCLXXX")), typed = numeral("DCCXVII")))
        compose.onNodeWithContentDescription("Row 2 of 4, typing: D. C. C. X. V. I. I. 717.").assertIsDisplayed()
        // The row with its value is no wider than the page: nothing is pushed past its end.
        val page = compose.onRoot().fetchSemanticsNode().size.width
        val grid = compose.onNodeWithTag(GameTags.GRID).fetchSemanticsNode().boundsInRoot
        assertThat(grid.left).isAtLeast(0f)
        assertThat(grid.right).isAtMost(page.toFloat())
        compose.assertAccessible()
        compose.writeScreenshot("game-numerals-320")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `on a small phone at twice the text size`() {
        draw(digitsRefused())
        // The page scrolls here, and the refusal is still in sight above the keys.
        refusalLine().assertIsDisplayed()
        compose.walkPage(hasTestTag(GameTags.PAGE), "game-large-text")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `a number found, at twice the text size`() {
        draw(factorsFound())
        compose.walkPage(hasTestTag(GameTags.PAGE), "game-found-large-text")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi")
    fun `Factors on a small phone`() {
        draw(factorsUnderWay())
        compose.assertAccessible()
        compose.writeScreenshot("game-factors-small")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `on an open foldable`() {
        draw(numeralsUnderWay())
        compose.walkPage(hasTestTag(GameTags.PAGE), "game-foldable")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `a number found, on an open foldable`() {
        draw(factorsFound())
        compose.walkPage(hasTestTag(GameTags.PAGE), "game-found-foldable")
    }
}
