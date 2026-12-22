package com.callbackdev.thatsthenumber.core.designsystem.page

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.designsystem.theme.dressScheme
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/** A game page's quiet action (PLANNING.md §7.28): one that looks quiet and still answers, and one held on. */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class QuietActionTest {
    @get:Rule val compose = createComposeRule()

    private val pressed = mutableListOf<String>()
    private var notes by mutableStateOf(false)

    private fun draw() = compose.setContent {
        ThatsTheNumberTheme(darkTheme = false, palette = AppPalette.VIVID, reducedMotion = true) {
            Row {
                QuietAction("Undo", { pressed += "Undo" }, Modifier.width(100.dp), quiet = true)
                QuietAction("Start again", { pressed += "Start again" }, Modifier.width(100.dp), enabled = false)
                QuietAction("Notes", { notes = !notes }, Modifier.width(100.dp), held = notes)
            }
        }
    }

    @Test
    fun `a quiet one still answers, one not enabled takes no touch`() {
        draw()
        compose.onNodeWithText("Undo").assertIsEnabled().performClick()
        compose.onNodeWithText("Start again").assertIsNotEnabled().performClick()
        assertThat(pressed).containsExactly("Undo")
    }

    @Test
    fun `one held is a switch, filled while it is on`() {
        draw()
        val scheme = dressScheme(AppPalette.VIVID, false)
        compose.onNodeWithText("Notes")
            .assert(SemanticsMatcher.expectValue(SemanticsProperties.Role, Role.Switch))
            .assertIsOff()
        assertThat(ground()).isEqualTo(scheme.surfaceContainerHighest.toArgb())
        // Turned on from here: a touch would leave the shade of the focus it takes on the ground.
        compose.runOnIdle { notes = true }
        assertThat(ground()).isEqualTo(scheme.inverseSurface.toArgb())
        compose.onNodeWithText("Notes").assertIsOn().performClick()
        compose.onNodeWithText("Notes").assertIsOff()
    }

    /** The ground of "Notes", above its word. */
    private fun ground(): Int = compose.onNodeWithText("Notes").captureToImage().toPixelMap()
        .let { it[it.width / 2, it.height / 8].toArgb() }
}
