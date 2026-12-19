package com.callbackdev.thatsthenumber.shell

import androidx.compose.material3.Surface
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The provisional start page, with its way into today's Target and Riddle, in the three languages, both
 * themes and the sizes every page is held to.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class StartPageTest {
    @get:Rule val compose = createComposeRule()

    private val touched = mutableListOf<Pair<GameKind, Level>>()

    private fun draw(dark: Boolean = false) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) {
                Surface {
                    StartPage(onGame = { kind, level ->
                        touched +=
                            kind to level
                    })
                }
            }
        }
    }

    @Test
    fun `says the name, and that the new daily is being built`() {
        draw()
        compose.onNodeWithContentDescription("That’s The Number").assertIsDisplayed()
        compose.onNodeWithContentDescription("The new daily is being built").assertIsDisplayed()
        // The capitals are drawn: TalkBack gets the words.
        compose.onAllNodesWithText("THAT’S THE NUMBER").assertCountEquals(0)
        compose.assertAccessible()
        compose.writeScreenshot("start")
    }

    @Test
    fun `opens today's Target and Riddle at each level`() {
        draw()
        compose.onNodeWithText("Today’s Target").assertIsDisplayed()
        compose.onNodeWithText("Today’s Riddle").assertExists()
        val every = GameKind.entries.flatMap { kind -> Level.entries.map { kind to it } }
        every.forEach { (kind, level) ->
            compose.onNodeWithTag(ShellTags.game(kind, level)).performScrollTo().performClick()
        }
        assertThat(touched).containsExactlyElementsIn(every).inOrder()
        compose.onAllNodesWithText("Intermediate").assertCountEquals(2)
    }

    @Test
    fun `dark`() {
        draw(dark = true)
        compose.writeScreenshot("start-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian`() {
        draw()
        compose.onNodeWithContentDescription("That’s The Number").assertIsDisplayed()
        compose.onNodeWithContentDescription("Il nuovo gioco del giorno è in costruzione").assertIsDisplayed()
        compose.onNodeWithText("Bersaglio di oggi").assertIsDisplayed()
        compose.onNodeWithText("Indovinello di oggi").assertExists()
        compose.onAllNodesWithText("Intermedio").assertCountEquals(2)
        compose.writeScreenshot("start-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        draw()
        compose.onNodeWithContentDescription("El nuevo juego del día está en construcción").assertIsDisplayed()
        compose.onNodeWithText("Diana de hoy").assertIsDisplayed()
        compose.onNodeWithText("Adivinanza de hoy").assertExists()
        compose.onAllNodesWithText("Avanzado").assertCountEquals(2)
        compose.writeScreenshot("start-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `on a small phone at twice the text size`() {
        draw()
        compose.walkPage(hasTestTag(ShellTags.PAGE), "start-large-text")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `on an open foldable`() {
        draw()
        compose.walkPage(hasTestTag(ShellTags.PAGE), "start-foldable")
    }
}
