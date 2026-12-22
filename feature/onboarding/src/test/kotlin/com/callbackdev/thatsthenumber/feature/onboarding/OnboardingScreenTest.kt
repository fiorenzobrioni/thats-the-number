package com.callbackdev.thatsthenumber.feature.onboarding

import androidx.activity.OnBackPressedDispatcher
import androidx.activity.compose.LocalOnBackPressedDispatcherOwner
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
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
 * The first run drawn (PLANNING.md §7.20, §4.12): its three pages, the step heard with each heading,
 * the wide button in one place and the quiet way past on the last; the level chosen for both games,
 * the system's back a page back, the run taken up on its second page after the process is gone; in
 * the three languages, dark, at twice the text size and on an open foldable.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class OnboardingScreenTest {
    @get:Rule val compose = createComposeRule()

    private val touched = mutableListOf<String>()

    private val actions = OnboardingActions(
        next = { touched += "next" },
        back = { touched += "back" },
        level = { touched += "level $it" },
        finish = { touched += "finish $it" },
    )

    private fun draw(step: OnboardingStep, level: Level = Level.INTERMEDIATE, dark: Boolean = false) {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = dark) { OnboardingScreen(step, level, actions) }
        }
    }

    private fun heading(where: String) = SemanticsMatcher("heading with «$where»") { node ->
        node.config.getOrNull(SemanticsProperties.Heading) != null &&
            node.config.getOrNull(SemanticsProperties.StateDescription) == where
    }

    @Test
    fun `the welcome - the mark, the name and three promises, one button`() {
        draw(OnboardingStep.WELCOME)
        compose.onNodeWithTag(OnboardingTags.MARK).assertIsDisplayed()
        compose.onNode(heading("Step 1 of 3")).assertIsDisplayed()
        compose.onNodeWithContentDescription("That’s The Number").assertIsDisplayed()
        compose.onNodeWithText("A number to build, a number to find.").assertIsDisplayed()
        compose.onNodeWithText("Two numbers a day").assertIsDisplayed()
        compose.onNodeWithText(
            "The same for everyone, at three levels. And beside them, unhurried, Slide and Lattice.",
        ).assertIsDisplayed()
        compose.onNodeWithText("Something true about each").assertIsDisplayed()
        compose.onNodeWithText("No account, no ads. That’s The Number sends nothing.").assertIsDisplayed()
        compose.onNodeWithTag(OnboardingTags.SKIP).assertDoesNotExist()
        compose.onNodeWithText("Begin").performClick()
        assertThat(touched).containsExactly("next")
        compose.assertAccessible()
        compose.writeScreenshot("onboarding-welcome")
    }

    @Test
    fun `the welcome, dark`() {
        draw(OnboardingStep.WELCOME, dark = true)
        compose.assertAccessible()
        compose.writeScreenshot("onboarding-welcome-dark")
    }

    @Test
    fun `the level - one choice for the day's two games, Intermediate until changed`() {
        draw(OnboardingStep.LEVEL)
        compose.onNode(heading("Step 2 of 3")).assertIsDisplayed()
        compose.onNodeWithText("Where shall we start?").assertIsDisplayed()
        compose.onNodeWithText("For the day’s two games. Each can be changed later, on its own.").assertIsDisplayed()
        compose.onNodeWithTag(OnboardingTags.level(Level.INTERMEDIATE)).assertIsSelected()
        compose.onNodeWithTag(OnboardingTags.level(Level.BASE)).assertIsNotSelected()
        compose.onNodeWithText("Larger numbers, for a practised hand.").assertIsDisplayed()
        compose.onNodeWithTag(OnboardingTags.level(Level.ADVANCED)).performClick()
        compose.onNodeWithText("Continue").performClick()
        assertThat(touched).containsExactly("level ADVANCED", "next").inOrder()
        compose.assertAccessible()
        compose.writeScreenshot("onboarding-level")
    }

    @Test
    fun `the first game - the guided game at rest, and two ways on`() {
        draw(OnboardingStep.FIRST_GAME)
        compose.onNode(heading("Step 3 of 3")).assertIsDisplayed()
        compose.onNodeWithText("Your first game").assertIsDisplayed()
        compose.onNodeWithTag(OnboardingTags.GUIDED).assertIsDisplayed()
        compose.onNodeWithText("Play the first game").performClick()
        compose.onNodeWithText("I know how to play").performClick()
        assertThat(touched).containsExactly("finish true", "finish false").inOrder()
        compose.assertAccessible()
        compose.writeScreenshot("onboarding-first-game")
    }

    @Test
    fun `the wide button stands in one place on every page`() {
        var step by mutableStateOf(OnboardingStep.WELCOME)
        compose.setContent { ThatsTheNumberTheme { OnboardingScreen(step, Level.INTERMEDIATE, actions) } }
        val tops = OnboardingStep.entries.map {
            step = it
            compose.waitForIdle()
            compose.onNodeWithTag(OnboardingTags.PRIMARY).fetchSemanticsNode().boundsInRoot.top
        }
        assertThat(tops.toSet()).hasSize(1)
    }

    @Test
    fun `the run - on through its pages, back a page with the system's back`() {
        var back: OnBackPressedDispatcher? = null
        val kept = mutableListOf<Level>()
        val finished = mutableListOf<Boolean>()
        compose.setContent {
            // The system's back, as the test's activity hears it.
            back = LocalOnBackPressedDispatcherOwner.current?.onBackPressedDispatcher
            ThatsTheNumberTheme {
                OnboardingRun(finishing = false, onKeepLevel = { kept += it }, onFinish = { finished += it })
            }
        }
        compose.onNodeWithText("Begin").performClick()
        compose.onNodeWithTag(OnboardingTags.level(Level.BASE)).performClick()
        compose.runOnIdle { checkNotNull(back).onBackPressed() }
        compose.onNodeWithText("Begin").assertIsDisplayed()
        compose.onNodeWithText("Begin").performClick()
        // The choice made before going back is still the run's.
        compose.onNodeWithTag(OnboardingTags.level(Level.BASE)).assertIsSelected()
        compose.onNodeWithText("Continue").performClick()
        assertThat(kept).containsExactly(Level.BASE)
        compose.onNodeWithText("Play the first game").performClick()
        assertThat(finished).containsExactly(true)
    }

    @Test
    fun `the process gone on the second page, the run starts again there`() {
        val restoration = StateRestorationTester(compose)
        restoration.setContent {
            ThatsTheNumberTheme { OnboardingRun(finishing = false, onKeepLevel = {}, onFinish = {}) }
        }
        compose.onNodeWithText("Begin").performClick()
        compose.onNodeWithTag(OnboardingTags.level(Level.ADVANCED)).performClick()
        restoration.emulateSavedInstanceStateRestore()
        compose.onNodeWithText("Where shall we start?").assertIsDisplayed()
        compose.onNodeWithTag(OnboardingTags.level(Level.ADVANCED)).assertIsSelected()
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian`() {
        draw(OnboardingStep.LEVEL)
        compose.onNode(heading("Passo 2 di 3")).assertIsDisplayed()
        compose.onNodeWithText("Da dove cominciamo?").assertIsDisplayed()
        compose.onNodeWithText(
            "Per i due giochi del giorno. Ognuno si potrà cambiare poi, da solo.",
        ).assertIsDisplayed()
        compose.onNodeWithText("Intermedio").assertIsDisplayed()
        compose.onNodeWithText("Continua").assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("onboarding-level-it")
    }

    @Test
    @Config(qualifiers = "it-rIT-w360dp-h800dp-xxhdpi")
    fun `the welcome whole on a small phone, in Italian`() = wholeWelcome(
        "Uguali per tutti, su tre livelli. E accanto, senza fretta, Scorri e Reticolo.",
        "Cominciamo",
    )

    @Test
    @Config(qualifiers = "es-rES-w360dp-h800dp-xxhdpi")
    fun `the welcome whole on a small phone, in Spanish`() = wholeWelcome(
        "Los mismos para todos, en tres niveles. Y al lado, sin prisa, Desliza y Retículo.",
        "Empezar",
    )

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h800dp-xxhdpi")
    fun `the welcome whole on a small phone, in English`() = wholeWelcome(
        "The same for everyone, at three levels. And beside them, unhurried, Slide and Lattice.",
        "Begin",
    )

    /** The page at 360 dp has nothing below what is seen: its promises stand whole over the button. */
    private fun wholeWelcome(daily: String, begin: String) {
        draw(OnboardingStep.WELCOME)
        compose.onNodeWithText(daily).assertIsDisplayed()
        compose.onNodeWithText(begin).assertIsDisplayed()
        val scroll = compose.onNodeWithTag(OnboardingTags.PAGE).fetchSemanticsNode()
            .config.getOrNull(SemanticsProperties.VerticalScrollAxisRange)
        assertThat(scroll?.maxValue?.invoke() ?: 0f).isEqualTo(0f)
        compose.assertAccessible()
        compose.writeScreenshot("onboarding-welcome-360-${begin.lowercase()}")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        draw(OnboardingStep.FIRST_GAME)
        compose.onNodeWithText("Tu primera partida").assertIsDisplayed()
        compose.onNodeWithText("Ya sé cómo se juega").assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("onboarding-first-game-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size, the welcome`() {
        draw(OnboardingStep.WELCOME)
        compose.walkPage(hasTestTag(OnboardingTags.PAGE), "onboarding-welcome-large")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size, the level`() {
        draw(OnboardingStep.LEVEL)
        compose.walkPage(hasTestTag(OnboardingTags.PAGE), "onboarding-level-large")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `at twice the text size, the first game`() {
        draw(OnboardingStep.FIRST_GAME)
        compose.walkPage(hasTestTag(OnboardingTags.PAGE), "onboarding-first-game-large")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `on an open foldable`() {
        draw(OnboardingStep.WELCOME)
        compose.walkPage(hasTestTag(OnboardingTags.PAGE), "onboarding-welcome-foldable")
    }
}
