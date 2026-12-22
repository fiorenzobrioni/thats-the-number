package com.callbackdev.thatsthenumber.feature.lattice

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
import com.callbackdev.thatsthenumber.core.domain.game.LatticeLesson
import com.callbackdev.thatsthenumber.core.domain.game.LatticeLinesDue
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.model.Clash
import com.callbackdev.thatsthenumber.core.model.LatticeHint
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.spoken
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.clashing
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.filled
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.grid
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.put
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.solved
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * A first grid's lines drawn (PLANNING.md §4.17, §7.21): each in the rule's place, two lines at the most
 * on a 360dp phone in the three languages and on every number, the page no taller than it was and its
 * keys still; an answer, the help and a clash before them; at twice the text size and on an open foldable.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w360dp-h800dp-xxhdpi")
class FirstLatticeScreenTest {
    @get:Rule val compose = createComposeRule()

    private var shown by mutableStateOf<LatticeUiState?>(null)

    private fun draw(state: LatticeUiState, dark: Boolean = false) {
        shown = state
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) { shown?.let { LatticeScreen(it, LatticeActions()) } }
        }
    }

    private fun give(state: LatticeUiState) {
        shown = state
        compose.waitForIdle()
    }

    private fun first(
        game: LatticeState,
        chosen: Int? = null,
        notesOn: Boolean = false,
        answer: LatticeSaying.Answer? = null,
        due: LatticeLinesDue = NONE_SOLVED,
    ) = LatticeUiState.of(game, chosen = chosen, notesOn = notesOn, answer = answer, due = due)

    private fun bounds(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode().boundsInRoot

    /** Where the page's content ends, in dp, on a window with no bars. */
    private fun foot(): Float = bounds(LatticeTags.START_AGAIN).bottom / DENSITY

    private fun lesson(): String = compose.onNodeWithTag(PageTags.LESSON_BOX).fetchSemanticsNode()
        .config[SemanticsProperties.ContentDescription].single()

    /** A first grid of [number] at each moment that asks for a lesson: a cell, the sign, a number set, four, Notes. */
    private fun moments(number: Int): List<LatticeUiState> {
        val start = grid(number, LatticeLadder.levels(number).last(), 0)
        return listOf(
            first(start),
            first(start, chosen = 0),
            first(start.filled(1), chosen = 0),
            first(start.filled(4), chosen = 0),
            first(start, chosen = 0, notesOn = true),
        )
    }

    /**
     * Every lesson within two lines, on the grid of every number; the grid of 36, the tallest page, as
     * tall as it was; and the keys still from one lesson to the next.
     */
    private fun holds(language: String) {
        draw(LatticeUiState.of(grid(8, Level.BASE, 0)))
        val taller = mutableListOf<String>()
        var tallest = 0f
        for (number in LatticeLadder.NUMBERS) {
            val moments = moments(number)
            val asked = if (number == 8) LatticeLesson.entries - LatticeLesson.SILENT else LatticeLesson.entries
            assertThat(moments.mapNotNull { it.lesson }.toSet()).containsExactlyElementsIn(asked)
            give(moments.first())
            val keys = bounds(LatticeTags.KEYS)
            for (moment in moments) {
                give(moment)
                val lesson = checkNotNull(moment.lesson)
                if (bounds(PageTags.LESSON_BOX).height / DENSITY > TWO_LINES) taller += "$number $lesson"
                assertWithMessage("$number, $lesson").that(bounds(LatticeTags.KEYS)).isEqualTo(keys)
                tallest = maxOf(tallest, foot())
                if (number == 6 || number == 36) {
                    compose.assertAccessible()
                    compose.writeScreenshot("first-lattice-$number-${lesson.name.lowercase()}-$language")
                }
            }
        }
        assertWithMessage("the lessons taller than two lines").that(taller).isEmpty()
        assertWithMessage("the tallest page").that(tallest).isAtMost(752.5f)
    }

    @Test
    fun `every lesson in two lines on every number, and the 36 as tall as it was`() = holds("en")

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h800dp-xxhdpi")
    fun `every lesson in two lines, in Italian`() = holds("it")

    @Test
    @Config(qualifiers = "es-rES-w360dp-h800dp-xxhdpi")
    fun `every lesson in two lines, in Spanish`() = holds("es")

    @Test
    fun `the sign's lesson is drawn for the eye and read by what each cell says`() {
        draw(first(grid(8, Level.BASE, 0), chosen = 0))
        assertThat(lesson()).isEqualTo(
            "Each cell says which neighbour divides which. 1 divides them all, and all divide 8: start with those.",
        )
        compose.onNodeWithTag(LatticeTags.RULE).assertDoesNotExist()
        // At rest as the page is drawn: the voice says nothing of it.
        assertThat(compose.spoken()).isNull()
        compose.assertAccessible()
        compose.writeScreenshot("first-lattice-8-sign")
    }

    @Test
    fun `after a grid of 8 the silent border's alone, then the rule, and the keys do not move`() {
        val start = grid(6, Level.BASE, 0)
        draw(first(start, due = EIGHT_SOLVED))
        assertThat(lesson()).isEqualTo("Where there is no sign, neither divides the other: 2 and 3, for example.")
        val keys = bounds(LatticeTags.KEYS)
        give(first(start.filled(1), due = EIGHT_SOLVED))
        compose.onNodeWithTag(LatticeTags.RULE).assertIsDisplayed()
        compose.onNodeWithTag(PageTags.LESSON_BOX).assertDoesNotExist()
        assertThat(bounds(LatticeTags.KEYS)).isEqualTo(keys)
    }

    @Test
    fun `whatever answers a touch goes before a lesson, and the keys do not move`() {
        val start = grid(12, Level.BASE, 0)
        val (cell, divisor) = start.clashing<Clash.Twice>()
        draw(first(start))
        val keys = bounds(LatticeTags.KEYS)
        for (state in listOf(
            first(start, answer = LatticeSaying.ChooseFirst),
            first(start.put(cell, divisor), chosen = cell),
            Lattice.help(start).let { first(it, chosen = (it.hint as LatticeHint.Next).cell) },
        )) {
            assertThat(state.lesson).isNull()
            give(state)
            compose.onNodeWithTag(LatticeTags.LINE).assertIsDisplayed()
            compose.onNodeWithTag(PageTags.LESSON_BOX).assertDoesNotExist()
            assertThat(bounds(LatticeTags.KEYS)).isEqualTo(keys)
        }
    }

    @Test
    fun `a question and a grid solved have no lesson, and past them there is none`() {
        val start = grid(12, Level.BASE, 0)
        assertThat(LatticeUiState.of(start.filled(1), asking = true, due = NONE_SOLVED).lesson).isNull()
        assertThat(first(start.solved()).lesson).isNull()
        assertThat(LatticeUiState.of(start).lesson).isNull()
    }

    @Test
    fun `on a dark page`() {
        draw(first(grid(12, Level.BASE, 0).filled(2), chosen = 3), dark = true)
        compose.assertAccessible()
        compose.writeScreenshot("first-lattice-silent-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h800dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size`() {
        draw(first(grid(36, Level.BASE, 0), chosen = 0))
        compose.walkPage(hasTestTag(LatticeTags.PAGE), "first-lattice-36-large-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w320dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size on a 320dp phone`() {
        draw(first(grid(8, Level.BASE, 0).filled(1), chosen = 0))
        compose.walkPage(hasTestTag(LatticeTags.PAGE), "first-lattice-8-large-320-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h1000dp-xhdpi")
    fun `on an open foldable`() {
        draw(first(grid(8, Level.BASE, 0)))
        compose.walkPage(hasTestTag(LatticeTags.PAGE), "first-lattice-8-foldable")
    }

    private companion object {
        val NONE_SOLVED = LatticeLinesDue.of(emptySet())
        val EIGHT_SOLVED = LatticeLinesDue.of(setOf(8))

        /** xxhdpi's pixels a dp. */
        const val DENSITY = 3f

        /** Two lines of 20dp and what the box keeps above and below them; half a dp for the pixels' rounding. */
        const val TWO_LINES = 60.5f
    }
}
