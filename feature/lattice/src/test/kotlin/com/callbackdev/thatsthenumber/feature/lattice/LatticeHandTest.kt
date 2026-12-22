package com.callbackdev.thatsthenumber.feature.lattice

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
import androidx.compose.ui.graphics.PixelMap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags
import com.callbackdev.thatsthenumber.core.designsystem.sound.Feel
import com.callbackdev.thatsthenumber.core.designsystem.sound.GameSound
import com.callbackdev.thatsthenumber.core.designsystem.sound.LocalFeel
import com.callbackdev.thatsthenumber.core.designsystem.sound.LocalSoundPlayer
import com.callbackdev.thatsthenumber.core.designsystem.sound.SoundPlayer
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.game.LatticeLesson
import com.callbackdev.thatsthenumber.core.domain.game.LatticeLinesDue
import com.callbackdev.thatsthenumber.core.domain.lattice.Lattice
import com.callbackdev.thatsthenumber.core.model.Clash
import com.callbackdev.thatsthenumber.core.model.LatticeHint
import com.callbackdev.thatsthenumber.core.model.LatticeMove
import com.callbackdev.thatsthenumber.core.model.LatticeState
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.almost
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.clashing
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.filled
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.grid
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.noted
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.open
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.put
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.quietlyWrong
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The grid's hand (PLANNING.md §7.28): a number popping as it is set, one that clashes shaking, a cell
 * lifting as it is chosen, a sign stepping back, a grid solved hopping from the last one set; at rest
 * when the page is drawn, and nothing moved under reduced motion; what is felt, heard and told to
 * TalkBack. The clock is the test's, and each moment is read off the drawing: the cells draw
 * themselves, so what moves is ink, not a node.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w360dp-h800dp-xxhdpi")
class LatticeHandTest {
    @get:Rule val compose = createComposeRule()

    private var state by mutableStateOf<LatticeUiState?>(null)
    private var drawing by mutableIntStateOf(0)
    private var onPage: LatticeUiState? = null
    private lateinit var view: View
    private val heard = mutableListOf<GameSound>()
    private var moments = 0

    private fun draw(first: LatticeUiState, reduced: Boolean = false, feel: Feel = Feel()) {
        state = first
        compose.mainClock.autoAdvance = false
        compose.setContent {
            view = LocalView.current
            ThatsTheNumberTheme(reducedMotion = reduced) {
                CompositionLocalProvider(
                    LocalFeel provides feel,
                    LocalSoundPlayer provides SoundPlayer { heard += it },
                ) {
                    // A new drawing is a page opened anew: what it sees then is at rest.
                    key(drawing) {
                        val current = checkNotNull(state)
                        SideEffect { onPage = current }
                        LatticeScreen(current, LatticeActions())
                    }
                }
            }
        }
        frame()
        frame()
    }

    private fun frame() = compose.mainClock.advanceTimeByFrame()

    private fun pass(millis: Long) = compose.mainClock.advanceTimeBy(millis)

    /** The page with [next] on it, as a touch leaves it. */
    private fun give(next: LatticeUiState) {
        state = next
        Snapshot.sendApplyNotifications()
        frame()
        check(onPage === next) { "the page was not drawn with the state it was given" }
    }

    private fun after(
        game: LatticeState,
        what: LatticeMoment.What,
        chosen: Int? = null,
        answer: LatticeSaying.Answer? = null,
    ) = LatticeUiState.of(game, chosen = chosen, answer = answer, moment = LatticeMoment(++moments, what))

    /** [divisor] set in [cell]. */
    private fun set(game: LatticeState, cell: Int, divisor: Int): LatticeUiState {
        val next = game.put(cell, divisor)
        return after(next, LatticeMoment.What.Set(cell, divisor, LatticeUiState.clashAt(cell, next)), chosen = cell)
    }

    private fun felt(): Int = shadowOf(view).lastHapticFeedbackPerformed()

    private fun said(): String = compose.onAllNodesWithTag(PageTags.ANNOUNCER).fetchSemanticsNodes()
        .mapNotNull { it.config.getOrNull(SemanticsProperties.ContentDescription)?.joinToString(" ") }
        .joinToString(" ")

    /** The first [count] sentences the voice says from now on, looked for as often as a frame is drawn. */
    private fun told(count: Int): List<String> {
        val before = said()
        val sentences = mutableListOf<String>()
        repeat(120) {
            val now = said()
            if (now.isNotEmpty() && now != (sentences.lastOrNull() ?: before)) sentences += now
            if (sentences.size == count) return sentences
            pass(16)
        }
        return sentences
    }

    private fun board(): PixelMap = compose.onNodeWithTag(LatticeTags.BOARD).captureToImage().toPixelMap()

    /** Where the darkest ink stands inside [cell]'s face on a grid of six, in pixels of the board: its number. */
    private fun ink(cell: Int, map: PixelMap = board()): Rect {
        val pitch = map.width / 6f
        val left = (cell % 6 * pitch + pitch * 0.2f).toInt()
        val top = (cell / 6 * pitch + pitch * 0.15f).toInt()
        val far = (pitch * 0.6f).toInt()
        var rect: Rect? = null
        for (y in top until top + (pitch * 0.62f).toInt()) {
            for (x in left until left + far) {
                val color = map[x, y]
                if (color.red + color.green + color.blue > 1.2f) continue
                val now = rect
                rect = if (now == null) {
                    Rect(x.toFloat(), y.toFloat(), x + 1f, y + 1f)
                } else {
                    Rect(
                        minOf(now.left, x.toFloat()),
                        minOf(now.top, y.toFloat()),
                        maxOf(now.right, x + 1f),
                        maxOf(now.bottom, y + 1f),
                    )
                }
            }
        }
        return checkNotNull(rect) { "nothing is written in cell $cell" }
    }

    /** The top of the amber of the cell chosen, in pixels of the board. */
    private fun amberTop(cell: Int): Int {
        val map = board()
        val pitch = map.width / 6f
        val x = (cell % 6 * pitch + pitch / 2f).toInt()
        return (0 until map.height).first { y ->
            val color = map[x, y]
            color.red > 0.85f && color.blue < 0.5f
        }
    }

    private val start = grid().filled(8)

    /** The next open cell and its own number. */
    private val cell = start.open().first()
    private val number = start.grid.solution[cell]

    // -- What moves -----------------------------------------------------------------------------

    @Test
    fun `a number set pops from a little under its size`() {
        draw(LatticeUiState.of(start, chosen = cell))
        give(set(start, cell, number))
        val first = ink(cell)
        compose.writeScreenshot("hand-lattice-set")
        pass(1_500)
        val rest = ink(cell)
        assertThat(first.height).isLessThan(rest.height * 0.9f)
        assertThat(first.height).isGreaterThan(rest.height * 0.7f)
        compose.writeScreenshot("hand-lattice-set-done")
        // The page opened anew sees it at rest.
        drawing++
        Snapshot.sendApplyNotifications()
        frame()
        frame()
        assertThat(ink(cell)).isEqualTo(rest)
    }

    @Test
    fun `a number that clashes shakes, its rings drawn round`() {
        draw(LatticeUiState.of(start))
        val (at, wrong) = start.clashing<Clash.Twice>()
        give(set(start, at, wrong))
        val places = List(8) {
            pass(16)
            ink(at).center.x
        }
        compose.writeScreenshot("hand-lattice-clash")
        pass(1_500)
        val rest = ink(at).center.x
        assertThat(places.maxOf { it - rest }).isGreaterThan(3f)
        assertThat(places.minOf { it - rest }).isLessThan(-1f)
    }

    @Test
    fun `the cell chosen lifts, and comes down when another is`() {
        draw(LatticeUiState.of(start))
        give(after(start, LatticeMoment.What.Chosen(20), chosen = 20))
        pass(1_500)
        val lifted = amberTop(20)
        val pitch = board().height / 6f
        val face = 20 / 6 * pitch + pitch * 0.08f
        assertThat(face - lifted).isWithin(2f).of(pitch * 0.84f * 0.07f)
        give(after(start, LatticeMoment.What.Chosen(21), chosen = 21))
        pass(1_500)
        assertThat(amberTop(21)).isEqualTo(lifted)
    }

    @Test
    fun `a grid solved hops from the last number set, half a second in all`() {
        val almost = grid().almost()
        val last = almost.open().single()
        draw(LatticeUiState.of(almost, chosen = last))
        val far = 0
        val rest = ink(far)
        give(set(almost, last, almost.grid.solution[last]))
        pass(80)
        assertWithMessage("the farthest waits").that(ink(far)).isEqualTo(rest)
        compose.writeScreenshot("hand-lattice-solved")
        pass(320)
        assertWithMessage("the farthest hops last").that(ink(far).top).isLessThan(rest.top - 3f)
        pass(1_500)
        assertThat(ink(far)).isEqualTo(rest)
    }

    @Test
    fun `under reduced motion nothing shakes, grows or hops`() {
        val almost = grid().almost()
        draw(LatticeUiState.of(start), reduced = true)
        val (at, wrong) = start.clashing<Clash.Twice>()
        give(set(start, at, wrong))
        pass(200)
        val rest = ink(at)
        for (step in 1..6) {
            pass(16)
            assertThat(ink(at)).isEqualTo(rest)
        }
        give(LatticeUiState.of(almost, chosen = almost.open().single()))
        pass(500)
        val before = ink(0)
        val last = almost.open().single()
        give(set(almost, last, almost.grid.solution[last]))
        for (step in 1..10) {
            pass(50)
            assertThat(ink(0)).isEqualTo(before)
        }
    }

    // -- What is felt and heard -----------------------------------------------------------------

    @Test
    fun `what each touch is felt and heard as`() {
        draw(LatticeUiState.of(start))
        give(after(start, LatticeMoment.What.Chosen(cell), chosen = cell))
        assertThat(heard).containsExactly(GameSound.KEY)
        give(set(start, cell, number))
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.KEYBOARD_TAP)
        val (at, wrong) = start.clashing<Clash.Twice>()
        give(set(start, at, wrong))
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.REJECT)
        give(after(Lattice.help(start), LatticeMoment.What.Helped))
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.KEYBOARD_TAP)
        give(after(start, LatticeMoment.What.Answered(refused = true), answer = LatticeSaying.Given))
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.REJECT)
        val almost = grid().almost()
        val last = almost.open().single()
        give(set(almost, last, almost.grid.solution[last]))
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.CONFIRM)
        assertThat(heard).containsExactly(
            GameSound.KEY,
            GameSound.KEY,
            GameSound.REFUSAL,
            GameSound.CLUE,
            GameSound.WIN,
        ).inOrder()
    }

    @Test
    fun `with the switches off nothing is heard or felt`() {
        draw(LatticeUiState.of(start), feel = Feel(sound = false, haptics = false))
        give(set(start, cell, number))
        assertThat(heard).isEmpty()
        assertThat(felt()).isEqualTo(-1)
    }

    // -- What is told ---------------------------------------------------------------------------

    @Test
    fun `a number set is told where it is, then its clash`() {
        draw(LatticeUiState.of(start))
        pass(300)
        val (at, wrong) = start.clashing<Clash.Sign>()
        give(set(start, at, wrong))
        val told = told(2)
        assertThat(told[0]).isEqualTo("$wrong in row ${at / 6 + 1}, column ${at % 6 + 1}.")
        assertThat(told[1]).startsWith("The sign says that ")
    }

    @Test
    fun `an undo, a clearing and a note are told`() {
        draw(LatticeUiState.of(start))
        pass(300)
        give(after(start, LatticeMoment.What.Undone(LatticeMove.Put(cell, number))))
        assertThat(told(1)).containsExactly("Undone: $number in row 2, column 3.")
        give(after(start, LatticeMoment.What.Undone(LatticeMove.Note(cell, 6))))
        assertThat(told(1)).containsExactly("Undone: note 6 in row 2, column 3.")
        give(after(start, LatticeMoment.What.Cleared(cell)))
        assertThat(told(1)).containsExactly("Row 2, column 3: empty.")
        val noted = start.noted(1)
        give(after(noted, LatticeMoment.What.Noted(cell)))
        assertThat(told(1).single()).containsMatch("^Row 2, column 3: empty, notes? [\\d, and]+\\.$")
        give(after(start, LatticeMoment.What.StartedAgain))
        assertThat(told(1)).containsExactly("Back to the start.")
    }

    @Test
    fun `the help is told with the cell it speaks of, and a wrong number with its place`() {
        val helped = Lattice.help(grid(12, Level.BASE, 0))
        val hint = helped.hint as LatticeHint.Next
        draw(LatticeUiState.of(grid(12, Level.BASE, 0)))
        pass(300)
        give(after(helped, LatticeMoment.What.Helped, chosen = hint.cell))
        val told = told(2)
        assertThat(told[0]).isEqualTo("Row ${hint.cell / 6 + 1}, column ${hint.cell % 6 + 1}: empty.")
        assertThat(told[1]).contains("${hint.divisor}")
        val wrong = Lattice.check(start.quietlyWrong())
        val at = Lattice.wrong(wrong).single()
        give(after(wrong, LatticeMoment.What.Helped))
        assertThat(told(2)).containsExactly(
            "One number to look at again: it is marked.",
            "Row ${at / 6 + 1}, column ${at % 6 + 1}: ${wrong.numbers[at]}, to look at again.",
        ).inOrder()
    }

    @Test
    fun `the last number set, then the lattice whole`() {
        val almost = grid().almost()
        val last = almost.open().single()
        draw(LatticeUiState.of(almost))
        pass(300)
        give(set(almost, last, almost.grid.solution[last]))
        assertThat(told(2)[1]).isEqualTo("The lattice is whole.")
    }

    @Test
    fun `the end comes once the lattice has shown itself whole, told once with its milestone`() {
        val almost = grid().almost()
        val last = almost.open().single()
        draw(LatticeUiState.of(almost, chosen = last))
        fun ended() = compose.onAllNodesWithTag(PageTags.END_CARD).fetchSemanticsNodes().isNotEmpty()
        val solved = set(almost, last, almost.grid.solution[last])
        give(solved)
        pass(350)
        assertWithMessage("the numbers still lift").that(ended()).isFalse()
        // The milestone is answered by the database, after the move.
        give(solved.copy(milestones = listOf(Milestone.EVERY_SHAPE)))
        val sentences = told(3)
        assertThat(ended()).isTrue()
        assertThat(sentences.filter { "The lattice is whole." in it }).hasSize(1)
        assertThat(sentences.last()).contains("Every shape")
        val before = compose.onNodeWithTag(LatticeTags.BOARD).fetchSemanticsNode().boundsInRoot
        pass(1_500)
        compose.writeScreenshot("hand-lattice-end")
        assertWithMessage("the board stays in sight over its end").that(before.bottom).isGreaterThan(0f)

        drawing++
        frame()
        frame()
        assertWithMessage("opened solved, the end is there at once").that(ended()).isTrue()
    }

    @Test
    fun `under reduced motion the end comes at once`() {
        val almost = grid().almost()
        val last = almost.open().single()
        draw(LatticeUiState.of(almost, chosen = last), reduced = true)
        give(set(almost, last, almost.grid.solution[last]))
        frame()
        frame()
        assertThat(compose.onAllNodesWithTag(PageTags.END_CARD).fetchSemanticsNodes()).isNotEmpty()
    }

    @Test
    fun `a page opened on a moment past moves, sounds and tells nothing`() {
        draw(set(start, cell, number))
        pass(600)
        assertThat(heard).isEmpty()
        assertThat(said()).isEmpty()
    }

    // -- A first grid's lesson (PLANNING.md §7.21) -----------------------------------------------

    private fun lessonBox(): Rect = compose.onNodeWithTag(PageTags.LESSON_BOX).fetchSemanticsNode().boundsInRoot

    /** The first grid on its page: opened, a cell chosen, Notes on, a number set. */
    private fun firstPages(): List<LatticeUiState> {
        val due = LatticeLinesDue.of(emptySet())
        val start = grid(12, Level.BASE, 0)
        val cell = start.open().first()
        val next = start.put(cell, start.grid.solution[cell])
        val chosen = LatticeMoment(1, LatticeMoment.What.Chosen(cell))
        val set = LatticeMoment(2, LatticeMoment.What.Set(cell, start.grid.solution[cell], null))
        return listOf(
            LatticeUiState.of(start, due = due),
            LatticeUiState.of(start, chosen = cell, moment = chosen, due = due),
            LatticeUiState.of(start, chosen = cell, moment = chosen, notesOn = true, due = due),
            LatticeUiState.of(next, chosen = cell, moment = set, due = due),
        )
    }

    @Test
    fun `a lesson that changes rises into its place, and the keys stay still`() {
        val pages = firstPages()
        assertThat(pages.map { it.lesson })
            .containsExactly(LatticeLesson.CELL, LatticeLesson.SIGN, LatticeLesson.NOTE, LatticeLesson.SILENT)
            .inOrder()
        draw(pages.first())
        pass(1_000)
        assertThat(said()).isEmpty()
        val keys = compose.onNodeWithTag(LatticeTags.KEYS).fetchSemanticsNode().boundsInRoot
        for (page in pages.drop(1)) {
            give(page)
            frame()
            val arriving = lessonBox()
            repeat(60) {
                assertThat(compose.onNodeWithTag(LatticeTags.KEYS).fetchSemanticsNode().boundsInRoot).isEqualTo(keys)
                frame()
            }
            assertWithMessage("${page.lesson} rises from under its place")
                .that(arriving.top).isGreaterThan(lessonBox().top + 5f)
        }
        val rested = lessonBox()
        // The page opened anew has its lesson at rest, and says nothing of it.
        drawing++
        Snapshot.sendApplyNotifications()
        frame()
        frame()
        assertThat(lessonBox()).isEqualTo(rested)
        pass(1_000)
        assertThat(said()).isEmpty()
    }

    @Test
    fun `under reduced motion a lesson that changes stands in its place at once`() {
        val (opened, chosen) = firstPages()
        draw(opened, reduced = true)
        val middle = lessonBox().center.y
        give(chosen)
        frame()
        assertThat(lessonBox().center.y).isWithin(1.5f).of(middle)
    }
}
