package com.callbackdev.thatsthenumber.feature.notebook

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHasNoClickAction
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performImeAction
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.pressKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.components.CardTags
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.notebook.Notebook
import com.callbackdev.thatsthenumber.core.model.NumberFact
import com.callbackdev.thatsthenumber.core.testing.TalkBack
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.notebook.Pages.month
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

/**
 * The Notebook drawn from its states (PLANNING.md §7.16): the first hundred with every standing, a
 * number opened with its history and card, a lens, a number not met, the tenth hundred, an empty
 * notebook; what each touch asks for; in the three languages, both themes and the sizes every page
 * is held to.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class NotebookScreenTest {
    @get:Rule val compose = createComposeRule()

    private val typed = mutableListOf<String>()
    private var finds = 0
    private val lenses = mutableListOf<NumberFact>()
    private val hundreds = mutableListOf<Int>()
    private val numbers = mutableListOf<Int>()
    private var backs = 0
    private val grids = mutableListOf<Int>()

    private fun draw(state: NotebookUiState = NotebookUiState.of(month), dark: Boolean = false) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) {
                NotebookScreen(
                    state = state,
                    onBack = { backs++ },
                    onType = { typed += it },
                    onFind = {
                        finds++
                        true
                    },
                    onLens = { lenses += it },
                    onHundred = { hundreds += it },
                    onNumber = { numbers += it },
                    onGrids = { grids += it },
                )
            }
        }
    }

    private val page = hasTestTag(NotebookTags.PAGE)

    private fun said(tag: String): String? = compose.onNodeWithTag(tag).fetchSemanticsNode()
        .config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString()

    @Test
    fun `the first hundred says each number and its standing, as one sentence a cell`() {
        draw()
        compose.onNodeWithContentDescription("14 numbers").assertExists()
        compose.onNodeWithText("Notebook").assertExists()
        compose.onNodeWithText("1–100").assertExists()
        compose.onNodeWithText("10 met").assertExists()
        assertThat(said(NotebookTags.cell(12))).isEqualTo("12, found")
        assertThat(said(NotebookTags.cell(28))).isEqualTo("28, found with help")
        assertThat(said(NotebookTags.cell(17))).isEqualTo("17, missed")
        assertThat(said(NotebookTags.cell(2))).isEqualTo("2, not met yet")
        compose.onNodeWithTag(NotebookTags.cell(17)).assertHasClickAction()
        compose.onNodeWithTag(NotebookTags.cell(2)).assertHasNoClickAction()
        // The number met last is opened, and said so.
        compose.onNodeWithTag(NotebookTags.cell(12)).assertIsSelected()
        compose.assertAccessible()
        compose.walkPage(page, "notebook")
    }

    @Test
    fun `the number opened shows its history over its card, with its note`() {
        draw()
        compose.onNodeWithTag(NotebookTags.OPENED).performScrollTo()
        // 12 was met first in 2026 and last in 2027: the year is said.
        compose.onNodeWithText("Met 3 times since 18 December 2026. Found: 2 · Missed: 1").assertExists()
        compose.onNodeWithText("2 × 2 × 3").assertExists()
        compose.onNodeWithTag(CardTags.NOTE, useUnmergedTree = true).assertExists()
        compose.writeScreenshot("notebook-opened")
    }

    @Test
    fun `under the card of one of the Lattice's numbers a row opens its grids`() {
        draw(NotebookUiState.of(month, solved = mapOf(12 to 3)))
        val door = compose.onNodeWithTag(NotebookTags.GRIDS).performScrollTo()
        // One button, heard as one sentence.
        assertThat(door.fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text })
            .containsExactly("The grids of 12, in Lattice", "3 of 150 solved").inOrder()
        val card = compose.onNodeWithTag(NotebookTags.OPENED).fetchSemanticsNode().boundsInRoot
        assertThat(door.fetchSemanticsNode().boundsInRoot.top).isAtLeast(card.bottom)
        compose.writeScreenshot("notebook-grids")
        door.assertHasClickAction().performClick()
        assertThat(grids).containsExactly(12)
        compose.assertAccessible()
    }

    @Test
    fun `any other number has no door`() {
        draw(NotebookUiState.of(month, hundred = 0, opened = 28))
        compose.onNodeWithTag(NotebookTags.GRIDS).assertDoesNotExist()
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `the door in Italian, 8 with its own article, at twice the text size`() {
        val eight = Pages.notebook(Triple(8, LocalDate.of(2027, 1, 14), Pages.Ended.FOUND))
        draw(NotebookUiState.of(eight, solved = mapOf(8 to 1)))
        val door = compose.onNodeWithTag(NotebookTags.GRIDS).performScrollTo()
        assertThat(door.fetchSemanticsNode().config[SemanticsProperties.Text].map { it.text })
            .containsExactly("Le griglie dell’8, in Reticolo", "1 completata su 20").inOrder()
        compose.assertAccessible()
        compose.writeScreenshot("notebook-grids-it-large")
    }

    @Test
    fun `a number met once says its day, and a count of 0 is left out`() {
        draw(NotebookUiState.of(month, hundred = 0, opened = 28))
        compose.onNodeWithTag(NotebookTags.OPENED).performScrollTo()
        compose.onNodeWithText("Met once, on 19 December. With help: 1").assertExists()
    }

    @Test
    fun `a touch opens a number met, and turns the hundred`() {
        draw()
        compose.onNodeWithTag(NotebookTags.cell(17)).performClick()
        compose.onNodeWithTag(NotebookTags.cell(2)).performClick()
        assertThat(numbers).containsExactly(17)
        compose.onNodeWithTag(NotebookTags.HUNDRED_NEXT).performClick()
        assertThat(hundreds).containsExactly(1)
        // The first hundred has none before it.
        compose.onNodeWithTag(NotebookTags.HUNDRED_PREVIOUS).assertDoesNotExist()
        compose.onNodeWithContentDescription("Next hundred").assertExists()
        compose.onNodeWithTag(NotebookTags.BACK).performClick()
        assertThat(backs).isEqualTo(1)
    }

    @Test
    fun `a lens rings its numbers and says how many of them are met`() {
        draw(NotebookUiState.of(month, lens = NumberFact.PRIME))
        compose.onNodeWithTag(NotebookTags.lens(NumberFact.PRIME)).assertIsSelected()
        compose.onNodeWithTag(NotebookTags.LENS_SENTENCE).performScrollTo()
        compose.onNodeWithText("Primes from 1 to 100: 25, 4 of them met.").assertExists()
        compose.onNodeWithTag(NotebookTags.lens(NumberFact.SQUARE)).performScrollTo().performClick()
        assertThat(lenses).containsExactly(NumberFact.SQUARE)
        compose.walkPage(page, "notebook-lens")
    }

    @Test
    fun `a lens that holds for no number of the hundred says so`() {
        draw(NotebookUiState.of(month, hundred = 1, lens = NumberFact.PERFECT))
        compose.onNodeWithText("Perfect from 101 to 200: none in this hundred.").assertExists()
    }

    @Test
    fun `a number typed is looked for from the keyboard's search key`() {
        draw()
        compose.onNodeWithTag(NotebookTags.FIND).performTextInput("144")
        assertThat(typed).containsExactly("144")
        compose.onNodeWithTag(NotebookTags.FIND).performImeAction()
        assertThat(finds).isEqualTo(1)
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun `a hardware keyboard's Enter looks for the number typed`() {
        draw(NotebookUiState.of(month, query = "212"))
        compose.onNodeWithTag(NotebookTags.FIND).performClick()
        compose.onNodeWithTag(NotebookTags.FIND).performKeyInput { pressKey(Key.Enter) }
        assertThat(finds).isEqualTo(1)
    }

    @Test
    fun `a number not met is said under the field`() {
        draw(NotebookUiState.of(month, query = "213", missing = 213))
        compose.onNodeWithTag(NotebookTags.MISSING).assertExists()
        compose.onNodeWithText("213 is not in your notebook yet.").assertExists()
        compose.writeScreenshot("notebook-missing")
    }

    /** The page as it is played, drawn from what [state] gives, with the ear on it. */
    private fun listening(state: () -> NotebookUiState): TalkBack {
        compose.mainClock.autoAdvance = false
        compose.setContent {
            ThatsTheNumberTheme {
                NotebookScreen(
                    state = state(),
                    onBack = {},
                    onType = {},
                    onFind = { false },
                    onLens = {},
                    onHundred = {},
                    onNumber = {},
                    onGrids = {},
                )
            }
        }
        compose.mainClock.advanceTimeByFrame()
        return TalkBack(compose)
    }

    @Test
    fun `a lens is told as it is chosen, as another takes its place and as the hundred turns`() {
        var state by mutableStateOf(NotebookUiState.of(month))
        val talk = listening { state }
        state = NotebookUiState.of(month, lens = NumberFact.PRIME)
        assertThat(talk.listen()).containsExactly("Primes from 1 to 100: 25, 4 of them met.")
        state = NotebookUiState.of(month, lens = NumberFact.SQUARE)
        assertThat(talk.listen().single()).startsWith("Squares from 1 to 100: 9")
        state = NotebookUiState.of(month, hundred = 1, lens = NumberFact.SQUARE)
        assertThat(talk.listen().single()).startsWith("Squares from 101 to 200: 4")
        state = NotebookUiState.of(month, hundred = 1)
        assertThat(talk.listen()).isEmpty()
        assertThat(talk.appeared).isEmpty()
    }

    @Test
    fun `a lens there when the page is drawn is read with it, not told`() {
        val talk = listening { NotebookUiState.of(month, lens = NumberFact.PRIME) }
        assertThat(talk.listen()).isEmpty()
        assertThat(talk.appeared).isEmpty()
    }

    @Test
    fun `a number not met is told, as often as it is looked for`() {
        var state by mutableStateOf(NotebookUiState.of(month, query = "213"))
        val talk = listening { state }
        repeat(2) {
            compose.onNodeWithTag(NotebookTags.FIND).performImeAction()
            state = NotebookUiState.of(month, query = "213", missing = 213)
            assertThat(talk.listen()).containsExactly("213 is not in your notebook yet.")
        }
        assertThat(talk.appeared).isEmpty()
    }

    @Test
    fun `the tenth hundred ends at 999 and has nowhere further to go`() {
        draw(NotebookUiState.of(month, hundred = 9))
        compose.onNodeWithText("901–999").assertExists()
        compose.onNodeWithTag(NotebookTags.cell(999)).assertExists()
        compose.onNodeWithTag(NotebookTags.cell(1000)).assertDoesNotExist()
        compose.onNodeWithTag(NotebookTags.HUNDRED_NEXT).assertDoesNotExist()
    }

    @Test
    fun `an empty notebook says how it fills`() {
        draw(NotebookUiState.of(Notebook.of(emptyList())))
        compose.onNodeWithContentDescription("0 numbers").assertExists()
        compose.onNodeWithText("No number yet. The numbers of your games gather here.").assertExists()
        compose.onNodeWithTag(NotebookTags.OPENED).assertDoesNotExist()
        compose.walkPage(page, "notebook-empty")
    }

    @Test
    fun `the notebook in the dark`() {
        draw(NotebookUiState.of(month, lens = NumberFact.SQUARE), dark = true)
        compose.walkPage(page, "notebook-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian`() {
        draw(NotebookUiState.of(month, lens = NumberFact.PRIME, query = "213", missing = 213))
        compose.onNodeWithContentDescription("14 numeri").assertExists()
        compose.onNodeWithText("Quaderno").assertExists()
        compose.onNodeWithText("10 incontrati").assertExists()
        compose.onNodeWithText("213 non è ancora nel tuo quaderno.").assertExists()
        assertThat(said(NotebookTags.cell(28))).isEqualTo("28, trovato con aiuto")
        compose.onNodeWithText("Primi da 1 a 100: 25, di cui 4 incontrati.").performScrollTo()
        compose.onNodeWithText("Incontrato 3 volte dal 18 dicembre 2026. Trovato: 2 · Mancato: 1").performScrollTo()
        compose.onNodeWithText("Le griglie del 12, in Reticolo").performScrollTo()
        compose.onNodeWithText("0 completate su 150").assertExists()
        compose.walkPage(page, "notebook-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        draw(NotebookUiState.of(month, hundred = 0, opened = 28, lens = NumberFact.PALINDROME))
        compose.onNodeWithContentDescription("14 números").assertExists()
        compose.onNodeWithText("Cuaderno").assertExists()
        assertThat(said(NotebookTags.cell(17))).isEqualTo("17, fallado")
        compose.onNodeWithText("Capicúas del 1 al 100: 9, 0 de ellos vistos.").performScrollTo()
        compose.onNodeWithText("Visto una vez, el 19 de diciembre. Con ayuda: 1").performScrollTo()
        compose.walkPage(page, "notebook-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size the words wrap and the cells keep their numerals`() {
        draw(NotebookUiState.of(month, lens = NumberFact.PRIME, query = "213", missing = 213))
        compose.walkPage(page, "notebook-large-text", maxScreens = 30)
    }

    @Test
    @Config(qualifiers = "en-rGB-w320dp-h568dp-xhdpi")
    fun `on a narrow phone ten cells fit a row`() {
        draw(NotebookUiState.of(month, hundred = 8))
        compose.walkPage(page, "notebook-320", maxScreens = 20)
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `on an open foldable the page is a centred column`() {
        draw()
        compose.walkPage(page, "notebook-foldable")
    }
}
