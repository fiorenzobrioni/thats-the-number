package com.callbackdev.thatsthenumber.feature.game

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.components.CardTags
import com.callbackdev.thatsthenumber.core.designsystem.components.NumberCardView
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.words.Notes
import com.callbackdev.thatsthenumber.core.model.Abundance
import com.callbackdev.thatsthenumber.core.model.FibonacciPair
import com.callbackdev.thatsthenumber.core.model.NumberCard
import com.callbackdev.thatsthenumber.core.model.NumberKind
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The number's card (PLANNING.md §7.15) drawn from cards written here as the domain makes them
 * (`NumberCard.of`, pinned in `:core:domain` against the reference): the unit, a prime, a square
 * and a Fibonacci number with its note, a number of 32 divisors on a 320dp phone; in the three
 * languages, dark, at twice the text size; each checked for TalkBack's labels.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class NumberCardViewTest {
    @get:Rule val compose = createComposeRule()

    private val one = NumberCard(
        1, NumberKind.UNIT, emptyList(), listOf(1), 0, Abundance.DEFICIENT,
        null, null, null, null, null, false, "I", "1",
    )
    private val prime = NumberCard(
        97, NumberKind.PRIME, listOf(97), listOf(1, 97), 1, Abundance.DEFICIENT,
        null, null, null, null, null, false, "XCVII", "1100001",
    )
    private val gross = NumberCard(
        144, NumberKind.COMPOSITE,
        listOf(
            2,
            2,
            2,
            2,
            3,
            3,
        ),
        listOf(1, 2, 3, 4, 6, 8, 9, 12, 16, 18, 24, 36, 48, 72, 144),
        259, Abundance.ABUNDANT, 12, null, null, FibonacciPair(55, 89), null, false, "CXLIV", "10010000",
    )
    private val many = NumberCard(
        840, NumberKind.COMPOSITE, listOf(2, 2, 2, 3, 5, 7),
        listOf(
            1, 2, 3, 4, 5, 6, 7, 8, 10, 12, 14, 15, 20, 21, 24, 28, 30, 35, 40, 42, 56, 60, 70, 84, 105, 120, 140,
            168, 210, 280, 420, 840,
        ),
        2040, Abundance.ABUNDANT, null, null, null, null, null, false, "DCCCXL", "1101001000",
    )

    private fun draw(card: NumberCard, dark: Boolean = false, head: Boolean = false, history: String? = null) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) {
                Surface {
                    Box(Modifier.testTag(PAGE).verticalScroll(rememberScrollState()).padding(16.dp)) {
                        NumberCardView(card, note = Notes.noteOf(card.number), head = head, history = history)
                    }
                }
            }
        }
    }

    @Test
    fun `a square and a Fibonacci number, with its note, on the end page`() {
        draw(gross)
        compose.onNodeWithContentDescription("The card of 144").assertExists()
        compose.onNodeWithText("15 divisors").assertExists()
        compose.onNodeWithText("Below 144 they add up to 259: more than 144, so it is abundant.").assertExists()
        compose.onNodeWithText("A square: 12 × 12.").assertExists()
        compose.onNodeWithText("A Fibonacci number: 55 + 89, the two before it.").assertExists()
        compose.onNodeWithTag(CardTags.NOTE).assertExists()
        // A numeral is read letter by letter after its label, never as a word; a product and the
        // divisors with words and pauses, never their signs.
        compose.onNodeWithContentDescription("In Roman numerals: C, X, L, I, V").assertExists()
        compose.onNodeWithContentDescription("In binary: 1, 0, 0, 1, 0, 0, 0, 0").assertExists()
        compose.onNodeWithContentDescription("1, 2, 3, 4, 6, 8, 9, 12, 16, 18, 24, 36, 48, 72, 144").assertExists()
        compose.onNodeWithContentDescription("A square: 12 times 12.").assertExists()
        compose.onNodeWithContentDescription("A Fibonacci number: 55 plus 89, the two before it.").assertExists()
        compose.onNodeWithContentDescription("12 times 12, and a Fibonacci number, 55 plus 89.", substring = true)
            .assertExists()
        compose.assertAccessible()
        compose.writeScreenshot("card-144")
    }

    @Test
    fun `a prime says what it is and nothing of its divisors' sum`() {
        draw(prime, head = true, history = "Met once, on 14 January.")
        compose.onNodeWithText("97").assertIsDisplayed()
        compose.onNodeWithText("A prime: only 1 and itself divide it.").assertExists()
        compose.onNodeWithText("2 divisors").assertExists()
        compose.onNodeWithText("Met once, on 14 January.").assertExists()
        compose.onNodeWithText("Below 97", substring = true).assertDoesNotExist()
        compose.writeScreenshot("card-97-head")
    }

    @Test
    fun `a small triangular number writes its sum whole, a larger one its ends`() {
        fun triangular(n: Int, last: Int) = NumberCard(
            n, NumberKind.COMPOSITE, emptyList(), listOf(1, n), 1, Abundance.DEFICIENT,
            null, null, last, null, null, false, "", "",
        )
        var card by mutableStateOf(triangular(3, 2))
        compose.setContent { ThatsTheNumberTheme { NumberCardView(card) } }
        for ((shown, sum) in listOf(
            triangular(3, 2) to "1 + 2",
            triangular(6, 3) to "1 + 2 + 3",
            triangular(10, 4) to "1 + 2 + 3 + 4",
            triangular(36, 8) to "1 + 2 + … + 8",
        )) {
            card = shown
            compose.waitForIdle()
            compose.onNodeWithText("Triangular: $sum.").assertExists()
        }
        compose.onNodeWithContentDescription("Triangular: 1 plus 2 plus … plus 8.").assertExists()
    }

    @Test
    fun `1 is the unit`() {
        draw(one)
        compose.onNodeWithText("1 divides every number, and is neither prime nor composite.").assertExists()
        compose.onNodeWithText("One divisor").assertExists()
        compose.onNodeWithTag(CardTags.NOTE).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "en-rGB-w320dp-h568dp-xhdpi")
    fun `840's 32 divisors wrap whole on a 320dp phone`() {
        draw(many)
        compose.onNodeWithText("32 divisors").assertExists()
        compose.assertAccessible()
        compose.walkPage(hasTestTag(PAGE), "card-840-320")
    }

    @Test
    @Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size nothing is cut`() {
        draw(gross, head = true)
        compose.assertAccessible()
        compose.walkPage(hasTestTag(PAGE), "card-144-large-text")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, dark`() {
        draw(gross, dark = true)
        compose.onNodeWithContentDescription("La scheda di 144").assertExists()
        compose.onNodeWithText("Quelli sotto 144 fanno 259: più di 144, quindi è abbondante.").assertExists()
        compose.onNodeWithContentDescription("Un quadrato: 12 per 12.").assertExists()
        compose.onNodeWithContentDescription(
            "Un numero di Fibonacci: 55 più 89, i due che lo precedono.",
        ).assertExists()
        compose.writeScreenshot("card-144-it-dark")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        draw(many)
        compose.onNodeWithContentDescription("La ficha del 840").assertExists()
        compose.onNodeWithText("32 divisores").assertExists()
        compose.onNodeWithText("Los menores que 840 suman 2.040: más que 840, así que es abundante.").assertExists()
        compose.writeScreenshot("card-840-es")
    }

    private companion object {
        const val PAGE = "card_page"
    }
}
