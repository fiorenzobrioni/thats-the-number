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
import androidx.compose.runtime.Composable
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
import com.callbackdev.thatsthenumber.core.designsystem.theme.FeedbackColors
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.dressScheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.lip
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.scripts.Mark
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
 * A key says its symbol's best mark as a tile does (PLANNING.md §7.2, §7.3): by colour, and by a
 * small drawing of the mark's shape in its corner. Read off the drawing itself; the pictures go to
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
            ThatsTheNumberTheme(darkTheme = dark, palette = AppPalette.VIVID, reducedMotion = true) {
                Column(
                    Modifier.background(MaterialTheme.colorScheme.surface).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(KeyGap),
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
                        Key("2", Mark.RIGHT, "2, right place", RIGHT)
                        Key("7", Mark.ELSEWHERE, "7, elsewhere", ELSEWHERE)
                        Key("3", Mark.ABSENT, "3, not in the number", ABSENT)
                        Key("23", null, "23", UNTRIED)
                        Key("0", null, "0", QUIET, enabled = false)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(KeyGap)) {
                        GameActionKey(GameIcons.Enter, "Enter", {
                            pressed += "Enter"
                        }, Modifier.weight(1f), enabled = false)
                        GameActionKey(GameIcons.Delete, "Delete", { pressed += "Delete" }, Modifier.weight(1f))
                    }
                }
            }
        }
    }

    @Composable
    private fun Key(symbol: String, mark: Mark?, label: String, tag: String, enabled: Boolean = true) {
        GameKey(symbol, mark, label, { pressed += symbol }, Modifier.width(KEY_WIDTH).testTag(tag), enabled = enabled)
    }

    @Test
    fun `a key is its symbol's mark by colour, on the mark's edge`() {
        draw()
        val scheme = page(dark = false)
        key(RIGHT).expect("the right place's face", FACE, FeedbackColors.Right)
        key(RIGHT).expect("its edge", FOOT, FeedbackColors.RightLip)
        key(ELSEWHERE).expect("elsewhere's face", FACE, FeedbackColors.Elsewhere)
        key(ELSEWHERE).expect("its edge", FOOT, FeedbackColors.ElsewhereLip)
        key(UNTRIED).expect("an untried key's face", FACE, scheme.surfaceContainerHighest)
        key(UNTRIED).expect("its edge", FOOT, scheme.surfaceContainerHighest.lip())
        // An absent symbol's key lies in the page, flat: no edge under it.
        key(ABSENT).expect("an absent key's face", FACE, scheme.surfaceContainerLow)
        key(ABSENT).expect("its foot", FOOT, scheme.surfaceContainerLow)
        save("keys")
    }

    @Test
    fun `a key draws its mark's shape in its corner`() {
        draw()
        val scheme = page(dark = false)
        // A square for the right place: its corner is inked. A dot for elsewhere: its corner is not.
        key(RIGHT).expect("the square's middle", MARK_MIDDLE, FeedbackColors.OnRight)
        key(RIGHT).expect("the square's corner", MARK_CORNER, FeedbackColors.OnRight)
        key(ELSEWHERE).expect("the dot's middle", MARK_MIDDLE, FeedbackColors.OnElsewhere)
        key(ELSEWHERE).expect("the dot's corner, cut away", MARK_CORNER, FeedbackColors.Elsewhere)
        // No mark, no drawing.
        key(UNTRIED).expect("an untried key's corner", MARK_MIDDLE, scheme.surfaceContainerHighest)
        key(ABSENT).expect("an absent key's corner", MARK_MIDDLE, scheme.surfaceContainerLow)
    }

    @Test
    fun `on a dark page the right place's key carries its rim`() {
        draw(dark = true)
        val scheme = page(dark = true)
        key(RIGHT).expect("the face", FACE, FeedbackColors.Right)
        key(RIGHT).expect("its top edge", TOP, FeedbackColors.RightRim)
        key(ELSEWHERE).expect("elsewhere, the same on every page", FACE, FeedbackColors.Elsewhere)
        key(UNTRIED).expect("an untried key's face", FACE, scheme.surfaceContainerHighest)
        key(UNTRIED).expect("its edge", FOOT, scheme.surfaceContainerHighest.lip())
        key(ABSENT).expect("an absent key's face", FACE, scheme.surfaceContainerLow)
        save("keys-dark")
    }

    @Test
    fun `a key is a button read by its label, a finger's size each way`() {
        draw()
        for (label in listOf("2, right place", "7, elsewhere", "3, not in the number", "23", "Delete")) {
            compose.onNodeWithContentDescription(label)
                .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Button))
                .assertHasClickAction()
                .assertIsEnabled()
                .assertHeightIsAtLeast(48.dp)
                .assertWidthIsAtLeast(48.dp)
        }
        compose.onNodeWithContentDescription("2, right place").performClick()
        compose.onNodeWithContentDescription("23").performClick()
        compose.onNodeWithContentDescription("Delete").performClick()
        assertThat(pressed).containsExactly("2", "23", "Delete").inOrder()
    }

    @Test
    fun `a quiet key says so, and takes no touch`() {
        draw()
        compose.onNodeWithContentDescription("0").assertIsNotEnabled().performClick()
        compose.onNodeWithContentDescription("Enter").assertIsNotEnabled().performClick()
        assertThat(pressed).isEmpty()
        // A quiet symbol key is drawn as it was: its mark, if it has one, is still there to read.
        key(QUIET).expect("the face", FACE, page(dark = false).surfaceContainerHighest)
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
        const val RIGHT = "right"
        const val ELSEWHERE = "elsewhere"
        const val ABSENT = "absent"
        const val UNTRIED = "untried"
        const val QUIET = "quiet"

        val KEY_WIDTH = 64.dp

        // Places on a key 64dp wide and 54dp tall, as shares of its width and height: on the face
        // beside the symbol, on the edge under the face, on the rim, and in the corner's mark (6dp,
        // 6dp from the top and the end, and up with the face by half the edge): its middle, and its
        // own corner, which a dot leaves bare.
        val FACE = 0.15f to 0.5f
        val FOOT = 0.5f to 0.975f
        val TOP = 0.5f to 0.012f
        val MARK_MIDDLE = 0.86f to 0.139f
        val MARK_CORNER = 0.897f to 0.093f
    }
}
