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
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.dressScheme
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.abs

/**
 * A tile is a number by colour, by its edge and by its lift (PLANNING.md §7.2): the ink blue on its
 * deeper edge, the amber chosen and lifted by the edge's height, the amber found at rest. Read off
 * the drawing itself; the pictures go to `build/screenshots` for a person to look at.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class GameTileTest {
    @get:Rule val compose = createComposeRule()

    private val touched = mutableListOf<String>()

    private fun draw(dark: Boolean, reducedMotion: Boolean = false, look: () -> TileLook = { TileLook.NUMBER }) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark, palette = AppPalette.VIVID, reducedMotion = reducedMotion) {
                Row(
                    Modifier.background(MaterialTheme.colorScheme.surface).padding(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GameTile("7", TileLook.NUMBER, Modifier.testTag(NUMBER), label = "7", onClick = { touched += "7" })
                    GameTile("25", TileLook.CHOSEN, Modifier.testTag(CHOSEN), label = "25, chosen")
                    GameTile("176", TileLook.FOUND, Modifier.testTag(FOUND))
                    GameTile("100", look(), Modifier.testTag(CHANGING))
                }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun `a number is the ink blue, square, on its edge`() {
        draw(dark = false)
        val tile = tile(NUMBER)
        tile.expect("the face", FACE, PieceColors.Number)
        tile.expect("inside the corner, square at 22 in the hundred", CORNER, PieceColors.Number)
        tile.expect("the edge at its foot", FOOT, PieceColors.NumberEdge)
        // No rim on a light page: the ink blue stands out by itself.
        tile.expect("its top edge", TOP, PieceColors.Number)
        compose.onNodeWithContentDescription("7").assertIsDisplayed()
        save("tiles")
    }

    @Test
    fun `a number chosen is the amber, lifted by its edge`() {
        draw(dark = false)
        // Lifted, the tile's foot leaves the page bare where it stood.
        val tile = tile(CHOSEN)
        tile.expect("the face", FACE, PieceColors.Chosen)
        tile.expect("the edge, lifted with it", LIFTED_FOOT, PieceColors.ChosenEdge)
        tile.expect("where its foot stood", FOOT, page(dark = false).surface)
    }

    @Test
    fun `the number found is the amber, at rest`() {
        draw(dark = false)
        val tile = tile(FOUND)
        tile.expect("the face", FACE, PieceColors.Chosen)
        tile.expect("the edge at its foot", FOOT, PieceColors.ChosenEdge)
    }

    @Test
    fun `on a dark page the ink blue carries its rim`() {
        draw(dark = true)
        val tile = tile(NUMBER)
        tile.expect("the face", FACE, PieceColors.Number)
        tile.expect("its top edge", RIM, PieceColors.NumberRim)
        tile(CHOSEN).expect("the amber takes none", FACE, PieceColors.Chosen)
        save("tiles-dark")
    }

    @Test
    fun `a tile touched is a button read by its label`() {
        draw(dark = false)
        compose.onNodeWithContentDescription("7")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        assertThat(touched).containsExactly("7")
    }

    @Test
    fun `under reduced motion a number chosen is amber and lifted at once`() {
        var look by mutableStateOf(TileLook.NUMBER)
        draw(dark = false, reducedMotion = true, look = { look })
        look = TileLook.CHOSEN
        compose.waitForIdle()
        val tile = tile(CHANGING)
        tile.expect("the face", FACE, PieceColors.Chosen)
        // The lift says it too, so it stays: it is there at once, with nothing that travels.
        tile.expect("the edge, lifted", LIFTED_FOOT, PieceColors.ChosenEdge)
    }

    private fun page(dark: Boolean): ColorScheme = dressScheme(AppPalette.VIVID, dark)

    /**
     * The tile's own square, read where it was laid out: a lifted tile is drawn above it, so the
     * page under its foot shows.
     */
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
        const val NUMBER = "number"
        const val CHOSEN = "chosen"
        const val FOUND = "found"
        const val CHANGING = "changing"

        // Places on a tile, as shares of its side: above the numeral, inside the corner, on the
        // edge under the face (7% of the side), on the same edge lifted by its own height, at the
        // top and on the rim.
        val FACE = 0.5f to 0.14f
        val CORNER = 0.09f to 0.09f
        val FOOT = 0.5f to 0.975f
        val LIFTED_FOOT = 0.5f to 0.905f
        val TOP = 0.5f to 0.012f
        val RIM = 0.5f to 0.008f
    }
}
