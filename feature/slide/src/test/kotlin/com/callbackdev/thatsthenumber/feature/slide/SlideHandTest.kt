package com.callbackdev.thatsthenumber.feature.slide

import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags
import com.callbackdev.thatsthenumber.core.designsystem.page.SETTLE_MILLIS
import com.callbackdev.thatsthenumber.core.designsystem.sound.Feel
import com.callbackdev.thatsthenumber.core.designsystem.sound.GameSound
import com.callbackdev.thatsthenumber.core.designsystem.sound.LocalFeel
import com.callbackdev.thatsthenumber.core.designsystem.sound.LocalSoundPlayer
import com.callbackdev.thatsthenumber.core.designsystem.sound.SlideNote
import com.callbackdev.thatsthenumber.core.designsystem.sound.SoundPlayer
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.game.SlideLesson
import com.callbackdev.thatsthenumber.core.domain.slide.Slide
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.model.Push
import com.callbackdev.thatsthenumber.core.model.SlideStatus
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.slide.SlideGame.play
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import kotlin.math.abs

/**
 * The board's hand (PLANNING.md §7.25): a tile sliding, two joining, a pair vanishing, one entering,
 * the nudge of a push that moves nothing; at rest when the page is drawn, at once under reduced
 * motion; what is felt, heard and told to TalkBack. The clock is the test's, each moment looked at as
 * it comes and read off the drawing, as Target's hand is: with the clock stopped the test tells the
 * page that its state was written ([give]).
 *
 * The pictures of the moments in between go to `build/screenshots`, for a person to look at.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w360dp-h800dp-xxhdpi")
class SlideHandTest {
    @get:Rule val compose = createComposeRule()

    private var state by mutableStateOf<SlideUiState?>(null)
    private var drawing by mutableIntStateOf(0)
    private var onPage: SlideUiState? = null
    private lateinit var view: View

    /** A sound as it was asked for: which, and a join's rate and volume. */
    private data class Heard(val sound: GameSound, val rate: Float = 1f, val volume: Float = 1f)

    private val heard = mutableListOf<Heard>()

    private val player = object : SoundPlayer {
        override fun play(sound: GameSound) {
            heard += Heard(sound)
        }

        override fun play(sound: GameSound, rate: Float, volume: Float) {
            heard += Heard(sound, rate, volume)
        }
    }

    private fun draw(first: SlideUiState, reduced: Boolean = false, feel: Feel = Feel()) {
        state = first
        compose.mainClock.autoAdvance = false
        compose.setContent {
            view = LocalView.current
            ThatsTheNumberTheme(reducedMotion = reduced) {
                CompositionLocalProvider(LocalFeel provides feel, LocalSoundPlayer provides player) {
                    // A new drawing is a page opened anew: what it sees then is at rest.
                    key(drawing) {
                        val current = checkNotNull(state)
                        SideEffect { onPage = current }
                        SlideScreen(current, SlideActions())
                    }
                }
            }
        }
        frame()
        frame()
    }

    private fun frame() = compose.mainClock.advanceTimeByFrame()

    private fun pass(millis: Long) = compose.mainClock.advanceTimeBy(millis)

    private fun give(next: SlideUiState) {
        state = next
        Snapshot.sendApplyNotifications()
        frame()
        check(onPage === next) { "the page was not drawn with the state it was given" }
    }

    private fun openAgain() {
        drawing++
        Snapshot.sendApplyNotifications()
        frame()
        frame()
    }

    private fun felt(): Int = shadowOf(view).lastHapticFeedbackPerformed()

    private fun node(tag: String) = compose.onNodeWithTag(tag).fetchSemanticsNode()

    private fun tile(id: Int): Rect = node(SlideTags.tile(id)).boundsInRoot

    private fun cell(cell: Int): Rect = node(SlideTags.cell(cell)).boundsInRoot

    private fun exists(tag: String) = compose.onAllNodesWithTag(tag).fetchSemanticsNodes().isNotEmpty()

    private fun near(a: Rect, b: Rect) = abs(a.left - b.left) < 2.5f && abs(a.top - b.top) < 2.5f

    /** The voice's sentence now. */
    private fun said(): String = compose.onAllNodesWithTag(PageTags.ANNOUNCER).fetchSemanticsNodes()
        .mapNotNull { it.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ") }
        .joinToString(" ")

    /** An 8 to slide the whole row, two 4s to meet, a 2 to come after a push left on the right column's first cell. */
    private val game = SlideGame.problemOn(
        0, 0, 0, 8, 0, 4, 0, 4, 0, 0, 0, 0, 0, 0, 0, 0,
        goal = 64,
        queue = listOf(2, 2, 4, 2),
    )
    private val before = SlideUiState.of(game)
    private val after get() = SlideGame.after(before, Push.LEFT)

    @Test
    fun `a push slides a tile to its place, joins two as they meet, and one enters after`() {
        draw(before)
        assertThat(near(tile(0), cell(3))).isTrue()
        give(after.page)
        assertWithMessage("the 8 starts from where it stood").that(near(tile(0), cell(3))).isTrue()
        assertWithMessage(
            "the two 4s are still seen",
        ).that(exists(SlideTags.tile(1)) && exists(SlideTags.tile(2))).isTrue()
        pass(48)
        val moving = tile(0).left
        assertThat(moving).isLessThan(cell(3).left)
        assertThat(moving).isGreaterThan(cell(0).left)
        compose.writeScreenshot("hand-slide-moving")
        pass(80)
        // Fast: within the time a join waits, the tile is there but for the last of its spring.
        assertThat(abs(tile(0).left - cell(0).left)).isLessThan(cell(0).width * 0.1f)
        compose.writeScreenshot("hand-slide-meeting")
        pass(60)
        val entering = tile(4)
        assertWithMessage("the 2 grows").that(entering.width).isLessThan(cell(3).width * 1.2f)
        compose.writeScreenshot("hand-slide-entering")
        pass(1_500)
        assertThat(near(tile(0), cell(0))).isTrue()
        assertThat(near(tile(3), cell(4))).isTrue()
        assertThat(near(tile(4), cell(3))).isTrue()
        compose.writeScreenshot("hand-slide-done")
    }

    @Test
    fun `a push quicker than the one before takes the tiles on from where they are`() {
        draw(before)
        val first = after
        give(first.page)
        pass(48)
        val from = tile(0).left
        val second = SlideGame.after(first.page, Push.DOWN, id = 2, pieces = first.pieces)
        give(second.page)
        // On from there with the speed it had, a frame's worth, and only beginning to go down.
        assertWithMessage("the 8 goes on, it does not jump").that(tile(0).left).isLessThan(from)
        assertThat(tile(0).left).isGreaterThan(cell(0).left)
        assertThat(tile(0).top - cell(0).top).isLessThan(cell(0).height)
        // The tile the first push made is there already, and slides with the others.
        pass(16)
        assertThat(tile(3).width).isWithin(2f).of(cell(0).width)
        pass(1_500)
        for (tile in second.page.tiles) assertThat(near(tile(tile.id), cell(tile.cell))).isTrue()
    }

    @Test
    fun `a pair that vanishes is seen until it meets, then is gone`() {
        val board = SlideUiState.of(SlideGame.quotientsOn(6, 0, 0, 6, 0, 0, 0, 0, 0, 0, 0, 0, 0, 5, 0, 5))
        draw(board)
        val next = SlideGame.after(board, Push.LEFT)
        assertThat(next.page.status).isEqualTo(SlideStatus.WON)
        give(next.page)
        pass(120)
        assertThat(exists(SlideTags.tile(0)) && exists(SlideTags.tile(1))).isTrue()
        compose.writeScreenshot("hand-slide-vanishing")
        pass(1_000)
        assertThat(heard).containsExactly(
            Heard(GameSound.SLIDE),
            Heard(GameSound.JOIN, SlideNote.rate(0), SlideNote.VANISH_VOLUME),
            Heard(GameSound.WIN),
        ).inOrder()
        assertWithMessage("the goal made is felt").that(felt()).isEqualTo(HapticFeedbackConstants.CONFIRM)
        compose.writeScreenshot("hand-slide-vanished")
    }

    @Test
    fun `under reduced motion every tile is in its place at once`() {
        draw(before, reduced = true)
        give(after.page)
        assertThat(near(tile(0), cell(0))).isTrue()
        assertThat(near(tile(3), cell(4))).isTrue()
        assertThat(near(tile(4), cell(3))).isTrue()
        assertWithMessage("the two that joined are not seen going").that(exists(SlideTags.tile(1))).isFalse()
        pass(200)
        compose.writeScreenshot("hand-slide-reduced")
    }

    @Test
    fun `a push that moves nothing nudges the board and back, each time, and is felt but not heard`() {
        draw(before)
        val rest = cell(0)
        for (id in 1..2) {
            give(before.copy(moment = SlideMoment(id, SlideMoment.Still(Push.UP))))
            assertThat(felt()).isEqualTo(HapticFeedbackConstants.REJECT)
            pass(64)
            assertWithMessage("toward its wall").that(cell(0).top).isLessThan(rest.top - 3f)
            if (id == 1) compose.writeScreenshot("hand-slide-nudge")
            pass(1_500)
            assertThat(near(cell(0), rest)).isTrue()
        }
        assertThat(heard).isEmpty()
    }

    @Test
    fun `under reduced motion a push that moves nothing is felt and moves nothing`() {
        draw(before, reduced = true)
        val rest = cell(0)
        give(before.copy(moment = SlideMoment(1, SlideMoment.Still(Push.UP))))
        pass(64)
        assertThat(near(cell(0), rest)).isTrue()
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.REJECT)
    }

    @Test
    fun `a page opened on a game taken up is at rest, silent and says nothing`() {
        draw(after.page)
        assertThat(near(tile(0), cell(0))).isTrue()
        assertWithMessage("what the last push took away is not drawn").that(exists(SlideTags.tile(1))).isFalse()
        pass(1_000)
        assertThat(heard).isEmpty()
        assertThat(said()).isEmpty()
        assertThat(felt()).isNotEqualTo(HapticFeedbackConstants.KEYBOARD_TAP)
        openAgain()
        assertThat(near(tile(3), cell(4))).isTrue()
        // A push that moves nothing, asked of it now, does not bring back what that one took away.
        give(after.page.copy(moment = SlideMoment(2, SlideMoment.Still(Push.LEFT))))
        assertThat(exists(SlideTags.tile(1))).isFalse()
    }

    @Test
    fun `a push taken back slides the tiles back, the ones it joined there again`() {
        val pushed = after
        draw(pushed.page)
        val undone = SlideUiState.of(
            game,
            Pieces.of(game.board),
            moment = SlideMoment(2, SlideMoment.Undone(Push.LEFT)),
        )
        give(undone)
        assertWithMessage("the 8 starts from the wall").that(near(tile(0), cell(0))).isTrue()
        pass(1_000)
        for (tile in undone.tiles) assertThat(near(tile(tile.id), cell(tile.cell))).isTrue()
        assertThat(exists(SlideTags.tile(3))).isFalse()
    }

    @Test
    fun `a push is felt, heard with its highest join's note, and told`() {
        draw(before)
        pass(300)
        give(after.page)
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.KEYBOARD_TAP)
        assertThat(heard).containsExactly(Heard(GameSound.SLIDE))
        pass(150)
        // An 8: a step up from the 4's note.
        assertThat(heard).containsExactly(Heard(GameSound.SLIDE), Heard(GameSound.JOIN, SlideNote.rate(1))).inOrder()
        assertThat(said()).isEqualTo("Left. 4 and 4 make 8. A 2 enters row 1, column 4.")
        pass(1_500)
        give(after.page.copy(moment = SlideMoment(2, SlideMoment.Still(Push.LEFT))))
        pass(300)
        assertThat(said()).isEqualTo("Nothing moves left.")
        give(before.copy(moment = SlideMoment(3, SlideMoment.Undone(Push.LEFT))))
        pass(300)
        assertThat(said()).isEqualTo("Undone: left.")
    }

    @Test
    fun `the moves spent are told after the push that spent them, and again when one more is asked`() {
        val spent = SlideGame.spent(SlideGame.problem())
        val last = spent.pushes.last()
        val page = SlideUiState.of(Slide.undo(spent))
        draw(page)
        pass(300)
        give(SlideGame.after(page, last).page)
        val goal = (SlideCounts.of(spent) as SlideCounts.Problem).goal
        val line = "The moves are spent, and no $goal. Undo, start again, or see the way."
        pass(220)
        pass(220)
        assertThat(said()).isEqualTo(line)
        give(SlideUiState.of(spent, moment = SlideMoment(2, SlideMoment.Refused(Push.UP))))
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.REJECT)
        pass(300)
        assertThat(said()).isEqualTo(line)
    }

    @Test
    fun `a milestone in the middle of a game is heard and told once, and one there already is not`() {
        val page = SlideUiState.of(SlideGame.corner(SlideGame.classic(), 200))
        draw(page)
        pass(300)
        give(page.copy(note = Milestone.TILE_256))
        pass(300)
        assertThat(heard).containsExactly(Heard(GameSound.MILESTONE))
        assertThat(said()).isEqualTo("Milestone: The first 256. A 256 made, in the classic or the day’s game.")
        pass(1_500)
        heard.clear()
        openAgain()
        pass(500)
        assertThat(heard).isEmpty()
        assertThat(said()).isEmpty()
    }

    @Test
    fun `with the switches off a push is neither heard nor felt`() {
        draw(before, feel = Feel(sound = false, haptics = false))
        give(after.page)
        pass(300)
        assertThat(heard).isEmpty()
        assertThat(felt()).isNotEqualTo(HapticFeedbackConstants.KEYBOARD_TAP)
    }

    /** The day's Base Problem, a push from its goal, and the page after that push. */
    private fun lastPush(): Pair<SlideUiState, SlideUiState> {
        val problem = SlideGame.problem(Level.BASE)
        val way = checkNotNull(problem.setup.way)
        val page = SlideUiState.of(problem.play(*way.dropLast(1).toTypedArray()))
        return page to SlideGame.after(page, way.last()).page
    }

    @Test
    fun `the end comes once the last push has settled, heard after it, and is told`() {
        val (page, won) = lastPush()
        draw(page)
        give(won)
        // The tiles are still sliding: the keys keep their place, and nothing of the end is there.
        pass(100)
        assertThat(exists(SlideTags.KEYS)).isTrue()
        assertThat(exists(PageTags.END_CARD)).isFalse()
        pass(SETTLE_MILLIS)
        assertThat(exists(SlideTags.KEYS)).isFalse()
        assertThat(exists(PageTags.END_CARD)).isTrue()
        assertThat(heard.map { it.sound }).containsAtLeast(GameSound.SLIDE, GameSound.WIN).inOrder()
        val told = mutableSetOf<String>()
        repeat(80) {
            told += said()
            pass(50)
        }
        assertThat(told.joinToString(" ")).contains("Perfect shot.")
        // The board stays on the page as its end comes in under it.
        assertThat(node(SlideTags.BOARD).boundsInRoot.bottom).isGreaterThan(0f)
        openAgain()
        assertWithMessage("opened over, the end is there at once").that(exists(PageTags.END_CARD)).isTrue()
        heard.clear()
        pass(1_000)
        assertThat(heard).isEmpty()
        assertThat(said()).isEmpty()
    }

    @Test
    fun `under reduced motion the end comes at once, and the way seen waits for nothing`() {
        val (page, won) = lastPush()
        draw(page, reduced = true)
        give(won)
        frame()
        assertThat(exists(PageTags.END_CARD)).isTrue()
    }

    @Test
    fun `a milestone greeted in the middle of the game stands on the end card, its bells not rung again`() {
        val under = SlideUiState.of(SlideGame.corner(SlideGame.classic(), 439))
        draw(under)
        val reached = listOf(Milestone.TILE_256)
        val said = under.copy(note = Milestone.TILE_256, milestones = reached)
        give(said)
        pass(300)
        heard.clear()
        val over = SlideUiState.of(SlideGame.corner(under.game, 1), milestones = reached)
        assertThat(over.finished).isTrue()
        give(over)
        pass(2_000)
        assertThat(exists(PageTags.milestone(Milestone.TILE_256.name))).isTrue()
        assertThat(heard.map { it.sound }).doesNotContain(GameSound.MILESTONE)
    }

    // -- A first game's lesson (PLANNING.md §7.21) -----------------------------------------------

    /** The first game before a push, and after it: "the next tile", then "one move more". */
    private fun firstPages(): Pair<SlideUiState, SlideUiState> {
        val opened = SlideUiState.of(game, teaching = true)
        val pushed = after.page
        return opened to SlideUiState.of(pushed.game, after.pieces, moment = pushed.moment, teaching = true)
    }

    @Test
    fun `a lesson that changes rises into its place, told after its push, and the keys stay still`() {
        val (opened, pushed) = firstPages()
        assertThat(listOf(opened.lesson, pushed.lesson))
            .containsExactly(SlideLesson.ENTERS, SlideLesson.MOVES).inOrder()
        draw(opened)
        pass(1_000)
        assertThat(said()).isEmpty()
        val keys = node(SlideTags.KEYS).boundsInRoot
        val at = node(PageTags.LESSON_BOX).boundsInRoot
        give(pushed)
        frame()
        assertWithMessage("the lesson rises from under its place")
            .that(node(PageTags.LESSON_BOX).boundsInRoot.top).isGreaterThan(at.top + 5f)
        val told = mutableListOf<String>()
        repeat(60) {
            assertThat(node(SlideTags.KEYS).boundsInRoot).isEqualTo(keys)
            said().takeIf { it.isNotEmpty() && it != told.lastOrNull() }?.let(told::add)
            if (it == 6) compose.writeScreenshot("slide-hand-lesson")
            frame()
        }
        assertThat(told).hasSize(2)
        assertThat(told[0]).startsWith("Left.")
        assertThat(told[1]).startsWith("You have one move more than the fewest.")
        pass(1_000)
        assertThat(near(node(PageTags.LESSON_BOX).boundsInRoot, at)).isTrue()
        // The page opened anew has its lesson at rest, and says nothing of it.
        openAgain()
        assertThat(near(node(PageTags.LESSON_BOX).boundsInRoot, at)).isTrue()
        pass(1_000)
        assertThat(said()).isEmpty()
    }

    @Test
    fun `under reduced motion a lesson that changes stands in its place at once`() {
        val (opened, pushed) = firstPages()
        draw(opened, reduced = true)
        val at = node(PageTags.LESSON_BOX).boundsInRoot
        give(pushed)
        frame()
        assertThat(near(node(PageTags.LESSON_BOX).boundsInRoot, at)).isTrue()
    }
}
