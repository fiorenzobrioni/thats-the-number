package com.callbackdev.thatsthenumber.feature.slide

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertContentDescriptionEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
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
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.swipe
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags
import com.callbackdev.thatsthenumber.core.designsystem.page.brokenAtDots
import com.callbackdev.thatsthenumber.core.designsystem.share.PictureShape
import com.callbackdev.thatsthenumber.core.designsystem.share.PictureSpec
import com.callbackdev.thatsthenumber.core.designsystem.share.ResultPicture
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.share.ShareText
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.QuotientsBoard
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.slide.SlideGame.play
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Slide's board drawn from its states (PLANNING.md §7.25): the four modes as they open and in the
 * middle, the moves spent, a board hopeless, a milestone and a power past the summit in the middle of
 * a classic, the questions, a game over; the swipe, the keys and a keyboard; in the three languages,
 * dark, on a 320dp and a 360dp phone, at twice the text size and on an open foldable.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w360dp-h800dp-xxhdpi")
class SlideScreenTest {
    @get:Rule val compose = createComposeRule()

    private val touched = mutableListOf<String>()

    private val actions = SlideActions(
        onBack = { touched += "back" },
        onPush = { touched += "push $it" },
        onUndo = { touched += "undo" },
        onStartAgain = { touched += "start again" },
        onSeeTheWay = { touched += "see the way" },
        onNewGame = { touched += "new game" },
        onLevel = { touched += "level $it" },
        onLeave = { touched += "leave" },
        onKeep = { touched += "keep" },
        onPractice = { touched += "practice" },
        onAnother = { touched += "another" },
    )

    private fun draw(state: SlideUiState, dark: Boolean = false) {
        compose.setContent { ThatsTheNumberTheme(darkTheme = dark) { SlideScreen(state, actions) } }
    }

    /** The day's Advanced Problem, two pushes in. */
    private fun problemUnderWay(): SlideUiState {
        val game = SlideGame.problem()
        return SlideUiState.of(game.play(*game.setup.way!!.take(2).toTypedArray()))
    }

    private fun classicUnderWay(pushes: Int = 330) = SlideGame.corner(SlideGame.classic(), pushes)

    // -- The four modes -------------------------------------------------------------------------

    @Test
    fun `the day's Problem as it opens, its page within a phone's height`() {
        val game = SlideGame.problem()
        draw(SlideUiState.of(game))
        compose.onNodeWithContentDescription("Slide · Problem · Advanced · #28").assertIsDisplayed()
        val counts = SlideCounts.of(game) as SlideCounts.Problem
        compose.onNodeWithContentDescription(
            "Make ${counts.goal}. Moves 0 of 10; it can be done in 9.",
        ).assertIsDisplayed()
        compose.onNodeWithTag(SlideTags.RULE).assertIsDisplayed()
        compose.onNodeWithTag(SlideTags.UNDO).assertIsNotEnabled()
        compose.onNodeWithTag(SlideTags.START_AGAIN).assertIsNotEnabled()
        compose.onNodeWithTag(SlideTags.SEE_WAY).assertIsEnabled()
        compose.assertAccessible()
        compose.writeScreenshot("slide-problem")
        // Nothing scrolls on a phone 800dp high: the foot's margin is inside it (§7.25).
        val foot = compose.onNodeWithTag(SlideTags.SEE_WAY).fetchSemanticsNode().boundsInRoot.bottom / DENSITY
        assertWithMessage("the page's height, its foot's margin with it").that(foot + 24f).isAtMost(777f)
    }

    @Test
    fun `a Problem in the middle, its tile to come read where it would enter`() {
        val page = problemUnderWay()
        draw(page)
        val entry = page.entries.first()
        val read = compose.onNodeWithTag(SlideTags.cell(entry.cell)).fetchSemanticsNode().config
            .let { it[SemanticsProperties.ContentDescription].single() }
        assertThat(read).contains("The next ${entry.value} enters here after a push ")
        compose.onNodeWithTag(SlideTags.UNDO).assertIsEnabled()
        compose.assertAccessible()
        compose.writeScreenshot("slide-problem-under-way")
    }

    @Test
    fun `a Problem on a dark page`() {
        draw(problemUnderWay(), dark = true)
        compose.writeScreenshot("slide-problem-dark")
    }

    @Test
    fun `a Problem with its moves spent says it in the rule's place, and nothing moves`() {
        val spent = SlideGame.spent(SlideGame.problem())
        draw(SlideUiState.of(spent))
        val goal = (SlideCounts.of(spent) as SlideCounts.Problem).goal
        compose.onNodeWithTag(SlideTags.LINE)
            .assertTextEquals("The moves are spent, and no $goal. Undo, start again, or see the way.")
        compose.onNodeWithTag(SlideTags.RULE).assertDoesNotExist()
        compose.assertAccessible()
        compose.writeScreenshot("slide-problem-spent")
    }

    @Test
    fun `the day's Quotients`() {
        val game = SlideGame.quotients()
        draw(SlideUiState.of(game))
        compose.onNodeWithContentDescription("Slide · Quotients · Advanced · #28").assertIsDisplayed()
        compose.onNodeWithText("Tiles 10 · Moves 0 · Fewest ${game.setup.fewest}".brokenAtDots()).assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("slide-quotients")
    }

    @Test
    fun `a Quotients board that can no longer be emptied`() {
        draw(SlideUiState.of(SlideGame.quotientsOn(12, 0, 5, 0, 0, 3, 0, 0, 0, 0, 64, 0, 0, 8, 0, 1)))
        compose.onNodeWithText("This board can no longer be emptied. Undo, or start again.").assertIsDisplayed()
        compose.writeScreenshot("slide-quotients-hopeless")
    }

    @Test
    fun `Make the 256 has no action and its own counts`() {
        val game = SlideGame.corner(SlideGame.day(), 87)
        draw(SlideUiState.of(game))
        compose.onNodeWithContentDescription("Slide · Make the 256 · #28").assertIsDisplayed()
        compose.onNodeWithText("Moves ${game.moves} · Highest ${game.top}".brokenAtDots()).assertIsDisplayed()
        compose.onNodeWithTag(SlideTags.UNDO).assertDoesNotExist()
        compose.onNodeWithTag(SlideTags.NEW_GAME).assertDoesNotExist()
        compose.assertAccessible()
        compose.writeScreenshot("slide-day")
    }

    @Test
    fun `a practice and a free one say so`() {
        draw(SlideUiState.of(SlideGame.day(), practice = true))
        compose.onNodeWithContentDescription("Slide · Make the 256 · #28 · practice").assertIsDisplayed()
        compose.writeScreenshot("slide-day-practice")
    }

    @Test
    fun `a free Problem has no levels over it`() {
        draw(SlideUiState.of(SlideGame.free(SlideMode.PROBLEM)))
        compose.onNodeWithContentDescription("Slide · Problem · Base · Free").assertIsDisplayed()
        compose.onNodeWithTag(PageTags.level(Level.BASE)).assertDoesNotExist()
        compose.assertAccessible()
        compose.writeScreenshot("slide-problem-free")
    }

    // -- The classic ----------------------------------------------------------------------------

    @Test
    fun `a classic of hundreds of pushes`() {
        val game = classicUnderWay()
        draw(SlideUiState.of(game))
        compose.onNodeWithContentDescription("Slide · Classic").assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("slide-classic")
    }

    @Test
    fun `a milestone in the middle of a game is said in the line's place, and the keys do not move`() {
        var state by mutableStateOf(SlideUiState.of(classicUnderWay(200)))
        compose.setContent { ThatsTheNumberTheme { SlideScreen(state, actions) } }
        compose.waitForIdle()
        val keys = compose.onNodeWithTag(SlideTags.KEYS).fetchSemanticsNode().boundsInRoot
        for (milestone in listOf(Milestone.TILE_256, Milestone.TILE_512, Milestone.TILE_1024, Milestone.TILE_2048)) {
            state = state.copy(note = milestone)
            compose.waitForIdle()
            compose.onNodeWithTag(PageTags.milestone(milestone.name)).assertIsDisplayed()
            assertThat(compose.onNodeWithTag(SlideTags.KEYS).fetchSemanticsNode().boundsInRoot).isEqualTo(keys)
        }
        state = state.copy(note = Milestone.TILE_256)
        compose.assertAccessible()
        compose.writeScreenshot("slide-classic-milestone")
        state = state.copy(note = null, line = SlideLine.Summit(4096))
        compose.waitForIdle()
        compose.onNodeWithText("4096: past the summit.").assertIsDisplayed()
        assertThat(compose.onNodeWithTag(SlideTags.KEYS).fetchSemanticsNode().boundsInRoot).isEqualTo(keys)
    }

    @Test
    fun `the line takes the rule's place and the keys do not move, in every puzzle`() {
        val spent = SlideGame.spent(SlideGame.problem())
        var state by mutableStateOf(SlideUiState.of(Slide.undo(spent)))
        compose.setContent { ThatsTheNumberTheme { SlideScreen(state, actions) } }
        compose.waitForIdle()
        val keys = compose.onNodeWithTag(SlideTags.KEYS).fetchSemanticsNode().boundsInRoot
        state = SlideUiState.of(spent)
        compose.waitForIdle()
        assertThat(compose.onNodeWithTag(SlideTags.KEYS).fetchSemanticsNode().boundsInRoot).isEqualTo(keys)
    }

    @Test
    fun `tiles past the summit`() {
        val game = SlideGame.classicOn(
            2, 4, 8, 16, 256, 128, 64, 32, 512, 1024, 2048, 4096, 0, 0, 2, 131072,
            score = 1_234_567,
        )
        draw(SlideUiState.of(game), dark = true)
        compose.onNodeWithText("Score 1,234,567 · Highest 131072".brokenAtDots()).assertIsDisplayed()
        compose.writeScreenshot("slide-classic-summit-dark")
    }

    @Test
    fun `a new classic asked over one under way`() {
        val game = classicUnderWay()
        draw(SlideUiState.of(game, asking = true))
        compose.onNodeWithText("End this game?").assertIsDisplayed()
        compose.onNodeWithTag(SlideTags.KEYS).assertDoesNotExist()
        compose.onNodeWithTag(SlideTags.NEW_GAME).assertDoesNotExist()
        compose.onNodeWithTag(PageTags.LEAVE_NO).performClick()
        compose.onNodeWithTag(PageTags.LEAVE_YES).performClick()
        // The board under a question takes no push.
        compose.onNodeWithTag(SlideTags.BOARD).performTouchInput { swipe(center, center - Offset(200f, 0f)) }
        assertThat(touched).containsExactly("keep", "leave").inOrder()
        compose.assertAccessible()
        compose.writeScreenshot("slide-classic-question")
    }

    @Test
    fun `a free Problem asked about is asked as every free game`() {
        val game = SlideGame.free(SlideMode.PROBLEM).let { it.play(it.setup.way!!.first()) }
        draw(SlideUiState.of(game, asking = true))
        compose.onNodeWithText("Leave this one?").assertIsDisplayed()
        compose.assertAccessible()
    }

    // -- The end --------------------------------------------------------------------------------

    /** The day's Make the 256 played to its end by the corner's player. */
    private fun dayOver() = SlideGame.corner(SlideGame.day(), 1_000)

    private fun walk(name: String) = compose.walkPage(hasTestTag(SlideTags.PAGE), name)

    @Test
    fun `a Problem over is its board at rest with its end under it, and takes no push`() {
        draw(SlideUiState.of(SlideGame.solved(SlideGame.problem(Level.BASE)), dayToPlay = Level.INTERMEDIATE))
        compose.onNodeWithTag(SlideTags.KEYS).assertDoesNotExist()
        compose.onNodeWithTag(SlideTags.SAYING).assertDoesNotExist()
        compose.onNodeWithTag(SlideTags.BOARD).performTouchInput { swipe(center, center - Offset(300f, 0f)) }
        assertThat(touched).isEmpty()
        compose.onNodeWithText("Perfect shot.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag(SlideTags.WAY).assertDoesNotExist()
        compose.onNodeWithTag(PageTags.NEXT_LEVEL).performScrollTo().performClick()
        compose.onNodeWithTag(PageTags.NEXT_PRACTICE).performScrollTo().performClick()
        assertThat(touched).containsExactly("level INTERMEDIATE", "practice").inOrder()
        walk("end-problem")
    }

    @Test
    fun `a Problem made in the push more shows its way, read as words`() {
        val game = SlideGame.solved(SlideGame.problem(Level.BASE), over = true)
        draw(SlideUiState.of(game))
        compose.onNodeWithText("Made in 6 moves; the fewest was 5.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("The way, in 5 moves:").assertExists()
        val names = mapOf(Push.LEFT to "left", Push.UP to "up", Push.RIGHT to "right", Push.DOWN to "down")
        val read = game.setup.way!!.joinToString(", ") { names.getValue(it) }
        compose.onNodeWithTag(SlideTags.WAY).assertContentDescriptionEquals(read)
        walk("end-problem-longer")
    }

    @Test
    fun `the way seen is the end's own line`() {
        draw(SlideUiState.of(Slide.seeTheWay(SlideGame.quotients())))
        compose.onNodeWithText("The way, in ${SlideGame.quotients().setup.fewest} moves:").performScrollTo()
        walk("end-way")
    }

    @Test
    fun `Make the 256 ends on its tile, with the number's card under it`() {
        val game = dayOver()
        draw(SlideUiState.of(game))
        compose.onNodeWithTag(PageTags.NEXT_PRACTICE).performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag(PageTags.NEXT_LEVEL).assertDoesNotExist()
        walk("end-day")
    }

    @Test
    fun `the classic ends on its score, with a new game and nothing to share`() {
        draw(SlideUiState.of(classicUnderWay(1_000), milestones = listOf(Milestone.TILE_256, Milestone.TILE_512)))
        compose.onNodeWithText("The game is over: no move changes the board.").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Score 6,212 · Highest tile 512 · 440 moves".brokenAtDots()).performScrollTo()
        compose.onNodeWithTag(PageTags.milestone(Milestone.TILE_256.name)).assertExists()
        compose.onNodeWithTag(PageTags.SHARE).assertDoesNotExist()
        compose.onNodeWithText("A new game").performScrollTo().performClick()
        assertThat(touched).containsExactly("another")
        walk("end-classic")
    }

    @Test
    fun `a free board offers another, and Share the result opens its picture and its text`() {
        draw(SlideUiState.of(SlideGame.solved(SlideGame.free(SlideMode.QUOTIENTS), over = true)))
        compose.onNodeWithText("Another one").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag(PageTags.SHARE).performScrollTo().performClick()
        compose.waitForIdle()
        compose.onNodeWithText("Your board, without its numbers.").assertExists()
        compose.onNodeWithTag(PageTags.SHARE_PICTURE).assertExists()
        compose.onNodeWithTag(PageTags.SHARE_TEXT).assertExists()
        compose.writeScreenshot("end-share")
    }

    @Test
    fun `the result's text, each mode's own`() {
        val texts = mutableListOf<String>()
        val games = listOf(
            SlideGame.solved(SlideGame.problem(Level.BASE)),
            SlideGame.solved(SlideGame.problem(Level.BASE), over = true),
            Slide.seeTheWay(SlideGame.problem()),
            SlideGame.solved(SlideGame.quotients(Level.BASE)),
            Slide.seeTheWay(SlideGame.free(SlideMode.QUOTIENTS)),
        )
        compose.setContent { ThatsTheNumberTheme { games.forEach { texts += shareText(it) } } }
        compose.waitForIdle()
        val fewest = SlideGame.quotients(Level.BASE).setup.fewest
        assertThat(texts.take(games.size)).containsExactly(
            "That’s The Number · Slide #28 · Problem · Base · 5/6 $STAR",
            "That’s The Number · Slide #28 · Problem · Base · 6/6",
            "That’s The Number · Slide #28 · Problem · Advanced · X/10",
            "That’s The Number · Slide #28 · Quotients · Base · $fewest, fewest $fewest",
            "That’s The Number · Slide · Quotients · Free play · Base · X",
        ).inOrder()
    }

    @Test
    fun `the pictures shared, never a numeral of the board`() {
        lateinit var specs: List<PictureSpec>
        val games = listOf(
            dayOver(),
            SlideGame.solved(SlideGame.problem()),
            SlideGame.solved(SlideGame.quotients(), over = true),
        )
        var shown by mutableIntStateOf(0)
        compose.setContent {
            ThatsTheNumberTheme {
                specs = games.map { pictureSpec(it) }
                val picture = ResultPicture.draw(LocalContext.current, specs[shown])
                Image(picture.asImageBitmap(), null, Modifier.fillMaxWidth())
            }
        }
        for (game in games.indices) {
            shown = game
            compose.waitForIdle()
            compose.writeScreenshot("end-picture-$game")
        }
        val asked = SlideGame.quotients().setup.puzzle as QuotientsBoard
        assertWithMessage("a board to empty is drawn as it stood at its start (Open 81)")
            .that((specs[2].shape as PictureShape.Board).tones.count { it != null }).isEqualTo(asked.board.tiles)
    }

    @Test
    @Config(qualifiers = "it-w360dp-h800dp-xxhdpi")
    fun `a board's end in Italian`() {
        draw(SlideUiState.of(SlideGame.solved(SlideGame.quotients(), over = true), dayToPlay = Level.INTERMEDIATE))
        compose.onNodeWithText("Rigiocala, per esercizio").performScrollTo().assertIsDisplayed()
        walk("end-quotients-it")
    }

    @Test
    @Config(qualifiers = "es-w360dp-h800dp-xxhdpi")
    fun `Make the 256's end in Spanish, a practice`() {
        draw(SlideUiState.of(dayOver(), practice = true))
        compose.onNodeWithTag(PageTags.SHARE).assertDoesNotExist()
        walk("end-day-es")
    }

    @Test
    @Config(qualifiers = "it-w320dp-h640dp-xhdpi", fontScale = 2f)
    fun `the end at twice the text size on a 320dp phone`() {
        draw(SlideUiState.of(SlideGame.solved(SlideGame.problem(), over = true), dayToPlay = Level.BASE))
        walk("end-problem-large-320-it")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h1000dp-xhdpi")
    fun `the classic's end on an open foldable`() {
        draw(SlideUiState.of(classicUnderWay(1_000)), dark = true)
        walk("end-classic-foldable-dark")
    }

    // -- The three ways to push -----------------------------------------------------------------

    @Test
    fun `a swipe of 24dp pushes along its longer axis, once a touch, and a shorter one does not`() {
        draw(problemUnderWay())
        val board = compose.onNodeWithTag(SlideTags.BOARD)
        fun drag(x: Float, y: Float) = board.performTouchInput {
            down(center)
            repeat(10) { moveBy(Offset(x.dp.toPx() / 10, y.dp.toPx() / 10)) }
            up()
        }
        drag(-20f, 10f)
        assertThat(touched).isEmpty()
        drag(-30f, 12f)
        drag(12f, -30f)
        drag(200f, 30f)
        drag(-10f, 90f)
        assertThat(touched).containsExactly("push LEFT", "push UP", "push RIGHT", "push DOWN").inOrder()
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h480dp-xxhdpi")
    fun `on a low window the page scrolls outside the board, which keeps its swipes`() {
        draw(problemUnderWay())
        val before = compose.onNodeWithTag(SlideTags.BOARD).fetchSemanticsNode().boundsInRoot.top
        compose.onNodeWithTag(SlideTags.BOARD).performTouchInput { swipe(center, center - Offset(0f, 300f)) }
        compose.waitForIdle()
        assertThat(compose.onNodeWithTag(SlideTags.BOARD).fetchSemanticsNode().boundsInRoot.top).isEqualTo(before)
        assertThat(touched).containsExactly("push UP")
        compose.onNodeWithTag(SlideTags.COUNTS).performTouchInput { swipe(center, center - Offset(0f, 300f)) }
        compose.waitForIdle()
        assertThat(compose.onNodeWithTag(SlideTags.BOARD).fetchSemanticsNode().boundsInRoot.top).isLessThan(before)
        assertThat(touched).containsExactly("push UP")
    }

    @Test
    fun `the four keys and a keyboard's arrows push`() {
        draw(problemUnderWay())
        for (name in listOf("Push left", "Push up", "Push right", "Push down")) {
            compose.onNodeWithContentDescription(name).performClick()
        }
        val pushes = listOf("push LEFT", "push UP", "push RIGHT", "push DOWN")
        assertThat(touched).isEqualTo(pushes)
        touched.clear()
        compose.onRoot().performKeyInput {
            for (key in listOf(Key.DirectionLeft, Key.DirectionUp, Key.DirectionRight, Key.DirectionDown)) pressKey(key)
        }
        assertThat(touched).isEqualTo(pushes)
    }

    @Test
    fun `every other touch is asked of the model`() {
        draw(problemUnderWay())
        compose.onNodeWithTag(SlideTags.UNDO).performClick()
        compose.onNodeWithTag(SlideTags.START_AGAIN).performClick()
        compose.onNodeWithTag(SlideTags.SEE_WAY).performClick()
        compose.onNodeWithTag(PageTags.level(Level.BASE)).performClick()
        compose.onNodeWithTag(PageTags.BACK).performClick()
        assertThat(touched).containsExactly("undo", "start again", "see the way", "level BASE", "back").inOrder()
    }

    // -- Languages, sizes and windows -----------------------------------------------------------

    @Test
    @Config(qualifiers = "it-w360dp-h800dp-xxhdpi")
    fun `in Italian`() {
        draw(SlideUiState.of(SlideGame.problem()))
        compose.onNodeWithContentDescription("Scorri · Problema · Avanzato · #28").assertIsDisplayed()
        compose.onNodeWithText("Guarda la soluzione").assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("slide-problem-it")
    }

    @Test
    @Config(qualifiers = "it-w360dp-h800dp-xxhdpi")
    fun `the classic's question in Italian`() {
        draw(SlideUiState.of(classicUnderWay(), asking = true))
        compose.onNodeWithText("Chiudere questa partita?").assertIsDisplayed()
        compose.writeScreenshot("slide-classic-question-it")
    }

    @Test
    @Config(qualifiers = "es-w360dp-h800dp-xxhdpi")
    fun `in Spanish`() {
        draw(SlideUiState.of(SlideGame.spent(SlideGame.problem())))
        compose.onNodeWithContentDescription("Desliza · Problema · Avanzado · #28").assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("slide-problem-spent-es")
    }

    @Test
    @Config(qualifiers = "es-w360dp-h800dp-xxhdpi")
    fun `the day's in Spanish, a practice`() {
        draw(SlideUiState.of(SlideGame.corner(SlideGame.day(), 60), practice = true))
        compose.assertAccessible()
        compose.writeScreenshot("slide-day-practice-es")
    }

    @Test
    @Config(qualifiers = "it-w320dp-h640dp-xhdpi")
    fun `on a 320dp phone`() {
        draw(SlideUiState.of(SlideGame.problem()))
        compose.walkPage(hasTestTag(SlideTags.PAGE), "slide-problem-320-it")
    }

    @Test
    @Config(qualifiers = "it-w360dp-h800dp-xxhdpi", fontScale = 2f)
    fun `a Problem at twice the text size`() {
        draw(SlideUiState.of(SlideGame.spent(SlideGame.problem())))
        compose.walkPage(hasTestTag(SlideTags.PAGE), "slide-problem-large-it")
    }

    @Test
    @Config(qualifiers = "es-w320dp-h640dp-xhdpi", fontScale = 2f)
    fun `Quotients at twice the text size on a 320dp phone`() {
        draw(SlideUiState.of(SlideGame.quotients(Level.INTERMEDIATE)))
        compose.walkPage(hasTestTag(SlideTags.PAGE), "slide-quotients-large-320-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h800dp-xxhdpi", fontScale = 2f)
    fun `the classic at twice the text size`() {
        draw(SlideUiState.of(classicUnderWay(), note = Milestone.TILE_512))
        compose.walkPage(hasTestTag(SlideTags.PAGE), "slide-classic-large")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h1000dp-xhdpi")
    fun `on an open foldable the board stays 440dp wide, in the middle`() {
        draw(problemUnderWay())
        compose.walkPage(hasTestTag(SlideTags.PAGE), "slide-problem-foldable")
        val board = compose.onNodeWithTag(SlideTags.BOARD).fetchSemanticsNode().boundsInRoot
        assertThat(board.width / 2f).isWithin(1f).of(440f)
        assertThat(board.center.x / 2f).isWithin(1f).of(841 / 2f)
    }

    private companion object {
        const val STAR = ShareText.STAR

        /** xxhdpi's pixels a dp. */
        const val DENSITY = 3f
    }

    @Test
    @Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
    fun `a Problem two pushes in, as the README shows it`() {
        draw(problemUnderWay())
        compose.onNodeWithTag(SlideTags.SEE_WAY).assertIsDisplayed()
        compose.writeScreenshot("slide-problem-readme")
    }

    @Test
    @Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
    fun `a Quotients board, as the README shows it`() {
        draw(SlideUiState.of(SlideGame.quotients()))
        compose.onNodeWithTag(SlideTags.SEE_WAY).assertIsDisplayed()
        compose.writeScreenshot("slide-quotients-readme")
    }
}
