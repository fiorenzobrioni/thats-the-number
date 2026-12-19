package com.callbackdev.thatsthenumber.feature.game

import android.graphics.Bitmap
import android.view.HapticFeedbackConstants
import android.view.View
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.Snapshot
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.FeedbackColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberMotion
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.feature.game.Games.daily
import com.callbackdev.thatsthenumber.feature.game.Games.digits
import com.callbackdev.thatsthenumber.feature.game.Games.numeral
import com.callbackdev.thatsthenumber.feature.game.Games.page
import com.callbackdev.thatsthenumber.feature.game.Games.played
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import androidx.compose.ui.graphics.Color as ComposeColor

/**
 * The page's hand (PLANNING.md §7.5 to §7.7): how it moves as a game is played, what is felt, and
 * what TalkBack is told as things happen. The clock is the test's: each moment is looked at when
 * it comes, the colours and the places read off the drawing.
 *
 * With the clock stopped nothing tells the page that its state was written, as the phone does in
 * the app: the test tells it ([give]), and the frame after that draws it. A moment is counted from
 * there, so a test never looks at one before it has come.
 *
 * The pictures of the moments in between go to `build/screenshots`, for a person to look at.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class GameHandTest {
    @get:Rule val compose = createComposeRule()

    private var state by mutableStateOf<GameUiState?>(null)
    private var drawing by mutableIntStateOf(0)

    /** The state the page was last drawn with. */
    private var onPage: GameUiState? = null
    private lateinit var view: View
    private val keys = mutableListOf<Int>()

    /** The page of [first], the clock stopped: the test moves the time, and the page with [state]. */
    private fun draw(first: GameUiState, reduced: Boolean = false) {
        state = first
        compose.mainClock.autoAdvance = false
        compose.setContent {
            view = LocalView.current
            ThatsTheNumberTheme(reducedMotion = reduced) {
                // A new drawing is a page opened anew: what it sees then is at rest.
                key(drawing) {
                    val current = checkNotNull(state)
                    SideEffect { onPage = current }
                    GameScreen(
                        state = current,
                        onBack = {},
                        onKey = { keys += it },
                        onDelete = {},
                        onEnter = {},
                    )
                }
            }
        }
        frame()
    }

    private fun frame() = compose.mainClock.advanceTimeByFrame()

    /** What the test wrote is told to the page, and the next frame draws it. */
    private fun told() {
        Snapshot.sendApplyNotifications()
        frame()
    }

    /** The page is given [next], as its view model gives it a new state, and has drawn it when this returns. */
    private fun give(next: GameUiState) {
        state = next
        told()
        check(onPage === next) { "the page was not drawn with the state it was given" }
    }

    /** The page opened anew on the state it has: the game left and come back to. */
    private fun openAgain() {
        drawing++
        told()
    }

    /**
     * The row that reads [sentence]. Once a row is revealed the page's own voice says the same
     * words, on a node of its own: that one is not the row.
     */
    private fun row(sentence: String): SemanticsNodeInteraction =
        compose.onNode(hasContentDescription(sentence) and !hasTestTag(GameTags.ANNOUNCER))

    private fun pass(millis: Long) = compose.mainClock.advanceTimeBy(millis)

    private fun felt(): Int = shadowOf(view).lastHapticFeedbackPerformed()

    private fun announced(): String? = compose.onNodeWithTag(GameTags.ANNOUNCER).fetchSemanticsNode().config
        .getOrNull(SemanticsProperties.ContentDescription)?.joinToString()

    private fun SemanticsNodeInteraction.isToldAsItChanges() {
        assertThat(
            fetchSemanticsNode().config.getOrNull(SemanticsProperties.LiveRegion),
        ).isEqualTo(LiveRegionMode.Polite)
    }

    private fun SemanticsNodeInteraction.left(): Float = fetchSemanticsNode().boundsInRoot.left

    private fun SemanticsNodeInteraction.width(): Float = fetchSemanticsNode().boundsInRoot.width

    private fun SemanticsNodeInteraction.picture(): Bitmap = captureToImage().asAndroidBitmap()

    /** The colour of the tile in [place] of a row of [tiles], at its side and half its height: clear of its symbol. */
    private fun Bitmap.tile(place: Int, tiles: Int, side: Int = (width - GAP * (tiles - 1)) / tiles): ComposeColor =
        ComposeColor(getPixel(place * (side + GAP) + (side * AT_THE_SIDE).toInt(), height / 2))

    private fun save(name: String) {
        runCatching {
            val dir = File("build/screenshots").apply { mkdirs() }
            File(dir, "$name.png").outputStream().use {
                compose.onRoot().picture().compress(Bitmap.CompressFormat.PNG, 100, it)
            }
        }
    }

    private val digitsGame = daily(Script.DIGITS)
    private val row3025 = "3, right place. 0, not in the number. 2, not in the number. 5, not in the number."

    @Test
    fun `a row played is revealed tile by tile, read at once and told when it is revealed`() {
        draw(page(digitsGame, typed = digits("3025")))
        give(page(digitsGame.played(digits("3025"))))
        // Nothing waits for the reveal: the row and its marks are there to be read.
        val row = row(row3025)
        row.assertIsDisplayed()
        assertThat(announced()).isNull()

        pass(2 * ThatsTheNumberMotion.TILE_STAGGER_MILLIS)
        val early = row.picture()
        save("hand-reveal")
        pass(SETTLED)
        val late = row.picture()

        // The first tile has its colour while the last still waits for its turn.
        assertThat(late.tile(0, tiles = 4)).isEqualTo(FeedbackColors.Right)
        assertThat(early.tile(0, tiles = 4)).isEqualTo(FeedbackColors.Right)
        assertThat(early.tile(3, tiles = 4)).isNotEqualTo(late.tile(3, tiles = 4))
        assertThat(announced()).isEqualTo(row3025)
        compose.onNodeWithTag(GameTags.ANNOUNCER).isToldAsItChanges()
        compose.assertAccessible()
    }

    @Test
    fun `the row is told once its last tile is revealed, not before`() {
        draw(page(digitsGame, typed = digits("3025")))
        give(page(digitsGame.played(digits("3025"))))
        pass(revealMillis(tiles = 4) - 2 * FRAME)
        assertThat(announced()).isNull()
        pass(4 * FRAME)
        assertThat(announced()).isEqualTo(row3025)
    }

    @Test
    fun `under reduced motion the row is whole at the same moment, and told the same`() {
        draw(page(digitsGame, typed = digits("3025")), reduced = true)
        give(page(digitsGame.played(digits("3025"))))
        pass(revealMillis(tiles = 4) + SETTLE)

        val row = row(row3025).picture()
        assertThat(row.tile(0, tiles = 4)).isEqualTo(FeedbackColors.Right)
        assertThat(announced()).isEqualTo(row3025)
        pass(SETTLED)
        assertThat(row(row3025).picture().tile(3, tiles = 4)).isEqualTo(row.tile(3, tiles = 4))
    }

    @Test
    fun `a game taken up is at rest from its first moment`() {
        draw(page(digitsGame.played(digits("3025"), digits("1089")), typed = digits("39")))
        val first = compose.onRoot().picture()
        pass(SETTLED)
        val later = compose.onRoot().picture()

        assertThat(first.sameAs(later)).isTrue()
        assertThat(announced()).isNull()
        assertThat(felt()).isEqualTo(NOTHING)
    }

    @Test
    fun `a row refused shakes, is felt and is said, and the same row refused again does it all again`() {
        val typed = "Row 2 of 6, typing: 3. 0. 0. 0."
        draw(page(digitsGame.played(digits("3025")), typed = digits("3000")))
        val row = compose.onNodeWithContentDescription(typed)
        val rest = row.left()

        give(page(digitsGame.played(digits("3025")), refused = digits("3000")).copy(refusalId = 1))
        pass(2 * FRAME)
        assertThat(row.left()).isNotEqualTo(rest)
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.REJECT)
        save("hand-refused")
        pass(SETTLED)
        assertThat(row.left()).isEqualTo(rest)
        val line = compose.onNodeWithTag(GameTags.REFUSAL)
        line.assertIsDisplayed()
        line.isToldAsItChanges()
        assertThat(line.fetchSemanticsNode().config[SemanticsProperties.Text].joinToString { it.text })
            .startsWith("3,000 is not a square.")

        give(checkNotNull(state).copy(refusalId = 2))
        pass(2 * FRAME)
        assertThat(row.left()).isNotEqualTo(rest)
        pass(SETTLED)
        assertThat(row.left()).isEqualTo(rest)
        compose.assertAccessible()
    }

    @Test
    fun `under reduced motion a row refused keeps its place, and is felt and said`() {
        val typed = "Row 2 of 6, typing: 3. 0. 0. 0."
        draw(page(digitsGame.played(digits("3025")), typed = digits("3000")), reduced = true)
        val row = compose.onNodeWithContentDescription(typed)
        val rest = row.left()

        give(page(digitsGame.played(digits("3025")), refused = digits("3000")).copy(refusalId = 1))
        repeat(6) {
            frame()
            assertThat(row.left()).isEqualTo(rest)
        }
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.REJECT)
        pass(SETTLED)
        compose.onNodeWithTag(GameTags.REFUSAL).assertIsDisplayed()
    }

    @Test
    fun `a page drawn with its refusal on it neither shakes nor is felt`() {
        draw(page(digitsGame.played(digits("3025")), refused = digits("3000")).copy(refusalId = 3))
        val row = compose.onNodeWithContentDescription("Row 2 of 6, typing: 3. 0. 0. 0.")
        val rest = row.left()
        repeat(6) {
            frame()
            assertThat(row.left()).isEqualTo(rest)
        }
        assertThat(felt()).isEqualTo(NOTHING)
        compose.onNodeWithTag(GameTags.REFUSAL).assertIsDisplayed()
    }

    @Test
    fun `a key is felt as it types, and a quiet key is not`() {
        draw(page(digitsGame))
        // A 0 cannot start a number: its key takes no touch.
        compose.onNodeWithContentDescription("0").performClick()
        frame()
        assertThat(felt()).isEqualTo(NOTHING)
        assertThat(keys).isEmpty()

        compose.onNodeWithContentDescription("7").performClick()
        frame()
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.KEYBOARD_TAP)
        assertThat(keys).containsExactly(7)
    }

    @Test
    fun `the row being typed is read back as it changes, from where the player stands`() {
        val game = daily(Script.FACTORS).played(listOf(2, 2, 3, 5, 7))
        draw(page(game))
        val waiting = compose.onNodeWithContentDescription("Row 2 of 6")
        waiting.assertIsDisplayed()
        waiting.isToldAsItChanges()

        give(page(game, typed = listOf(7)))
        compose.onNodeWithContentDescription("Row 2 of 6, typing: 7. 7.").isToldAsItChanges()
        give(page(game, typed = listOf(7, 2)))
        compose.onNodeWithContentDescription("Row 2 of 6, typing: 2. 7. 14.").isToldAsItChanges()
        compose.assertAccessible()
    }

    @Test
    fun `in Factors the tiles already there make room for a smaller prime`() {
        val game = daily(Script.FACTORS)
        draw(page(game, typed = listOf(7)))
        give(page(game, typed = listOf(7, 2)))
        frame()
        val row = compose.onNodeWithContentDescription("Row 1 of 6, typing: 2. 7. 14.")
        val early = row.picture()
        // A few frames on the 7 is half way, over the 2 that is being set down: the moment to look at.
        pass(3 * FRAME)
        save("hand-make-room")
        pass(SETTLED)
        val late = row.picture()

        // The 7 has only just left the first place for the second: the second is not yet its own,
        // and the page shows through where the 7 will stand.
        val side = late.height
        val page = ComposeColor(late.getPixel(side + GAP / 2, late.height / 2))
        assertThat(early.tile(1, tiles = 5, side)).isEqualTo(page)
        assertThat(early.tile(1, tiles = 5, side)).isNotEqualTo(late.tile(1, tiles = 5, side))
        assertThat(late.tile(0, tiles = 5, side)).isEqualTo(late.tile(1, tiles = 5, side))
    }

    @Test
    fun `under reduced motion the tiles are in their places at once`() {
        val game = daily(Script.FACTORS)
        draw(page(game, typed = listOf(7)), reduced = true)
        give(page(game, typed = listOf(7, 2)))
        frame()
        val row = compose.onNodeWithContentDescription("Row 1 of 6, typing: 2. 7. 14.")
        val early = row.picture()
        pass(SETTLED)
        val late = row.picture()

        val side = late.height
        assertThat(early.tile(1, tiles = 5, side)).isEqualTo(late.tile(1, tiles = 5, side))
    }

    @Test
    fun `a tile is named by what it is, wherever its row puts it`() {
        assertThat(tilesOf(listOf("2", "7", "7"))).containsExactly("2#1", "7#1", "7#2").inOrder()
        assertThat(tilesOf(listOf("2", "2", "7", "7"))).containsExactly("2#1", "2#2", "7#1", "7#2").inOrder()
        assertThat(tilesOf(emptyList())).isEmpty()
    }

    @Test
    fun `a number found waves, is felt, and the end card takes the keyboard's place`() {
        val game = daily(Script.NUMERALS)
        val found = "D, right place. C, right place. C, right place. X, right place. V, right place. " +
            "I, right place. I, right place. 717."
        draw(page(game, typed = numeral("DCCXVII")))
        val gridBefore = compose.onNodeWithTag(GameTags.GRID).fetchSemanticsNode().size.height
        val rowBefore = compose.onNodeWithContentDescription("Row 1 of 4, typing: D. C. C. X. V. I. I. 717.").width()

        give(page(game.played(numeral("DCCXVII"))))
        row(found).assertIsDisplayed()
        // The last row is revealed above the keyboard, which leaves when the card arrives.
        pass(revealMillis(tiles = 7) - 2 * FRAME)
        compose.onNodeWithTag(GameTags.KEYBOARD).assertIsDisplayed()
        compose.onNodeWithTag(GameTags.END_CARD).assertDoesNotExist()
        assertThat(felt()).isEqualTo(NOTHING)

        pass(4 * FRAME)
        assertThat(felt()).isEqualTo(HapticFeedbackConstants.CONFIRM)
        assertThat(announced()).isEqualTo(found)
        pass(WAVE_MILLIS / 2)
        compose.onNodeWithTag(GameTags.KEYBOARD).assertIsDisplayed()
        save("hand-wave")

        pass(WAVE_MILLIS / 2 + 4 * FRAME)
        save("hand-end-arriving")
        pass(SETTLED)
        compose.onNodeWithTag(GameTags.KEYBOARD).assertDoesNotExist()
        compose.onNodeWithTag(GameTags.MARKS_KEY).assertDoesNotExist()
        compose.onNodeWithTag(GameTags.END_CARD).assertIsDisplayed()
        val line = compose.onNodeWithText("That’s the number.")
        line.assertIsDisplayed()
        line.isToldAsItChanges()
        // The rows not played have closed, and the tiles are the size they were played at.
        assertThat(compose.onNodeWithTag(GameTags.GRID).fetchSemanticsNode().size.height).isLessThan(gridBefore / 2)
        assertThat(row(found).width()).isEqualTo(rowBefore)
        compose.assertAccessible()
        save("hand-end")

        // Opened again, the game is as it was left: the card at once, the same grid, nothing replayed.
        openAgain()
        compose.onNodeWithTag(GameTags.END_CARD).assertIsDisplayed()
        compose.onNodeWithTag(GameTags.KEYBOARD).assertDoesNotExist()
        assertThat(row(found).width()).isEqualTo(rowBefore)
        val first = compose.onRoot().picture()
        pass(SETTLED)
        assertThat(first.sameAs(compose.onRoot().picture())).isTrue()
    }

    @Test
    fun `a number missed is told what it was once its last row is revealed`() {
        val rows = listOf("1024", "1089", "1156", "1225", "1296").map(::digits).toTypedArray()
        val game = digitsGame.played(*rows)
        draw(page(game, typed = digits("1369")))
        give(page(game.played(digits("1369"))))
        pass(revealMillis(tiles = 4) - 2 * FRAME)
        compose.onNodeWithTag(GameTags.KEYBOARD).assertIsDisplayed()
        compose.onNodeWithTag(GameTags.END_CARD).assertDoesNotExist()

        pass(SETTLED)
        compose.onNodeWithTag(GameTags.KEYBOARD).assertDoesNotExist()
        val line = compose.onNodeWithText("It was 3,969.")
        line.assertIsDisplayed()
        line.isToldAsItChanges()
        // No wave and nothing to celebrate: a number missed is not felt as one found.
        assertThat(felt()).isEqualTo(NOTHING)
        save("hand-missed")
    }

    @Test
    fun `under reduced motion a number found is told and felt, and its card arrives without the wave's wait`() {
        val game = daily(Script.NUMERALS)
        draw(page(game, typed = numeral("DCCXVII")), reduced = true)
        give(page(game.played(numeral("DCCXVII"))))
        pass(revealMillis(tiles = 7) + SETTLE)

        assertThat(felt()).isEqualTo(HapticFeedbackConstants.CONFIRM)
        compose.onNodeWithTag(GameTags.END_CARD).assertIsDisplayed()
        compose.onNodeWithText("That’s the number.").assertIsDisplayed()
        pass(SETTLED)
        compose.onNodeWithTag(GameTags.KEYBOARD).assertDoesNotExist()
    }

    private fun assertEarlier(what: String, early: Long, late: Long) =
        assertWithMessage(what).that(early).isLessThan(late)

    @Test
    fun `a row is revealed in less than a second, and a game ends in less than two`() {
        // The longest row there is, and the wave after it: the page never keeps a player waiting.
        assertEarlier("seven tiles revealed", revealMillis(tiles = 7), 1_000)
        assertEarlier("a number found, to its card", revealMillis(tiles = 7) + WAVE_MILLIS, 2_000)
    }

    private companion object {
        /** A gap between two tiles, in this screen's pixels. */
        const val GAP = 18

        /** Where a tile's colour is read: near its side, clear of its symbol. */
        const val AT_THE_SIDE = 0.2f

        const val FRAME = 16L

        /** Past the 100 ms of a fade. */
        const val SETTLE = 200L

        /** Long enough for every spring to be at rest. */
        const val SETTLED = 4_000L

        /** What the view answers when nothing was felt. */
        const val NOTHING = -1
    }
}
