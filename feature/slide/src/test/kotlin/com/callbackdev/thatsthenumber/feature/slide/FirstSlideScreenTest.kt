package com.callbackdev.thatsthenumber.feature.slide

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.game.SlideLesson
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideState
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.spoken
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.slide.SlideGame.play
import com.callbackdev.thatsthenumber.feature.slide.SlidePages.along
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A first game of Slide's lines drawn (PLANNING.md §4.17, §7.21): each in the rule's place, two lines at
 * the most on a 360dp phone in the three languages, the page no taller than it was and its keys still; a
 * line that answers a push, and a milestone, before them; at twice the text size and on an open foldable.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w360dp-h800dp-xxhdpi")
class FirstSlideScreenTest {
    @get:Rule val compose = createComposeRule()

    private var shown by mutableStateOf<SlideUiState?>(null)

    private fun draw(state: SlideUiState, dark: Boolean = false) {
        shown = state
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) { shown?.let { SlideScreen(it, SlideActions()) } }
        }
    }

    private fun give(state: SlideUiState) {
        shown = state
        compose.waitForIdle()
    }

    private fun first(game: SlideState, note: Milestone? = null, asking: Boolean = false) =
        SlideUiState.of(game, note = note, asking = asking, teaching = true)

    private fun bounds(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    private fun lesson(): String = compose.onNodeWithTag(PageTags.LESSON_BOX).fetchSemanticsNode()
        .config[SemanticsProperties.ContentDescription].single()

    /** Each lesson at a moment that asks for it: the four modes as they open, and a push in. */
    private fun moments(): Map<SlideLesson, SlideState> = mapOf(
        SlideLesson.PUSH to SlideGame.day(),
        SlideLesson.JOIN to SlideGame.day().play(Push.LEFT),
        SlideLesson.ENTERS to SlideGame.problem(),
        SlideLesson.MOVES to SlideGame.problem().along(1),
        SlideLesson.PAIR to SlideGame.quotients(),
        SlideLesson.APART to SlideGame.quotients().along(1),
    )

    /** Every lesson within two lines, its page as tall as the rule's, and a Problem's within its 777dp. */
    private fun holds(language: String) {
        draw(SlideUiState.of(SlideGame.problem()))
        val taller = mutableListOf<SlideLesson>()
        var problem = 0f
        for ((lesson, game) in moments()) {
            give(first(game))
            assertThat(checkNotNull(shown).lesson).isEqualTo(lesson)
            if (bounds(PageTags.LESSON_BOX).height / DENSITY > TWO_LINES) taller += lesson
            compose.assertAccessible()
            compose.writeScreenshot("first-slide-${lesson.name.lowercase()}-$language")
            if (game.setup.mode == SlideMode.PROBLEM) problem = bounds(SlideTags.SEE_WAY).bottom / DENSITY + 24f
        }
        assertWithMessage("the lessons taller than two lines").that(taller).isEmpty()
        assertWithMessage("a Problem's page, its foot's margin with it").that(problem).isAtMost(777f)
    }

    @Test
    fun `every lesson in two lines, and a Problem's page as tall as it was`() = holds("en")

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h800dp-xxhdpi")
    fun `every lesson in two lines, in Italian`() = holds("it")

    @Test
    @Config(qualifiers = "es-rES-w360dp-h800dp-xxhdpi")
    fun `every lesson in two lines, in Spanish`() = holds("es")

    @Test
    fun `a lesson stands in the rule's place, at rest as the page is drawn`() {
        draw(first(SlideGame.quotients()))
        assertThat(lesson()).isEqualTo(
            "Two equal ones vanish; if one divides the other, the quotient is left: 15 and 3 make 5.",
        )
        compose.onNodeWithTag(SlideTags.RULE).assertDoesNotExist()
        assertThat(compose.spoken()).isNull()
    }

    /** What the first Problem's lesson is read as, never the ring and the arrows it is drawn with. */
    private fun readsTheNextTile(words: String) {
        draw(first(SlideGame.problem()))
        assertThat(lesson()).isEqualTo(words)
    }

    @Test
    fun `a Problem's first lesson is read by what TalkBack reads of the page`() = readsTheNextTile(
        "The next tile is the first of those coming. A cell says when it would enter there.",
    )

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h800dp-xxhdpi")
    fun `a Problem's first lesson read in Italian`() = readsTheNextTile(
        "La prossima tessera è la prima di quelle in arrivo. Una casella dice quando entrerebbe lì.",
    )

    @Test
    @Config(qualifiers = "es-rES-w360dp-h800dp-xxhdpi")
    fun `a Problem's first lesson read in Spanish`() = readsTheNextTile(
        "La próxima ficha es la primera de las que llegan. Una casilla dice cuándo entraría allí.",
    )

    @Test
    fun `with no first game to say there is the rule, and its room alone`() {
        draw(SlideUiState.of(SlideGame.quotients()))
        compose.onNodeWithTag(SlideTags.RULE).assertIsDisplayed()
        compose.onNodeWithTag(PageTags.LESSON_BOX).assertDoesNotExist()
    }

    @Test
    fun `the keys do not move, whatever stands in the place, and a line goes before a lesson`() {
        val spent = SlideGame.spent(SlideGame.problem())
        draw(first(SlideGame.problem()))
        val keys = bounds(SlideTags.KEYS)
        give(first(Slide.undo(spent)))
        assertThat(lesson()).startsWith("You have one move more than the fewest.")
        assertThat(bounds(SlideTags.KEYS)).isEqualTo(keys)
        give(first(spent))
        compose.onNodeWithTag(SlideTags.LINE).assertIsDisplayed()
        compose.onNodeWithTag(PageTags.LESSON_BOX).assertDoesNotExist()
        assertThat(bounds(SlideTags.KEYS)).isEqualTo(keys)
    }

    @Test
    fun `the classic's keys do not move from its lessons to its rule, and a milestone goes before one`() {
        val opened = SlideGame.classicOn(256, 0, 2, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0)
        draw(first(SlideGame.classic()))
        val keys = bounds(SlideTags.KEYS)
        give(first(opened))
        assertThat(lesson()).isEqualTo("Two equal ones that meet become their sum. Then a new one enters.")
        assertThat(bounds(SlideTags.KEYS)).isEqualTo(keys)
        give(first(opened, note = Milestone.TILE_256))
        compose.onNodeWithTag(PageTags.milestone(Milestone.TILE_256.name)).assertIsDisplayed()
        compose.onNodeWithTag(PageTags.LESSON_BOX).assertDoesNotExist()
        assertThat(bounds(SlideTags.KEYS)).isEqualTo(keys)
        // Two have met: its lines are said, and the rule stands there from now on.
        give(first(SlideGame.corner(SlideGame.classic(), 40)))
        compose.onNodeWithTag(SlideTags.RULE).assertIsDisplayed()
        assertThat(bounds(SlideTags.KEYS)).isEqualTo(keys)
    }

    @Test
    fun `a question and a game over have no lesson`() {
        assertThat(first(SlideGame.problem().along(1), asking = true).lesson).isNull()
        assertThat(first(SlideGame.solved(SlideGame.problem())).lesson).isNull()
        assertThat(first(Slide.seeTheWay(SlideGame.quotients())).lesson).isNull()
    }

    @Test
    fun `on a dark page`() {
        draw(first(SlideGame.problem()), dark = true)
        compose.assertAccessible()
        compose.writeScreenshot("first-slide-enters-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h800dp-xxhdpi", fontScale = 2f)
    fun `a first Problem at twice the text size`() {
        draw(first(SlideGame.problem()))
        compose.walkPage(hasTestTag(SlideTags.PAGE), "first-slide-problem-large-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w320dp-h640dp-xhdpi", fontScale = 2f)
    fun `a first board at twice the text size on a 320dp phone`() {
        draw(first(SlideGame.quotients().along(1)))
        compose.walkPage(hasTestTag(SlideTags.PAGE), "first-slide-quotients-large-320-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h1000dp-xhdpi")
    fun `on an open foldable`() {
        draw(first(SlideGame.day()))
        compose.walkPage(hasTestTag(SlideTags.PAGE), "first-slide-foldable")
    }

    private companion object {
        /** xxhdpi's pixels a dp. */
        const val DENSITY = 3f

        /** Two lines of 20dp and what the box keeps above and below them; half a dp for the pixels' rounding. */
        const val TWO_LINES = 60.5f
    }
}
