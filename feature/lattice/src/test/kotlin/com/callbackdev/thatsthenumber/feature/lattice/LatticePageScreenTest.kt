package com.callbackdev.thatsthenumber.feature.lattice

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.lattice.LatticePages.half
import com.callbackdev.thatsthenumber.feature.lattice.LatticePages.solved
import com.callbackdev.thatsthenumber.feature.lattice.LatticePages.whole
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The Lattice's page drawn from its states (PLANNING.md §7.27): nothing played, half climbed, a number
 * whole; what each touch asks for and what TalkBack reads; in the three languages, dark, on a 320dp
 * phone, at twice the text size and on an open foldable.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w360dp-h800dp-xxhdpi")
class LatticePageScreenTest {
    @get:Rule val compose = createComposeRule()

    private val touched = mutableListOf<String>()

    private val actions = LatticePageActions(
        onBack = { touched += "back" },
        onNumber = { touched += "number $it" },
        onLevel = { touched += "level $it" },
        onGrid = { touched += "grid $it" },
        onNotes = { touched += "notes $it" },
    )

    private var shown by mutableStateOf<LatticePageUiState?>(null)

    private fun draw(state: LatticePageUiState, dark: Boolean = false) {
        shown = state
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) { shown?.let { LatticePageScreen(it, actions) } }
        }
    }

    private fun walk(name: String) = compose.walkPage(hasTestTag(LatticePageTags.PAGE), name, maxScreens = 30)

    private fun touch(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()

    private fun read(tag: String): String =
        compose.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()

    private val halfClimbed by lazy { LatticePageUiState.of(half()) }

    @Test
    fun `nothing played, it stands on 8, one level and no segments`() {
        draw(LatticePageUiState.of(emptyList()))
        compose.onNodeWithText("Every grid belongs to a number, and is filled with its divisors.").assertIsDisplayed()
        compose.onNodeWithTag(LatticePageTags.number(8)).assertIsSelected()
        compose.onNodeWithTag(LatticePageTags.number(12)).assertIsNotSelected()
        compose.onNodeWithTag(LatticePageTags.COUNT).assertTextEquals("0 of 10 solved")
        compose.onNodeWithTag(LatticePageTags.OPEN).assert(hasText("Play grid 1"))
        compose.onNodeWithTag(LatticePageTags.notes(LatticeNotes.HAND)).assertIsSelected()
        walk("lattices-new")
    }

    @Test
    fun `half climbed, each cell says how its grid stands, and the button takes up the last played`() {
        draw(halfClimbed)
        compose.onNodeWithText("The divisors of 12: 1,\u00A02,\u00A03,\u00A04,\u00A06,\u00A012").assertIsDisplayed()
        compose.onNodeWithText("The signs between empty cells are needed too.").assertExists()
        assertThat(read(LatticePageTags.number(8))).isEqualTo("8, 4 by 4, all solved")
        assertThat(read(LatticePageTags.number(12))).isEqualTo("12, 6 by 6")
        assertThat(read(LatticePageTags.grid(0))).isEqualTo("Grid 1, solved")
        assertThat(read(LatticePageTags.grid(3))).isEqualTo("Grid 4, solved with help")
        assertThat(read(LatticePageTags.grid(6))).isEqualTo("Grid 7, under way")
        assertThat(read(LatticePageTags.grid(20))).isEqualTo("Grid 21, to play")
        compose.onNodeWithTag(LatticePageTags.grid(20)).assertHasClickAction()
        compose.onNodeWithTag(LatticePageTags.COUNT).assertTextEquals("12 of 50 solved")
        compose.onNodeWithTag(LatticePageTags.OPEN).assert(hasText("Take up grid 7"))
        walk("lattices-half")
    }

    @Test
    fun `every touch asks for its own`() {
        draw(halfClimbed)
        touch(LatticePageTags.number(36))
        touch(LatticePageTags.level(Level.ADVANCED))
        touch(LatticePageTags.grid(3))
        touch(LatticePageTags.grid(20))
        touch(LatticePageTags.OPEN)
        touch(LatticePageTags.notes(LatticeNotes.APP))
        compose.onNodeWithTag(PageTags.BACK).performClick()
        assertThat(touched).containsExactly(
            "number 36",
            "level ADVANCED",
            "grid 3",
            "grid 20",
            "grid 6",
            "notes APP",
            "back",
        ).inOrder()
    }

    @Test
    fun `one solved is said in the singular, and all of them leave no button`() {
        draw(LatticePageUiState.of(listOf(solved(8, Level.BASE, 0))))
        compose.onNodeWithTag(LatticePageTags.COUNT).assertTextEquals("One solved of 10")
        shown = LatticePageUiState.of(whole(8), notes = LatticeNotes.APP)
        compose.waitForIdle()
        compose.onNodeWithTag(LatticePageTags.COUNT).assertTextEquals("All 10 are solved.")
        compose.onNodeWithTag(LatticePageTags.OPEN).assertDoesNotExist()
        walk("lattices-whole")
    }

    @Test
    fun `every number and level, its line whole`() {
        draw(halfClimbed)
        for (rung in halfClimbed.ladder) {
            for (level in LatticePageUiState.of(emptyList(), LadderChoice(rung.number, Level.BASE, 0)).levels) {
                shown = LatticePageUiState.of(emptyList(), LadderChoice(rung.number, level, 0))
                compose.waitForIdle()
                compose.assertAccessible()
            }
        }
        compose.writeScreenshot("lattices-36")
    }

    @Test
    fun `on a dark page`() {
        draw(halfClimbed, dark = true)
        walk("lattices-half-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h800dp-xxhdpi")
    fun `in Italian`() {
        draw(halfClimbed)
        compose.onNodeWithText("I divisori di 12: 1,\u00A02,\u00A03,\u00A04,\u00A06,\u00A012").assertIsDisplayed()
        compose.onNodeWithTag(LatticePageTags.COUNT).assertTextEquals("12 completate su 50")
        compose.onNodeWithTag(LatticePageTags.OPEN).assert(hasText("Riprendi la griglia 7"))
        assertThat(read(LatticePageTags.grid(3))).isEqualTo("Griglia 4, completata con aiuto")
        assertThat(read(LatticePageTags.number(8))).isEqualTo("8, 4 per 4, completate tutte")
        walk("lattices-half-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w360dp-h800dp-xxhdpi")
    fun `in Spanish`() {
        draw(LatticePageUiState.of(half(), LadderChoice(36, Level.ADVANCED, 9_000)))
        compose.onNodeWithTag(LatticePageTags.COUNT).assertTextEquals("0 completadas de 50")
        compose.onNodeWithTag(LatticePageTags.OPEN).assert(hasText("Juega la cuadrícula 1"))
        walk("lattices-36-es")
    }

    @Test
    @Config(qualifiers = "it-rIT-w320dp-h568dp-xhdpi")
    fun `on a 320dp phone`() {
        draw(LatticePageUiState.of(half(), LadderChoice(36, Level.ADVANCED, 9_000)))
        walk("lattices-320-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size`() {
        draw(LatticePageUiState.of(half(), LadderChoice(36, Level.ADVANCED, 9_000)))
        walk("lattices-large-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w320dp-h568dp-xhdpi", fontScale = 2f)
    fun `at twice the text size on a 320dp phone`() {
        draw(halfClimbed)
        walk("lattices-large-320")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h1000dp-xhdpi")
    fun `on an open foldable`() {
        draw(halfClimbed)
        walk("lattices-foldable")
    }

    @Test
    @Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
    fun `the Lattice's page, as the README shows it`() {
        draw(halfClimbed)
        compose.onNodeWithTag(LatticePageTags.LADDER).assertIsDisplayed()
        compose.writeScreenshot("lattices-readme")
    }
}
