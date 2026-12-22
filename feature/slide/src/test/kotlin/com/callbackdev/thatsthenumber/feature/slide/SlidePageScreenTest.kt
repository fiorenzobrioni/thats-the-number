package com.callbackdev.thatsthenumber.feature.slide

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags
import com.callbackdev.thatsthenumber.core.designsystem.page.brokenAtDots
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.slide.SlidePages.half
import com.callbackdev.thatsthenumber.feature.slide.SlidePages.page
import com.callbackdev.thatsthenumber.feature.slide.SlidePages.records
import com.callbackdev.thatsthenumber.feature.slide.SlidePages.underWay
import com.callbackdev.thatsthenumber.feature.slide.SlidePages.whole
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.time.LocalDate

/**
 * Slide's page drawn from its states (PLANNING.md §7.24): a day not begun, half played and whole, the
 * free ones and the classic under way, what each touch asks for; in the three languages, dark, at
 * twice the text size and on an open foldable.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w360dp-h800dp-xxhdpi")
class SlidePageScreenTest {
    @get:Rule val compose = createComposeRule()

    private val touched = mutableListOf<String>()

    private val actions = SlidePageActions(
        onBack = { touched += "back" },
        onMake = { touched += "make" },
        onMakePractice = { touched += "practice" },
        onPuzzle = { mode, level -> touched += "$mode $level" },
        onLevel = { mode, level -> touched += "$mode at $level" },
        onTakeUpFree = { touched += "take up $it" },
        onNewFree = { touched += "new $it" },
        onClassic = { touched += "classic" },
        onNewClassic = { touched += "new classic" },
    )

    private fun draw(state: SlidePageUiState, dark: Boolean = false) =
        compose.setContent { ThatsTheNumberTheme(darkTheme = dark) { SlidePageScreen(state, actions) } }

    private fun walk(name: String) = compose.walkPage(hasTestTag(SlidePageTags.PAGE), name, maxScreens = 30)

    private fun touch(tag: String) = compose.onNodeWithTag(tag).performScrollTo().performClick()

    private fun said(mode: SlideMode, level: Level): String? =
        compose.onNodeWithTag(SlidePageTags.row(mode, level)).fetchSemanticsNode()
            .config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString()

    @Test
    fun `a day not begun waits whole, and every door opens its own`() {
        draw(page())
        compose.onNodeWithContentDescription("Make the 256 · #28").assertIsDisplayed()
        compose.onNodeWithTag(SlidePageTags.MAKE_PLAY).assert(hasText("Play"))
        compose.onNodeWithText("No game yet.").assertExists()
        compose.onNodeWithText("5 moves, 6 allowed", useUnmergedTree = true).assertExists()
        assertThat(said(SlideMode.PROBLEM, Level.BASE)).isEqualTo("Problem, Base: waiting. 5 moves, 6 allowed.")
        compose.onNodeWithTag(SlidePageTags.row(SlideMode.PROBLEM, Level.BASE)).assertHasClickAction()
        compose.onNodeWithTag(SlidePageTags.level(SlideMode.PROBLEM, Level.INTERMEDIATE)).assertIsSelected()
        touch(SlidePageTags.MAKE_PLAY)
        touch(SlidePageTags.row(SlideMode.PROBLEM, Level.ADVANCED))
        touch(SlidePageTags.row(SlideMode.QUOTIENTS, Level.BASE))
        touch(SlidePageTags.level(SlideMode.QUOTIENTS, Level.ADVANCED))
        compose.onNodeWithTag(SlidePageTags.free(SlideMode.PROBLEM)).assert(hasText("Another one, at Intermediate"))
        touch(SlidePageTags.free(SlideMode.PROBLEM))
        compose.onNodeWithTag(SlidePageTags.CLASSIC_PLAY).assert(hasText("Play"))
        touch(SlidePageTags.CLASSIC_PLAY)
        compose.onNodeWithTag(PageTags.BACK).performClick()
        assertThat(touched).containsExactly(
            "make",
            "PROBLEM ADVANCED",
            "QUOTIENTS BASE",
            "QUOTIENTS at ADVANCED",
            "new PROBLEM",
            "classic",
            "back",
        ).inOrder()
        walk("page-new")
    }

    @Test
    fun `half played, each game says how it stands, a row as one sentence`() {
        draw(page(day = half(), underWay = underWay(), counted = records()))
        val make = half().first()
        compose.onNodeWithText("Under way · ${make.moves} moves".brokenAtDots()).assertIsDisplayed()
        compose.onNodeWithTag(SlidePageTags.MAKE_PLAY).assert(hasText("Take it up"))
        assertThat(said(SlideMode.PROBLEM, Level.BASE)).isEqualTo("Problem, Base: perfect. 5 moves, 6 allowed.")
        val (fewest, allowed) = page(day = half()).problems.rows[1].let { it.fewest to it.allowed }
        assertThat(said(SlideMode.PROBLEM, Level.INTERMEDIATE))
            .isEqualTo("Problem, Intermediate: under way, 3 of $allowed. $fewest moves, $allowed allowed.")
        val row = page(day = half()).quotients.rows.first()
        assertThat(said(SlideMode.QUOTIENTS, Level.BASE))
            .isEqualTo("Quotients, Base: emptied in ${row.moves}, fewest ${row.fewest}. ${row.tiles} tiles.")
        assertThat(
            said(SlideMode.QUOTIENTS, Level.INTERMEDIATE),
        ).isEqualTo("Quotients, Intermediate: way seen. 8 tiles.")

        compose.onNodeWithText("One is under way, at Base: one move.").performScrollTo()
        touch(SlidePageTags.takeUp(SlideMode.PROBLEM))
        compose.onNodeWithText("One is under way, at Advanced: 2 moves.").performScrollTo()
        compose.onNodeWithTag(SlidePageTags.free(SlideMode.QUOTIENTS)).assert(hasText("A new one, at Intermediate"))
        touch(SlidePageTags.free(SlideMode.QUOTIENTS))

        compose.onNodeWithText("Best score 6,212 · Highest tile 512".brokenAtDots()).performScrollTo()
        compose.onNodeWithTag(SlidePageTags.CLASSIC_PLAY).assert(hasText("Take it up"))
        touch(SlidePageTags.CLASSIC_NEW)
        assertThat(touched).containsExactly("take up PROBLEM", "new QUOTIENTS", "new classic").inOrder()
        walk("page-half")
    }

    @Test
    fun `Make the 256 over is played again as practice alone`() {
        draw(page(day = whole()), dark = true)
        compose.onNodeWithTag(SlidePageTags.MAKE_PLAY).assertDoesNotExist()
        touch(SlidePageTags.MAKE_PRACTICE)
        assertThat(touched).containsExactly("practice")
        assertThat(said(SlideMode.PROBLEM, Level.BASE)).isEqualTo("Problem, Base: solved in 6. 5 moves, 6 allowed.")
        walk("page-whole-dark")
    }

    @Test
    fun `a first classic under way says its score alone, not that there is none`() {
        draw(page(underWay = underWay()))
        compose.onNodeWithText("No game yet.").assertDoesNotExist()
        val score = underWay().getValue(SlideMode.CLASSIC).score
        compose.onNodeWithText("Under way · Score ${"%,d".format(score)}".brokenAtDots()).performScrollTo()
    }

    @Test
    fun `before the first daily there are the free ones and the classic`() {
        draw(page(date = LocalDate.of(2026, 12, 10)))
        compose.onNodeWithTag(SlidePageTags.MAKE).assertDoesNotExist()
        compose.onNodeWithTag(SlidePageTags.row(SlideMode.PROBLEM, Level.BASE)).assertDoesNotExist()
        compose.onNodeWithTag(SlidePageTags.free(SlideMode.PROBLEM)).assertHasClickAction()
        compose.assertAccessible()
    }

    @Test
    @Config(qualifiers = "it-w360dp-h800dp-xxhdpi")
    fun `in Italian`() {
        draw(page(day = half(), underWay = underWay(), counted = records()))
        assertThat(
            said(SlideMode.QUOTIENTS, Level.INTERMEDIATE),
        ).isEqualTo("Quozienti, Intermedio: soluzione vista. 8 tessere.")
        compose.onNodeWithText("Una è in corso, livello Avanzato: 2 mosse.").performScrollTo()
        walk("page-it")
    }

    @Test
    @Config(qualifiers = "es-w360dp-h800dp-xxhdpi")
    fun `in Spanish`() {
        draw(page(day = whole(), underWay = underWay(), counted = records()))
        compose.onNodeWithText("Hay uno en curso, nivel Básico: un movimiento.").performScrollTo()
        walk("page-es")
    }

    @Test
    @Config(qualifiers = "it-w320dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size on a 320dp phone`() {
        draw(page(day = half(), underWay = underWay(), counted = records()))
        walk("page-large-320-it")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xhdpi")
    fun `on an open foldable the page is a centred column`() {
        draw(page(day = half(), counted = records()))
        val card = compose.onNodeWithTag(SlidePageTags.MAKE).fetchSemanticsNode().boundsInRoot
        val root = compose.onNodeWithTag(SlidePageTags.PAGE).fetchSemanticsNode().boundsInRoot
        assertThat(card.left - root.left).isWithin(1f).of(root.right - card.right)
        assertThat(card.width).isLessThan(root.width * 0.8f)
        walk("page-foldable")
    }

    @Test
    @Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
    fun `Slide's page, as the README shows it`() {
        draw(page(day = half(), counted = records()))
        compose.onNodeWithContentDescription("Make the 256 · #28").assertIsDisplayed()
        compose.writeScreenshot("page-readme")
    }
}
