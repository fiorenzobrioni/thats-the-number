package com.callbackdev.thatsthenumber.core.designsystem.components

import android.graphics.Bitmap
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertHasClickAction
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.icons.GameIcons
import com.callbackdev.thatsthenumber.core.designsystem.theme.PieceColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.dressScheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.lip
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
 * A key stands on its edge on the keys' neutral ground, and an operation chosen is the amber, held
 * down (PLANNING.md §7.2, §7.3): read off the drawing itself. The pictures go to
 * `build/screenshots` for a person to look at.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class GameKeyTest {
    @get:Rule val compose = createComposeRule()

    private val pressed = mutableListOf<String>()

    private fun draw(dark: Boolean = false) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark, palette = AppPalette.VIVID, reducedMotion = false) {
                Column(
                    Modifier.background(MaterialTheme.colorScheme.surface).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(KeyGap),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
                        GameKey("+", "plus", { pressed += "+" }, Modifier.width(KEY_WIDTH).testTag(PLUS))
                        GameKey(
                            "×",
                            "times, chosen",
                            { pressed += "×" },
                            Modifier.width(KEY_WIDTH).testTag(CHOSEN),
                            chosen = true,
                        )
                        GameKey("0", "0", { pressed += "0" }, Modifier.width(KEY_WIDTH).testTag(QUIET), enabled = false)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
                        GameActionKey(GameIcons.Enter, "Try", {
                            pressed += "Try"
                        }, Modifier.weight(1f), enabled = false)
                        GameActionKey(GameIcons.Delete, "Delete", { pressed += "Delete" }, Modifier.weight(1f))
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    @Test
    fun `a key stands on its edge, and an operation chosen is the amber`() {
        draw()
        val scheme = page(dark = false)
        key(PLUS).expect("a key's face", FACE, scheme.surfaceContainerHighest)
        key(PLUS).expect("its edge", FOOT, scheme.surfaceContainerHighest.lip())
        key(CHOSEN).expect("the chosen key's face", FACE, PieceColors.Chosen)
        save("keys")
    }

    @Test
    fun `an operation chosen stays down, pressed`() {
        draw()
        // Held down, its face covers the foot, and the edge shows above it.
        key(CHOSEN).expect("its foot, under the face pressed down", FOOT, PieceColors.Chosen)
        key(CHOSEN).expect("its top, where the edge shows", TOP, PieceColors.ChosenEdge)
    }

    @Test
    fun `on a dark page the keys keep their grounds`() {
        draw(dark = true)
        val scheme = page(dark = true)
        key(PLUS).expect("a key's face", FACE, scheme.surfaceContainerHighest)
        key(PLUS).expect("its edge", FOOT, scheme.surfaceContainerHighest.lip())
        key(CHOSEN).expect("the amber, the same on every page", FACE, PieceColors.Chosen)
        save("keys-dark")
    }

    @Test
    fun `a key is a button read by its label, a finger's size each way`() {
        draw()
        for (label in listOf("plus", "times, chosen", "Delete")) {
            compose.onNodeWithContentDescription(label)
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                .assertHasClickAction()
                .assertIsEnabled()
                .assertHeightIsAtLeast(48.dp)
                .assertWidthIsAtLeast(48.dp)
        }
        compose.onNodeWithContentDescription("plus").performClick()
        compose.onNodeWithContentDescription("times, chosen").performClick()
        compose.onNodeWithContentDescription("Delete").performClick()
        assertThat(pressed).containsExactly("+", "×", "Delete").inOrder()
    }

    @Test
    fun `a quiet key says so, and takes no touch`() {
        draw()
        compose.onNodeWithContentDescription("0").assertIsNotEnabled().performClick()
        compose.onNodeWithContentDescription("Try").assertIsNotEnabled().performClick()
        assertThat(pressed).isEmpty()
        key(QUIET).expect("the face", FACE, page(dark = false).surfaceContainerHighest)
    }

    private fun drawNumbers(dark: Boolean = false) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark, palette = AppPalette.VIVID, reducedMotion = false) {
                Column(
                    Modifier.background(MaterialTheme.colorScheme.surface).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(KeyGap),
                ) {
                    for (height in listOf(KeyHeight, 48.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
                            val size = if (height == KeyHeight) "" else ", low"
                            NumberKey("6", 3, "6, 3 to place$size", {
                                pressed += "6"
                            }, Modifier.width(100.dp), height = height)
                            NumberKey("12", 0, "12, all placed$size", {
                                pressed += "12"
                            }, Modifier.width(100.dp), height = height)
                            NumberKey(
                                "4",
                                0,
                                "Note 4$size",
                                { pressed += "note 4" },
                                Modifier.width(100.dp),
                                noting = true,
                                height = height,
                            )
                        }
                    }
                }
            }
        }
        compose.waitForIdle()
    }

    private fun labelled(label: String): Bitmap =
        compose.onNodeWithContentDescription(label).captureToImage().asAndroidBitmap()

    @Test
    fun `a number key is the ink blue of a number, and the neutral ground while it writes a note`() {
        drawNumbers()
        val scheme = page(dark = false)
        for (size in listOf("", ", low")) {
            labelled("6, 3 to place$size").expect("a number key's face", FACE, PieceColors.Number)
            labelled("6, 3 to place$size").expect("its edge", FOOT, PieceColors.NumberEdge)
            labelled("Note 4$size").expect("a note key's face", FACE, scheme.surfaceContainerHighest)
            labelled("Note 4$size").expect("its edge", FOOT, scheme.surfaceContainerHighest.lip())
        }
        save("number-keys")
    }

    @Test
    fun `a number all placed steps back and still answers, a finger's size each way`() {
        drawNumbers(dark = true)
        for (label in listOf("6, 3 to place", "12, all placed", "Note 4", "12, all placed, low")) {
            compose.onNodeWithContentDescription(label)
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                .assertIsEnabled()
                .assertHeightIsAtLeast(48.dp)
                .performClick()
        }
        assertThat(pressed).containsExactly("6", "12", "note 4", "12").inOrder()
        assertThat(labelled("6, 3 to place").brightest()).isGreaterThan(labelled("12, all placed").brightest())
        save("number-keys-dark")
    }

    /** The lightest ink drawn inside a key's face, away from its rim. */
    private fun Bitmap.brightest(): Int = (height / 4 until height * 3 / 4).maxOf { y ->
        (width / 4 until width * 3 / 4).maxOf { x -> getPixel(x, y) shr 8 and 0xFF }
    }

    private fun page(dark: Boolean): ColorScheme = dressScheme(AppPalette.VIVID, dark)

    private fun key(tag: String): Bitmap = compose.onNodeWithTag(tag).captureToImage().asAndroidBitmap()

    /** The pixel at [at], a share of the key's width and height, is [colour], give or take the rounding. */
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
        const val PLUS = "plus"
        const val CHOSEN = "chosen"
        const val QUIET = "quiet"

        val KEY_WIDTH = 64.dp

        // Places on a key 64dp wide and 56dp tall, as shares of its width and height: on the face
        // beside the symbol, on the edge under the face, and at its top.
        val FACE = 0.15f to 0.5f
        val FOOT = 0.5f to 0.975f
        val TOP = 0.5f to 0.02f
    }
}
