package com.callbackdev.thatsthenumber.core.designsystem.components

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.SlideTones
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.slideBoardColors
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.io.File
import kotlin.math.abs

/**
 * Slide's tile (PLANNING.md §7.2, §7.25): its tone, the edge it stands on, the rim it takes on a dark
 * page, its numeral inside its face whatever its digits and at any text size. Read off the drawing;
 * the pictures go to `build/screenshots` for a person to look at.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class SlideTileTest {
    @get:Rule val compose = createComposeRule()

    /** Every tile a board can hold from 2 up, each in the tone of its power. */
    private val values = List(17) { 2 shl it }

    private fun draw(dark: Boolean, textSize: Float = 1f) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) {
                val density = LocalDensity.current.density
                CompositionLocalProvider(LocalDensity provides Density(density, textSize)) {
                    Column(
                        Modifier.background(slideBoardColors().cell).padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        for (row in values.chunked(4)) {
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                for (value in row) {
                                    val step = values.indexOf(value)
                                    SlideTile(value, SlideTones.of(step), 71.dp, Modifier.testTag("tile $value"))
                                }
                            }
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun `a tile is its tone on its edge, the deeper with the number`() {
        draw(dark = false)
        for (value in values) {
            val tone = SlideTones.of(values.indexOf(value))
            val tile = tile(value)
            tile.expect("$value's face", 0.5f to 0.1f, tone.ground)
            tile.expect("$value's edge", 0.5f to 0.975f, tone.edge)
            tile.expect("$value's top, with no rim", 0.5f to 0.012f, tone.ground)
        }
        save("slide-tiles")
    }

    @Test
    fun `on a dark page the deep tones from 64 to 1024 carry the rim`() {
        draw(dark = true)
        for (value in values) {
            val tone = SlideTones.of(values.indexOf(value))
            val top = if (value in 64..1024) PieceColors.NumberRim else tone.ground
            tile(value).expect("$value's top", 0.5f to 0.01f, top)
        }
        save("slide-tiles-dark")
    }

    @Test
    fun `a numeral stays inside its tile, whatever its digits, and follows no text size`() {
        draw(dark = false, textSize = 2f)
        for (value in values) {
            val side = compose.onNodeWithTag("tile $value").fetchSemanticsNode().size.width
            val tile = tile(value)
            // The numeral's ink reaches neither side of the face: the middle row's first and last twentieth are bare.
            val tone = SlideTones.of(values.indexOf(value))
            for (y in 30..60) {
                for (x in listOf(0.03f, 0.05f, 0.95f, 0.97f)) {
                    tile.expect("$value's side at $x, of $side", x to y / 100f, tone.ground)
                }
            }
        }
        compose.onNodeWithText("2").assertDoesNotExist()
        save("slide-tiles-large-text")
    }

    @Test
    fun `a tile says nothing by itself`() {
        draw(dark = false)
        val config = compose.onNodeWithTag("tile 16").fetchSemanticsNode().config
        assertWithMessage("the board's cells read it").that(SemanticsActions.OnClick in config).isFalse()
    }

    private fun tile(value: Int): Bitmap = compose.onNodeWithTag("tile $value").captureToImage().asAndroidBitmap()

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
}
