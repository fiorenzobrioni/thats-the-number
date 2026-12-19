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
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Game
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.Family
import com.callbackdev.thatsthenumber.core.model.scripts.GameSetup
import com.callbackdev.thatsthenumber.core.model.scripts.GameState
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.game.Games.daily
import com.callbackdev.thatsthenumber.feature.game.Games.digits
import com.callbackdev.thatsthenumber.feature.game.Games.digitsOf
import com.callbackdev.thatsthenumber.feature.game.Games.free
import com.callbackdev.thatsthenumber.feature.game.Games.hardDaily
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
 * The game page drawn from its states (PLANNING.md §7.3, §7.4, §7.14, §12): each script being
 * played, a row refused, a number found, a number missed; the levels, Hard, a free number asked
 * about and left, a practice, what comes next; in the three languages, dark, on a small phone, at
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
    private var left = 0
    private var kept = 0
    private var nexts = 0

    private fun draw(state: GameUiState, dark: Boolean = false) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) {
                GameScreen(
                    state = state,
                    onBack = { back++ },
                    onKey = { typed += it },
                    onDelete = { deleted++ },
                    onEnter = { entered++ },
                    onLeave = { left++ },
                    onKeep = { kept++ },
                    onNext = { nexts++ },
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

    // Phase 2's page (PLANNING.md §7.14). The free numbers are their levels' own: 210 = 2 · 3 · 5 · 7,
    // 30 030 = 2 · 3 · 5 · 7 · 11 · 13, 188 = CLXXXVIII.

    private val factorsBase = free(Script.FACTORS, Level.BASE, 210, 4)
    private val factorsAdvanced = free(Script.FACTORS, Level.ADVANCED, 30_030, 6)
    private val numeralsAdvanced = free(Script.NUMERALS, Level.ADVANCED, 188, 9)

    /** The advanced level of Factors under way: two rows played, 47 · 47 typed. */
    private fun factorsAdvancedUnderWay() = page(
        factorsAdvanced.played(listOf(2, 2, 3, 3, 5, 7), listOf(2, 3, 5, 7, 11, 17)),
        typed = listOf(47, 47),
    )

    /** Nine letters under way: CCLXXXVII played against CLXXXVIII, and CLXXXVIII typed. */
    private fun numeralsAdvancedUnderWay() = page(
        numeralsAdvanced.played(numeral("CCLXXXVII")),
        typed = numeral("CLXXXVIII"),
    )

    /** A free number of Factors with a row, its page asking whether to leave it. */
    private fun asking(): GameUiState =
        GameUiState.of(factorsBase.played(listOf(2, 3, 5, 11)), listOf(7), null, asking = true)

    private fun leftAfterOne(): GameUiState = page(Game.leave(factorsBase.played(listOf(2, 3, 5, 11))))

    private fun practiceFound(): GameUiState = GameUiState.of(
        daily(Script.NUMERALS).played(numeral("DCCLXXX"), numeral("DCCXVII")),
        emptyList(),
        null,
        practice = true,
    )

    /**
     * A tile's side in dp, from the grid's height: its rows and their gaps (its padding is outside
     * the node). A row is as tall as its tiles wherever they are taller than its value's line.
     */
    private fun tileSide(state: GameUiState): Float {
        val grid = compose.onNodeWithTag(GameTags.GRID).fetchSemanticsNode().size.height
        val density = compose.onRoot().fetchSemanticsNode().layoutInfo.density.density
        return (grid / density - 6f * (state.attempts - 1)) / state.attempts
    }

    /** The grid is no wider than the page: a row with its value is whole. */
    private fun assertGridWhole() {
        val page = compose.onRoot().fetchSemanticsNode().size.width
        val grid = compose.onNodeWithTag(GameTags.GRID).fetchSemanticsNode().boundsInRoot
        assertThat(grid.left).isAtLeast(0f)
        assertThat(grid.right).isAtMost(page.toFloat())
    }

    @Test
    fun `Factors at the base level has one row of keys`() {
        val state = page(factorsBase.played(listOf(2, 3, 5, 11)), typed = listOf(7))
        draw(state)
        compose.onNodeWithContentDescription("Factors · Base").assertIsDisplayed()
        compose.onNodeWithText("Four primes.").assertIsDisplayed()
        compose.onNodeWithContentDescription("Row 2 of 6, typing: 7. 7.").assertIsDisplayed()
        compose.onNodeWithContentDescription("11, not in the number").assertIsDisplayed()
        compose.onNodeWithContentDescription("7").assertIsDisplayed()
        compose.onNodeWithContentDescription("13").assertDoesNotExist()
        refusalLine().assertDoesNotExist()
        compose.assertAccessible()
        compose.writeScreenshot("free-factors-base")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi")
    fun `Factors at the advanced level on a 360dp phone`() {
        val state = factorsAdvancedUnderWay()
        draw(state)
        compose.onNodeWithContentDescription("Factors · Advanced").assertIsDisplayed()
        compose.onNodeWithText("Six primes. A number below 100,000.").assertIsDisplayed()
        assertGridWhole()
        val side = tileSide(state)
        // PLANNING.md §7.14 estimated 39dp.
        println("Factors, advanced level, 360dp: a tile is $side dp")
        assertThat(side).isAtLeast(38f)
        compose.assertAccessible()
        compose.writeScreenshot("free-factors-advanced-360")
    }

    @Test
    @Config(qualifiers = "en-rGB-w320dp-h568dp-xhdpi")
    fun `a row of Factors' advanced level is whole on a 320dp phone`() {
        val state = factorsAdvancedUnderWay()
        draw(state)
        compose.onNodeWithContentDescription("Row 3 of 8, typing: 47. 47. 2,209.").assertExists()
        assertGridWhole()
        val side = tileSide(state)
        // PLANNING.md §7.14 estimated 33dp.
        println("Factors, advanced level, 320dp: a tile is $side dp")
        assertThat(side).isAtLeast(32f)
        // A prime that would carry the row past 100 000 is quiet, as a full row's keys are.
        compose.onNodeWithContentDescription("47").assertIsNotEnabled()
        compose.onNodeWithContentDescription("7, right place").assertIsNotEnabled()
        compose.onNodeWithContentDescription("5, right place").assertIsEnabled()
        // Every key keeps a finger's 48dp, fifteen of them on the narrowest phone.
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "free-factors-advanced-320")
    }

    @Test
    @Config(qualifiers = "en-rGB-w320dp-h568dp-xhdpi")
    fun `a nine-letter numeral's row is whole on a 320dp phone`() {
        val state = numeralsAdvancedUnderWay()
        draw(state)
        compose.onNodeWithContentDescription("Numerals · Advanced").assertIsDisplayed()
        compose.onNodeWithText("A numeral of 9 letters").assertIsDisplayed()
        compose.onNodeWithContentDescription("Row 2 of 4, typing: C. L. X. X. X. V. I. I. I. 188.").assertIsDisplayed()
        assertGridWhole()
        // PLANNING.md §4.13 estimated 21dp.
        val side = tileSide(state)
        println("Numerals, nine letters, 320dp: a tile is $side dp")
        assertThat(side).isAtLeast(21f)
        compose.assertAccessible()
        compose.writeScreenshot("free-numerals-advanced-320")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi")
    fun `a nine-letter numeral on a 360dp phone`() {
        val state = numeralsAdvancedUnderWay()
        draw(state)
        assertGridWhole()
        // PLANNING.md §4.13 estimated 25dp.
        val side = tileSide(state)
        println("Numerals, nine letters, 360dp: a tile is $side dp")
        assertThat(side).isAtLeast(24f)
        compose.writeScreenshot("free-numerals-advanced-360")
    }

    @Test
    fun `in Hard, Factors says why a row is refused`() {
        draw(page(hardDaily(Script.FACTORS).played(listOf(2, 2, 3, 5, 7)), refused = listOf(3, 5, 7, 11, 13)))
        compose.onNodeWithContentDescription("Factors · #1 · Hard").assertIsDisplayed()
        assertThat(refusal()).isEqualTo("The first factor must be 2.")
        compose.assertAccessible()
        compose.writeScreenshot("hard-factors-refused")
    }

    @Test
    fun `in Hard a symbol held too few times is said`() {
        draw(page(hardDaily(Script.FACTORS).played(listOf(2, 2, 3, 5, 7)), refused = listOf(2, 3, 3, 7, 7)))
        assertThat(refusal()).isEqualTo("The factor 5 is missing.")
    }

    @Test
    fun `in Hard Numerals and Digits name their letter and their digit`() {
        draw(page(hardDaily(Script.NUMERALS).played(numeral("DCCLXXX")), refused = numeral("CCCXVII")))
        assertThat(refusal()).isEqualTo("The first letter must be D.")
    }

    @Test
    fun `a free number with a row asks whether to leave it, in the keyboard's place`() {
        draw(asking())
        compose.onNodeWithText("Leave this number?").assertIsDisplayed()
        compose.onNodeWithText("It counts as missed. You will see what it was, and a new number is one touch away.")
            .assertIsDisplayed()
        compose.onNodeWithTag(GameTags.KEYBOARD).assertDoesNotExist()
        // Over its rows: the game is still there to be seen.
        compose.onNodeWithContentDescription(
            "2, right place. 3, right place. 5, right place. 11, not in the number. 330.",
        ).assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("free-leave-asked")
        compose.onNodeWithText("Keep playing").performClick()
        compose.onNodeWithText("Leave it").performClick()
        assertThat(kept).isEqualTo(1)
        assertThat(left).isEqualTo(1)
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `the question, at twice the text size`() {
        draw(asking())
        compose.onNodeWithText("Leave it").assertExists()
        compose.walkPage(hasTestTag(GameTags.PAGE), "free-leave-asked-large-text")
    }

    @Test
    fun `a number left says so, and another is one touch away`() {
        draw(leftAfterOne())
        compose.onNodeWithText("It was 210.").assertIsDisplayed()
        compose.onNodeWithText("Left after 1 attempt of 6").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Another number").performScrollTo().assertIsDisplayed().performClick()
        assertThat(nexts).isEqualTo(1)
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "free-left")
    }

    @Test
    fun `a day's game over is offered again as practice`() {
        draw(factorsFound())
        compose.onNodeWithText("Play it again, as practice").performScrollTo().assertIsDisplayed().performClick()
        assertThat(nexts).isEqualTo(1)
        compose.onNodeWithText("Practice: the day keeps its first result.").assertDoesNotExist()
    }

    @Test
    fun `a practice says so on its line and its card`() {
        draw(practiceFound())
        compose.onNodeWithContentDescription("Numerals · #1 · practice").assertIsDisplayed()
        compose.onNodeWithText("Practice: the day keeps its first result.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Play it again, as practice").performScrollTo().assertIsDisplayed()
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "practice-found")
    }

    @Test
    fun `a practice found, dark`() {
        draw(practiceFound(), dark = true)
        compose.writeScreenshot("practice-found-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, the new modes`() {
        draw(page(hardDaily(Script.FACTORS).played(listOf(2, 2, 3, 5, 7)), refused = listOf(3, 5, 7, 11, 13)))
        compose.onNodeWithContentDescription("Fattori · #1 · difficile").assertIsDisplayed()
        assertThat(refusal()).isEqualTo("Il primo fattore dev’essere 2.")
        compose.writeScreenshot("hard-factors-refused-it")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, a digit's place and a factor needed twice`() {
        draw(page(hardDaily(Script.DIGITS).played(Games.digits("3025")), refused = Games.digits("1024")))
        assertThat(refusal()).isEqualTo("La prima cifra dev’essere 3.")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, the question and a number left`() {
        draw(asking())
        compose.onNodeWithText("Lasciare questo numero?").assertIsDisplayed()
        compose.onNodeWithText("Continua a giocare").assertIsDisplayed()
        compose.onNodeWithContentDescription("Fattori · Base").assertIsDisplayed()
        compose.onNodeWithText("Quattro primi.").assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("free-leave-asked-it")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, a number left`() {
        draw(leftAfterOne())
        compose.onNodeWithText("Lasciato dopo 1 tentativo su 6").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Un altro numero").performScrollTo().assertIsDisplayed()
        compose.walkPage(hasTestTag(GameTags.PAGE), "free-left-it")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, a practice`() {
        draw(practiceFound())
        compose.onNodeWithContentDescription("Romani · #1 · esercizio").assertIsDisplayed()
        compose.onNodeWithText(
            "Esercizio: il giorno tiene il suo primo risultato.",
        ).performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Rigiocalo, per esercizio").performScrollTo().assertIsDisplayed()
        compose.walkPage(hasTestTag(GameTags.PAGE), "practice-found-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, the new modes`() {
        draw(page(hardDaily(Script.NUMERALS).played(numeral("DCCLXXX")), refused = numeral("CCCXVII")))
        compose.onNodeWithContentDescription("Romanos · #1 · difícil").assertIsDisplayed()
        assertThat(refusal()).isEqualTo("La primera letra debe ser D.")
        compose.writeScreenshot("hard-numerals-refused-es")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, a factor's place and one missing`() {
        draw(page(hardDaily(Script.FACTORS).played(listOf(2, 2, 3, 5, 7)), refused = listOf(3, 5, 7, 11, 13)))
        assertThat(refusal()).isEqualTo("El primer factor debe ser 2.")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, the question, a number left and a practice`() {
        draw(asking())
        compose.onNodeWithText("¿Dejar este número?").assertIsDisplayed()
        compose.onNodeWithText("Sigue jugando").assertIsDisplayed()
        compose.onNodeWithContentDescription("Factores · Básico").assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("free-leave-asked-es")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, a number left`() {
        draw(leftAfterOne())
        compose.onNodeWithText("Dejado tras 1 intento de 6").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Otro número").performScrollTo().assertIsDisplayed()
        compose.walkPage(hasTestTag(GameTags.PAGE), "free-left-es")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, a practice`() {
        draw(practiceFound())
        compose.onNodeWithContentDescription("Romanos · #1 · práctica").assertIsDisplayed()
        compose.onNodeWithText("Práctica: el día conserva su primer resultado.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Juégalo otra vez, de práctica").performScrollTo().assertIsDisplayed()
        compose.walkPage(hasTestTag(GameTags.PAGE), "practice-found-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `Factors' advanced level on an open foldable`() {
        draw(factorsAdvancedUnderWay())
        compose.walkPage(hasTestTag(GameTags.PAGE), "free-factors-advanced-foldable")
    }
}
