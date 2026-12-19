package com.callbackdev.thatsthenumber.core.designsystem.components

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.FeedbackColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.dressScheme
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.scripts.Mark
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.abs

/**
 * A tile says its mark by colour and by shape (PLANNING.md §7.2), and these read both off the
 * drawing itself: square and raised for the right place, round and raised for elsewhere, sunk and
 * flat for absent. The pictures go to `build/screenshots` for a person to look at.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class GameTileTest {
    @get:Rule val compose = createComposeRule()

    private fun draw(dark: Boolean, reducedMotion: Boolean = false, typedMark: () -> Mark? = { null }) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark, palette = AppPalette.VIVID, reducedMotion = reducedMotion) {
                Row(
                    Modifier.background(MaterialTheme.colorScheme.surface).padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    GameTile("2", Mark.RIGHT, Modifier.testTag(RIGHT))
                    GameTile("11", Mark.ELSEWHERE, Modifier.testTag(ELSEWHERE))
                    GameTile("13", Mark.ABSENT, Modifier.testTag(ABSENT))
                    GameTile("23", typedMark(), Modifier.testTag(TYPED), revealDelayMillis = REVEAL_DELAY)
                    GameTile(null, null, Modifier.testTag(EMPTY), active = true)
                }
            }
        }
    }

    @Test
    fun `the right place is square, in its ink, on its edge`() {
        draw(dark = false)
        val tile = tile(RIGHT)
        tile.expect("the face", FACE, FeedbackColors.Right)
        tile.expect("inside the corner, which a round tile cuts", CORNER, FeedbackColors.Right)
        tile.expect("the edge at its foot", FOOT, FeedbackColors.RightLip)
        // No rim on a light page: the ink blue stands out by itself.
        tile.expect("its top edge", TOP, FeedbackColors.Right)
        compose.onNodeWithText("2").assertIsDisplayed()
        save("tiles")
    }

    @Test
    fun `elsewhere is round, in amber, on its edge`() {
        draw(dark = false)
        val tile = tile(ELSEWHERE)
        tile.expect("the face", FACE, FeedbackColors.Elsewhere)
        tile.expect("the corner, cut away", CORNER, page(dark = false).surface)
        tile.expect("the edge at its foot", FOOT, FeedbackColors.ElsewhereLip)
        // Two digits stand on a round tile as one does.
        compose.onNodeWithText("11").assertIsDisplayed()
    }

    @Test
    fun `absent is sunk, on the quietest ground, without an edge`() {
        draw(dark = false)
        val scheme = page(dark = false)
        val tile = tile(ABSENT)
        tile.expect("the face", FACE, scheme.surfaceContainerHighest)
        tile.expect("the foot, with no edge under it", FOOT_INSIDE, scheme.surfaceContainerHighest)
        tile.expect("its top edge, which the smaller tile leaves to the page", TOP_EDGE, scheme.surface)
    }

    @Test
    fun `a symbol typed stands raised, and an empty tile is flat`() {
        draw(dark = false)
        val scheme = page(dark = false)
        tile(TYPED).expect("the face", FACE, scheme.surfaceContainerHigh)
        tile(TYPED).expect("the edge at its foot", FOOT, scheme.outline)
        tile(EMPTY).expect("the ground", CENTRE, scheme.surfaceContainerLow)
        // The next empty tile takes the typed tile's frame, so the eye finds its place.
        tile(EMPTY).expect("the frame", TOP, scheme.outline)
    }

    @Test
    fun `on a dark page the right place carries its rim`() {
        draw(dark = true)
        val tile = tile(RIGHT)
        tile.expect("the face", FACE, FeedbackColors.Right)
        tile.expect("its top edge", TOP, FeedbackColors.RightRim)
        tile(ABSENT).expect("an absent tile's face", FACE, page(dark = true).surfaceContainerHighest)
        save("tiles-dark")
    }

    @Test
    fun `a mark arrives after its delay, and the tile waits for it as it was typed`() {
        var mark by mutableStateOf<Mark?>(null)
        draw(dark = false, typedMark = { mark })
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        mark = Mark.RIGHT
        compose.mainClock.advanceTimeBy(REVEAL_DELAY / 2)
        tile(TYPED).expect("the face, before its turn", FACE, page(dark = false).surfaceContainerHigh)
        compose.mainClock.advanceTimeBy(SETTLED)
        tile(TYPED).expect("the face, revealed", FACE, FeedbackColors.Right)
        tile(TYPED).expect("the edge at its foot", FOOT, FeedbackColors.RightLip)
    }

    @Test
    fun `under reduced motion the mark is the same, a moment later`() {
        var mark by mutableStateOf<Mark?>(null)
        draw(dark = false, reducedMotion = true, typedMark = { mark })
        compose.waitForIdle()
        compose.mainClock.autoAdvance = false
        mark = Mark.ELSEWHERE
        compose.mainClock.advanceTimeBy(REVEAL_DELAY / 2)
        tile(TYPED).expect("the face, before its turn", FACE, page(dark = false).surfaceContainerHigh)
        compose.mainClock.advanceTimeBy(SETTLED)
        tile(TYPED).expect("the face", FACE, FeedbackColors.Elsewhere)
        tile(TYPED).expect("the corner, cut away", CORNER, page(dark = false).surface)
    }

    private fun page(dark: Boolean): ColorScheme = dressScheme(AppPalette.VIVID, dark)

    private fun tile(tag: String): Bitmap = compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap()

    /** The pixel at [at], a share of the tile's side across and down, is [colour], give or take the rounding. */
    private fun Bitmap.expect(what: String, at: Pair<Float, Float>, colour: Color) {
        val pixel = getPixel((width * at.first).toInt(), (height * at.second).toInt())
        val wanted = colour.toArgb()
        val far = listOf(16, 8, 0).maxOf { abs((pixel shr it and 0xFF) - (wanted shr it and 0xFF)) }
        assertWithMessage("$what is #%06X, and #%06X was drawn".format(wanted and 0xFFFFFF, pixel and 0xFFFFFF))
            .that(far)
            .isAtMost(2)
    }

    private fun save(name: String) {
        runCatching {
            val bitmap = compose.onRoot().captureToImage().asAndroidBitmap()
            val dir = File("build/screenshots").apply { mkdirs() }
            File(dir, "$name.png").outputStream().use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
        }
    }

    private companion object {
        const val RIGHT = "right"
        const val ELSEWHERE = "elsewhere"
        const val ABSENT = "absent"
        const val TYPED = "typed"
        const val EMPTY = "empty"

        const val REVEAL_DELAY = 400L
        const val SETTLED = 5_000L

        // Places on a tile, as shares of its side: above the symbol, inside the square's corner
        // and outside the circle's, on the edge under the face, and on the outline.
        val FACE = 0.5f to 0.14f
        val CENTRE = 0.5f to 0.5f
        val CORNER = 0.12f to 0.12f
        val FOOT = 0.5f to 0.975f
        val FOOT_INSIDE = 0.5f to 0.95f
        val TOP = 0.5f to 0.012f
        val TOP_EDGE = 0.5f to 0.006f
    }
}
