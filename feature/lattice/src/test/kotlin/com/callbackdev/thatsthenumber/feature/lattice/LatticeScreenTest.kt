package com.callbackdev.thatsthenumber.feature.lattice

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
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
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags
import com.callbackdev.thatsthenumber.core.designsystem.share.PictureShape
import com.callbackdev.thatsthenumber.core.designsystem.share.PictureSpec
import com.callbackdev.thatsthenumber.core.designsystem.share.ResultPicture
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeSpot
import com.callbackdev.thatsthenumber.core.model.Clash
import com.callbackdev.thatsthenumber.core.model.LatticeHint
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.LatticeReason
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.almost
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.clashing
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.filled
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.grid
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.noted
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.open
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.put
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.quietlyWrong
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.solved
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The Lattice's grid drawn from its states (PLANNING.md §7.28): a number of each shape as it opens, the
 * cell chosen, the notes of both hands, every clash, the help and the check, the question, a grid full
 * and one solved, its end, what comes next and what is shared; the touch and a keyboard; in the three languages, dark, on a 320dp and a 360dp phone,
 * at twice the text size and on an open foldable.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w360dp-h800dp-xxhdpi")
class LatticeScreenTest {
    @get:Rule val compose = createComposeRule()

    private val touched = mutableListOf<String>()

    private val actions = LatticeActions(
        onBack = { touched += "back" },
        onCell = { touched += "cell $it" },
        onStep = { touched += "step $it" },
        onDivisor = { touched += "divisor $it" },
        onUndo = { touched += "undo" },
        onClear = { touched += "clear" },
        onNotes = { touched += "notes" },
        onHelp = { touched += "help" },
        onCheck = { touched += "check" },
        onAskAgain = { touched += "ask again" },
        onStartAgain = { touched += "start again" },
        onKeep = { touched += "keep" },
        onNext = { touched += "next" },
        onPractice = { touched += "practice" },
    )

    private var shown by mutableStateOf<LatticeUiState?>(null)

    private fun draw(state: LatticeUiState, dark: Boolean = false) {
        shown = state
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) { shown?.let { LatticeScreen(it, actions) } }
        }
    }

    /** Where the page's content ends, in dp, on a window with no bars. */
    private fun foot(): Float =
        compose.onNodeWithTag(LatticeTags.START_AGAIN).fetchSemanticsNode().boundsInRoot.bottom / DENSITY

    private fun read(tag: String): String =
        compose.onNodeWithTag(tag).fetchSemanticsNode().config[SemanticsProperties.ContentDescription].single()

    private fun clashed(state: LatticeState, set: Pair<Int, Int>): LatticeUiState =
        LatticeUiState.of(state.put(set.first, set.second), chosen = set.first)

    // -- As it opens ----------------------------------------------------------------------------

    @Test
    fun `a grid as it opens, its page within a phone's height`() {
        draw(LatticeUiState.of(grid()))
        compose.onNodeWithContentDescription("Lattice · 12 · Intermediate · Grid 7").assertIsDisplayed()
        compose.onNodeWithTag(LatticeTags.FILL).assertTextEquals("36 to fill")
        compose.onNodeWithTag(LatticeTags.RULE).assertContentDescriptionEquals(
            "Each divisor of 12 stands once in every row and column. The sign looks at the one that divides: " +
                "2 divides 12. No sign: neither divides the other.",
        )
        compose.onNodeWithText("2\u00A0<\u00A012", substring = true).assertIsDisplayed()
        compose.onNodeWithTag(LatticeTags.UNDO).assertIsEnabled()
        compose.onNodeWithTag(LatticeTags.START_AGAIN).assertIsNotEnabled()
        compose.onNodeWithTag(LatticeTags.NOTES).assertIsOff()
        compose.assertAccessible()
        compose.writeScreenshot("lattice-12-start")
        assertWithMessage("the page's height").that(foot()).isAtMost(728.5f)
    }

    @Test
    fun `a grid of 8 speaks of no border without a sign`() {
        draw(LatticeUiState.of(grid(8, Level.BASE, 2)))
        compose.onNodeWithTag(LatticeTags.RULE).assertContentDescriptionEquals(
            "Each divisor of 8 stands once in every row and column. The sign looks at the one that divides: " +
                "2 divides 8.",
        )
        compose.assertAccessible()
        compose.writeScreenshot("lattice-8-start")
        // Its rule takes three lines in English, and two in Italian: 646dp there.
        assertThat(foot()).isAtMost(666.5f)
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h800dp-xxhdpi")
    fun `a grid of 8 in Italian`() {
        draw(LatticeUiState.of(grid(8, Level.BASE, 2)))
        compose.assertAccessible()
        compose.writeScreenshot("lattice-8-start-it")
        assertThat(foot()).isAtMost(646.5f)
    }

    @Test
    fun `every number as it opens, its keys in its own shape`() {
        draw(LatticeUiState.of(grid(8, Level.BASE, 0)))
        for (number in LatticeLadder.NUMBERS) {
            shown = LatticeUiState.of(grid(number, Level.BASE, 0))
            compose.waitForIdle()
            compose.assertAccessible()
            compose.writeScreenshot("lattice-$number-opens")
        }
    }

    @Test
    fun `an advanced 36 stands whole on a phone between its bars`() {
        draw(LatticeUiState.of(LatticeGame.withGiven().filled(20), chosen = 40))
        compose.assertAccessible()
        compose.writeScreenshot("lattice-36-middle")
        assertThat(foot()).isAtMost(752.5f)
    }

    // -- The cells ------------------------------------------------------------------------------

    @Test
    fun `the cell chosen, its row, its column and every one with its number`() {
        val state = grid().filled(15)
        val chosen = state.numbers.indexOf(12)
        draw(LatticeUiState.of(state, chosen = chosen))
        compose.onNodeWithTag(LatticeTags.cell(chosen)).assertIsSelected()
        assertThat(read(LatticeTags.cell(chosen))).startsWith("Row 1, column 4: 12. ")
        compose.assertAccessible()
        compose.writeScreenshot("lattice-12-chosen")
    }

    @Test
    fun `a number given chosen, and one that clashes`() {
        val state = grid(30, Level.ADVANCED, 4)
        val given = state.grid.given.first()
        val number = state.grid.solution[given]
        val cell = state.open().first { it / 8 == given / 8 }
        draw(LatticeUiState.of(state.put(cell, number), chosen = cell))
        assertThat(read(LatticeTags.cell(given))).contains("$number, given, to look at again.")
        compose.writeScreenshot("lattice-30-given-clash")
        shown = LatticeUiState.of(state.filled(12), chosen = given)
        compose.waitForIdle()
        compose.onNodeWithTag(LatticeTags.cell(given)).assertIsSelected()
        compose.assertAccessible()
        compose.writeScreenshot("lattice-30-given")
    }

    @Test
    fun `notes by hand, the keys writing them`() {
        val state = grid().filled(6).noted(8)
        draw(LatticeUiState.of(state, chosen = state.open().first(), notesOn = true))
        compose.onNodeWithTag(LatticeTags.NOTES).assertIsOn()
        assertThat(read(LatticeTags.key(6))).isEqualTo("Note 6")
        compose.assertAccessible()
        compose.writeScreenshot("lattice-12-notes")
    }

    @Test
    fun `notes on a grid of 8`() {
        val state = grid(8, Level.BASE, 2).filled(5).noted(6)
        draw(LatticeUiState.of(state, chosen = state.open()[1], notesOn = true))
        compose.writeScreenshot("lattice-8-notes")
    }

    @Test
    fun `the app's notes on a grid of 24 and of 36, as dots`() {
        val state = grid(24, Level.ADVANCED, 3).filled(14)
        draw(LatticeUiState.of(state, chosen = state.open().first(), writer = LatticeNotes.APP))
        val read = read(LatticeTags.cell(state.open().first()))
        assertThat(read).containsMatch("empty, notes? [\\d, ]+( and \\d+)?\\. ")
        compose.assertAccessible()
        compose.writeScreenshot("lattice-24-app")
        val large = LatticeGame.withGiven().filled(23)
        shown = LatticeUiState.of(large, chosen = large.open().first(), writer = LatticeNotes.APP)
        compose.waitForIdle()
        compose.writeScreenshot("lattice-36-app")
    }

    // -- What is said ---------------------------------------------------------------------------

    @Test
    fun `a number twice in a line, marked and said`() {
        val state = grid().filled(8)
        draw(clashed(state, state.clashing<Clash.Twice>()))
        val line = compose.onNodeWithTag(LatticeTags.LINE).fetchSemanticsNode().config[SemanticsProperties.Text]
        assertThat(line.single().text).containsMatch("^\\d+ is already in this (row|column)\\.$")
        compose.assertAccessible()
        compose.writeScreenshot("lattice-12-twice")
    }

    @Test
    fun `two numbers the sign does not allow`() {
        val state = grid().filled(8)
        draw(clashed(state, state.clashing<Clash.Sign>()))
        compose.onNodeWithText("The sign says that ", substring = true).assertIsDisplayed()
        compose.writeScreenshot("lattice-12-sign")
    }

    @Test
    fun `two numbers that a border without a sign does not allow`() {
        val state = grid(12, Level.INTERMEDIATE, 0).filled(8)
        draw(clashed(state, state.clashing<Clash.NoSign>()))
        compose.onNodeWithText("There is no sign here, and ", substring = true).assertIsDisplayed()
        compose.writeScreenshot("lattice-12-no-sign")
    }

    @Test
    fun `the help, its cell chosen and the cells that led there`() {
        val state = LatticeGame.helped(12, Level.ADVANCED) {
            ((it.hint as? LatticeHint.Next)?.after as? LatticeReason.Group)?.cells?.size == 2
        }
        val hint = state.hint as LatticeHint.Next
        draw(LatticeUiState.of(state, chosen = hint.cell))
        compose.onNodeWithText("Two cells of a ", substring = true).assertIsDisplayed()
        compose.onNodeWithTag(LatticeTags.HELP).assertTextEquals("Set it")
        compose.assertAccessible()
        compose.writeScreenshot("lattice-12-help-group")
        // Another cell chosen since: "here" would be another place, so the line goes, and the help is asked anew.
        shown = LatticeUiState.of(state, chosen = state.open().first { it != hint.cell })
        compose.waitForIdle()
        compose.onNodeWithTag(LatticeTags.RULE).assertIsDisplayed()
        compose.onNodeWithTag(LatticeTags.HELP).assertTextEquals("Help")
    }

    @Test
    fun `a check that finds a wrong number, and one that finds none`() {
        val wrong = Lattice.check(LatticeGame.withGiven().filled(30).quietlyWrong())
        draw(LatticeUiState.of(wrong))
        compose.onNodeWithTag(LatticeTags.LINE).assertTextEquals("One number to look at again: it is marked.")
        compose.writeScreenshot("lattice-36-check")
        shown = LatticeUiState.of(grid().filled(5), answer = LatticeSaying.RightSoFar)
        compose.waitForIdle()
        compose.onNodeWithTag(LatticeTags.LINE).assertTextEquals("All right so far.")
    }

    @Test
    fun `whatever is said, the keys stay where they are`() {
        val state = grid(12, Level.ADVANCED, 1).filled(8)
        draw(LatticeUiState.of(state))
        val keys = compose.onNodeWithTag(LatticeTags.KEYS).fetchSemanticsNode().boundsInRoot
        for (saying in sayingsOf(12, Level.ADVANCED)) {
            shown = LatticeUiState.of(state).copy(line = saying)
            compose.waitForIdle()
            assertWithMessage("$saying").that(compose.onNodeWithTag(LatticeTags.KEYS).fetchSemanticsNode().boundsInRoot)
                .isEqualTo(keys)
        }
    }

    @Test
    fun `a grid full that clashes says so, and one solved is seen whole`() {
        val solved = grid().solved()
        val last = solved.moves.last().cell
        val wrong = grid().almost().put(last, solved.grid.solution.first { it != solved.grid.solution[last] })
        draw(LatticeUiState.of(wrong, chosen = last))
        compose.onNodeWithTag(LatticeTags.FILL).assertTextEquals("Full, but something clashes")
        compose.writeScreenshot("lattice-12-full")
        val board = compose.onNodeWithTag(LatticeTags.BOARD).fetchSemanticsNode().boundsInRoot
        shown = LatticeUiState.of(solved, chosen = last)
        compose.waitForIdle()
        compose.onNodeWithTag(LatticeTags.KEYS).assertDoesNotExist()
        assertThat(compose.onNodeWithTag(LatticeTags.BOARD).fetchSemanticsNode().boundsInRoot).isEqualTo(board)
        compose.assertAccessible()
        compose.writeScreenshot("lattice-12-solved")
    }

    @Test
    fun `the question before a grid is begun again`() {
        draw(LatticeUiState.of(grid().filled(9), asking = true))
        compose.onNodeWithText("Start this grid again?").assertIsDisplayed()
        compose.onNodeWithTag(LatticeTags.KEYS).assertDoesNotExist()
        compose.assertAccessible()
        compose.writeScreenshot("lattice-12-question")
        compose.onNodeWithTag(PageTags.LEAVE_YES).performClick()
        compose.onNodeWithTag(PageTags.LEAVE_NO).performClick()
        assertThat(touched).containsExactly("start again", "keep").inOrder()
    }

    // -- The end --------------------------------------------------------------------------------

    private fun end(
        game: LatticeState,
        practice: Boolean = false,
        milestones: List<Milestone> = emptyList(),
        solved: Set<LatticeSpot> = emptySet(),
    ) = LatticeUiState.of(
        game,
        practice = practice,
        milestones = milestones,
        next = LatticeLadder.next(LatticeSpot(game.grid.number, game.grid.level, game.grid.place), solved),
    )

    /** Every grid of [levels] of a number. */
    private fun all(number: Int, vararg levels: Level): Set<LatticeSpot> = levels.flatMap { level ->
        List(LatticeLadder.grids(number, level)) { LatticeSpot(number, level, it) }
    }.toSet()

    private fun walkEnd(name: String) = compose.walkPage(hasTestTag(LatticeTags.PAGE), name, maxScreens = 30)

    @Test
    fun `solved, the end under the grid, its figure and what comes next`() {
        draw(end(grid().solved(), milestones = listOf(Milestone.HUNDRED_GRIDS)))
        compose.onNodeWithText("The lattice is whole.").assertExists()
        compose.onNodeWithText("Solved without help.").performScrollTo().assertIsDisplayed()
        assertThat(read(LatticeTags.FIGURE)).isEqualTo("The divisors of 12, each joined to its multiples.")
        compose.onNodeWithText(
            "Each line joins a number to its next multiples. 2 and 3 are not joined: neither divides the other.",
        ).performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag(PageTags.milestone(Milestone.HUNDRED_GRIDS.name)).assertExists()
        compose.onNodeWithTag(PageTags.NEXT_ONWARD).performScrollTo().assert(hasText("Next: grid 8")).performClick()
        compose.onNodeWithTag(PageTags.NEXT_PRACTICE).performScrollTo()
            .assert(hasText("Play it again, as practice")).performClick()
        assertThat(touched).containsExactly("next", "practice").inOrder()
        walkEnd("lattice-12-end")
    }

    @Test
    fun `the figure of every number`() {
        draw(end(grid(8, Level.BASE, 0).solved()))
        compose.onNodeWithText(
            "Each line joins a number to its next multiples. " +
                "Here they all stand in line: each divides the ones after it.",
        ).assertExists()
        for (number in LatticeLadder.NUMBERS) {
            shown = end(grid(number, LatticeLadder.levels(number).first(), 0).solved())
            compose.waitForIdle()
            compose.onNodeWithTag(LatticeTags.FIGURE).performScrollTo()
            compose.waitForIdle()
            compose.assertAccessible()
            compose.writeScreenshot("lattice-$number-figure")
        }
    }

    @Test
    fun `the next grid names its level or its number when they change, and with none left there is no button`() {
        val last = LatticeLadder.grids(12, Level.BASE) - 1
        val game = grid(12, Level.BASE, last).solved()
        draw(end(game, solved = all(12, Level.BASE)))
        compose.onNodeWithTag(PageTags.NEXT_ONWARD).assert(hasText("Next: Intermediate, grid 1"))
        shown = end(game, solved = all(12, Level.BASE, Level.INTERMEDIATE, Level.ADVANCED))
        compose.waitForIdle()
        compose.onNodeWithTag(PageTags.NEXT_ONWARD).assert(hasText("Next: 18, grid 1"))
        val whole = LatticeLadder.NUMBERS.flatMap { all(it, *LatticeLadder.levels(it).toTypedArray()) }.toSet()
        shown = end(game, solved = whole)
        compose.waitForIdle()
        compose.onNodeWithTag(PageTags.NEXT_ONWARD).assertDoesNotExist()
        compose.onNodeWithTag(PageTags.NEXT_PRACTICE).assertExists()
    }

    @Test
    fun `helps are counted, and a practice says what it keeps and is not shared`() {
        val once = Lattice.help(grid(18, Level.BASE, 2)).solved()
        draw(end(once))
        compose.onNodeWithText("Solved with one help.").assertExists()
        compose.onNodeWithTag(PageTags.SHARE).assertExists()
        shown = end(Lattice.help(Lattice.help(grid(18, Level.BASE, 2)).filled(1)).solved(), practice = true)
        compose.waitForIdle()
        compose.onNodeWithText("Solved with 2 helps.").assertExists()
        compose.onNodeWithText("Practice: the grid keeps its first result.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag(PageTags.SHARE).assertDoesNotExist()
        compose.assertAccessible()
        compose.writeScreenshot("lattice-18-practice")
    }

    @Test
    fun `Share the result opens its picture and its text`() {
        draw(end(LatticeGame.withGiven().solved()))
        compose.onNodeWithTag(PageTags.SHARE).performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("The grid as it begins, without its solution.").assertExists()
        compose.onNodeWithContentDescription("The picture to share: the grid as it begins, without its solution.")
            .assertExists()
        compose.onNodeWithTag(PageTags.SHARE_PICTURE).assertExists()
        compose.onNodeWithTag(PageTags.SHARE_TEXT).assertExists()
        compose.writeScreenshot("lattice-share")
    }

    @Test
    fun `what is shared, its words, its given cells and its signs, and none of its numbers`() {
        val games = listOf(
            LatticeGame.withGiven().solved(),
            Lattice.help(grid(8, Level.BASE, 2)).solved(),
            grid(24, Level.INTERMEDIATE, 0).solved(),
        )
        var texts = emptyList<String>()
        lateinit var specs: List<PictureSpec>
        var which by mutableIntStateOf(0)
        compose.setContent {
            ThatsTheNumberTheme {
                texts = games.map { shareText(it) }
                specs = games.map { pictureSpec(it) }
                Image(
                    ResultPicture.draw(LocalContext.current, specs[which]).asImageBitmap(),
                    null,
                    Modifier.fillMaxWidth(),
                )
            }
        }
        for (game in games.indices) {
            which = game
            compose.waitForIdle()
            compose.writeScreenshot("lattice-picture-$game")
        }
        assertThat(texts.take(2)).containsExactly(
            "That’s The Number · Lattice · 36 · Advanced · Grid 7\nSolved without help",
            "That’s The Number · Lattice · 8 · Base · Grid 3\nSolved with one help",
        ).inOrder()
        assertThat(specs[0].line).isEqualTo("Lattice · 36 · Advanced · Grid 7")
        assertThat(specs[0].date).isNull()
        assertThat(specs[0].score).isEqualTo("Solved without help")
        for ((game, spec) in games.zip(specs)) {
            val shape = spec.shape as PictureShape.Lattice
            assertThat(shape.given).isEqualTo(game.grid.given)
            // Every sign's tip is toward the one of the two that divides, read off the solution.
            val solution = game.grid.solution
            for (sign in shape.signs) {
                val first = solution[sign.first]
                val second = solution[sign.first + if (sign.across) 1 else shape.side]
                val (divisor, multiple) = if (sign.divides) first to second else second to first
                assertWithMessage("$sign of ${game.grid}").that(multiple % divisor).isEqualTo(0)
            }
            val signed = shape.signs.map { it.first to it.across }.toSet()
            assertThat(signed).hasSize(shape.signs.size)
            for (cell in solution.indices) {
                for (across in listOf(true, false)) {
                    val beyond = if (across) cell % shape.side == shape.side - 1 else cell + shape.side >= solution.size
                    if (beyond || cell to across in signed) continue
                    val other = solution[cell + if (across) 1 else shape.side]
                    val (small, large) = listOf(solution[cell], other).sorted()
                    assertWithMessage("no sign from $cell, across $across").that(large % small).isNotEqualTo(0)
                }
            }
        }
    }

    @Test
    fun `the end on a dark page`() {
        draw(end(grid(30, Level.BASE, 4).solved()), dark = true)
        walkEnd("lattice-30-end-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h800dp-xxhdpi")
    fun `the end in Italian`() {
        val last = LatticeLadder.grids(12, Level.BASE) - 1
        draw(end(grid(12, Level.BASE, last).solved(), solved = all(12, Level.BASE)))
        compose.onNodeWithText("Il reticolo è completo.").assertExists()
        compose.onNodeWithTag(PageTags.NEXT_ONWARD).assert(hasText("Avanti: Intermedio, griglia 1"))
        compose.onNodeWithText("Rigiocala, per esercizio").assertExists()
        assertThat(read(LatticeTags.FIGURE)).isEqualTo("I divisori di 12, ognuno unito ai suoi multipli.")
        walkEnd("lattice-12-end-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w360dp-h800dp-xxhdpi")
    fun `the end in Spanish, a practice of 36`() {
        draw(end(LatticeGame.withGiven().solved(), practice = true))
        compose.onNodeWithText("Práctica: la cuadrícula conserva su primer resultado.").assertExists()
        walkEnd("lattice-36-end-es")
    }

    @Test
    @Config(qualifiers = "es-rES-w320dp-h640dp-xhdpi", fontScale = 2f)
    fun `the end at twice the text size on a 320dp phone`() {
        draw(end(LatticeGame.withGiven().solved(), milestones = listOf(Milestone.GREAT_LATTICE)))
        walkEnd("lattice-36-end-large-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h1000dp-xhdpi")
    fun `the end on an open foldable`() {
        draw(end(LatticeGame.withGiven().solved()))
        walkEnd("lattice-36-end-foldable")
    }

    // -- The hand -------------------------------------------------------------------------------

    @Test
    fun `every touch is asked of the model`() {
        draw(LatticeUiState.of(grid().filled(3), chosen = 0))
        for (tag in listOf(
            LatticeTags.cell(20),
            LatticeTags.key(6),
            LatticeTags.UNDO,
            LatticeTags.CLEAR,
            LatticeTags.NOTES,
            LatticeTags.HELP,
            LatticeTags.CHECK,
            LatticeTags.START_AGAIN,
            PageTags.BACK,
        )) {
            compose.onNodeWithTag(tag).performClick()
        }
        assertThat(touched).containsExactly(
            "cell 20",
            "divisor 6",
            "undo",
            "clear",
            "notes",
            "help",
            "check",
            "ask again",
            "back",
        ).inOrder()
    }

    @Test
    fun `a keyboard plays it, its digits the divisors by size`() {
        draw(LatticeUiState.of(grid()))
        compose.onRoot().performKeyInput {
            for (key in listOf(Key.DirectionRight, Key.DirectionDown, Key.DirectionLeft, Key.DirectionUp)) pressKey(key)
            for (key in listOf(Key.One, Key.Five, Key.NumPad6, Key.Seven, Key.N, Key.Backspace)) pressKey(key)
        }
        assertThat(touched).containsExactly(
            "step RIGHT",
            "step DOWN",
            "step LEFT",
            "step UP",
            "divisor 1",
            "divisor 6",
            "divisor 12",
            "notes",
            "clear",
        ).inOrder()
    }

    // -- What TalkBack reads --------------------------------------------------------------------

    @Test
    fun `a cell is read with all its borders`() {
        val state = grid(12, Level.INTERMEDIATE, 0)
        draw(LatticeUiState.of(state))
        val read = state.numbers.indices.map { read(LatticeTags.cell(it)) }
        read.forEachIndexed { cell, words ->
            val sides = listOf("on the right" to 5, "below" to 5, "on the left" to 0, "above" to 0)
            val at = listOf(cell % 6, cell / 6, cell % 6, cell / 6)
            sides.forEachIndexed { index, (side, edge) ->
                assertWithMessage(
                    "cell $cell: $words",
                ).that(words.contains("the one $side", ignoreCase = true)).isEqualTo(at[index] != edge)
            }
            assertThat(words).startsWith("Row ${cell / 6 + 1}, column ${cell % 6 + 1}: empty. ")
            assertThat(words).endsWith(".")
        }
        assertThat(read.joinToString(" ")).contains("neither divides the other")
    }

    // -- Languages, sizes and windows -----------------------------------------------------------

    @Test
    @Config(qualifiers = "it-w360dp-h800dp-xxhdpi")
    fun `in Italian`() {
        val state = LatticeGame.helped(12, Level.ADVANCED) {
            (it.hint as? LatticeHint.Next)?.after is LatticeReason.Group
        }
        draw(LatticeUiState.of(state, chosen = (state.hint as LatticeHint.Next).cell, practice = true))
        compose.onNodeWithTag(LatticeTags.HELP).assertTextEquals("Mettilo")
        compose.assertAccessible()
        compose.writeScreenshot("lattice-12-help-it")
        shown = LatticeUiState.of(grid(12, Level.ADVANCED, 0))
        compose.waitForIdle()
        compose.onNodeWithContentDescription("Reticolo · 12 · Avanzato · Griglia 1").assertIsDisplayed()
        compose.writeScreenshot("lattice-12-start-it")
        assertThat(foot()).isAtMost(728.5f)
    }

    @Test
    @Config(qualifiers = "es-w360dp-h800dp-xxhdpi")
    fun `in Spanish, the longest actions whole and the 36 within the phone`() {
        draw(LatticeUiState.of(LatticeGame.withGiven().filled(9)))
        compose.onNodeWithContentDescription("Retículo · 36 · Avanzado · Cuadrícula 7").assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("lattice-36-es")
        assertThat(foot()).isAtMost(752.5f)
        shown = LatticeUiState.of(LatticeGame.withGiven().filled(9), asking = true)
        compose.waitForIdle()
        compose.assertAccessible()
        compose.writeScreenshot("lattice-36-question-es")
    }

    @Test
    fun `on a dark page`() {
        val state = LatticeGame.withGiven().filled(23)
        draw(LatticeUiState.of(state, chosen = state.open().first(), writer = LatticeNotes.APP), dark = true)
        compose.assertAccessible()
        compose.writeScreenshot("lattice-36-app-dark")
        val small = grid().filled(8)
        shown = clashed(small, small.clashing<Clash.Sign>())
        compose.waitForIdle()
        compose.writeScreenshot("lattice-12-sign-dark")
        shown = LatticeUiState.of(small.noted(4), notesOn = true, chosen = 3)
        compose.waitForIdle()
        compose.writeScreenshot("lattice-12-notes-dark")
    }

    @Test
    @Config(qualifiers = "es-w320dp-h640dp-xhdpi")
    fun `on a 320dp phone`() {
        draw(LatticeUiState.of(grid().filled(9), chosen = 7))
        compose.walkPage(hasTestTag(LatticeTags.PAGE), "lattice-12-320-es")
    }

    @Test
    @Config(qualifiers = "it-w360dp-h800dp-xxhdpi", fontScale = 2f)
    fun `at twice the text size`() {
        draw(LatticeUiState.of(LatticeGame.withGiven().filled(9), chosen = 7))
        compose.walkPage(hasTestTag(LatticeTags.PAGE), "lattice-36-large-it")
    }

    @Test
    @Config(qualifiers = "es-w320dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size on a 320dp phone`() {
        draw(LatticeUiState.of(grid().filled(9), chosen = 7))
        compose.walkPage(hasTestTag(LatticeTags.PAGE), "lattice-12-large-320-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h1000dp-xhdpi")
    fun `on an open foldable the board stays 440dp wide, in the middle`() {
        draw(LatticeUiState.of(LatticeGame.withGiven().filled(20), chosen = 40))
        compose.walkPage(hasTestTag(LatticeTags.PAGE), "lattice-36-foldable")
        val board = compose.onNodeWithTag(LatticeTags.BOARD).fetchSemanticsNode().boundsInRoot
        assertThat(board.width / 2f).isWithin(1f).of(440f)
        assertThat(board.center.x / 2f).isWithin(1f).of(841 / 2f)
    }

    // -- The README's ---------------------------------------------------------------------------

    @Test
    @Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
    fun `a grid half filled, as the README shows it`() {
        val state = grid().filled(17).noted(5)
        draw(LatticeUiState.of(state, chosen = state.open().first()))
        compose.onNodeWithTag(LatticeTags.START_AGAIN).assertIsDisplayed()
        compose.writeScreenshot("lattice-readme")
    }

    @Test
    @Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
    fun `a grid's end, as the README shows it`() {
        draw(LatticeUiState.of(grid().solved(), next = LatticeSpot(12, Level.INTERMEDIATE, 7)))
        compose.onNodeWithTag(PageTags.NEXT_ONWARD).performScrollTo()
        compose.writeScreenshot("lattice-end-readme")
    }

    private companion object {
        /** xxhdpi's pixels a dp. */
        const val DENSITY = 3f
    }
}
