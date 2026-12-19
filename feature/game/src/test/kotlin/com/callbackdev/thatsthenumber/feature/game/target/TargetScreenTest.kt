package com.callbackdev.thatsthenumber.feature.game.target

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetHelp
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.testing.assertAccessible
import com.callbackdev.thatsthenumber.core.testing.walkPage
import com.callbackdev.thatsthenumber.core.testing.writeScreenshot
import com.callbackdev.thatsthenumber.feature.game.GameTags
import com.callbackdev.thatsthenumber.feature.game.Said
import com.callbackdev.thatsthenumber.feature.game.target.Targets.free
import com.callbackdev.thatsthenumber.feature.game.target.Targets.intermediateWon
import com.callbackdev.thatsthenumber.feature.game.target.Targets.start
import com.callbackdev.thatsthenumber.feature.game.target.Targets.step
import com.google.common.truth.Truth.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * Target's page drawn from its states (PLANNING.md §7.3, §7.5, §7.8, §7.9): the day's game at the
 * three levels, a step made, a number and an operation chosen, a refusal, the help, one number
 * left, a number found and a game given up, a free game asked about and left, a practice; in the
 * three languages, dark, on a 320dp phone, at twice the text size and on an open foldable; each
 * checked for TalkBack's labels and a finger's targets.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = "en-rGB-w411dp-h891dp-xxhdpi")
class TargetScreenTest {
    @get:Rule val compose = createComposeRule()

    private val touched = mutableListOf<String>()

    private val actions = TargetActions(
        onBack = { touched += "back" },
        onNumber = { touched += "number $it" },
        onOperation = { touched += "operation $it" },
        onUndo = { touched += "undo" },
        onStartAgain = { touched += "start again" },
        onHelp = { touched += "help" },
        onGiveUp = { touched += "give up" },
        onLevel = { touched += "level $it" },
        onLeave = { touched += "leave" },
        onKeep = { touched += "keep" },
        onPractice = { touched += "practice" },
        onAnother = { touched += "another" },
    )

    private fun draw(state: TargetUiState, dark: Boolean = false) {
        compose.setContent { ThatsTheNumberTheme(darkTheme = dark) { TargetScreen(state, actions) } }
    }

    /** The day's Intermediate after 25 + 6, the 31 chosen and × held: a game in the middle. */
    private fun intermediateUnderWay(): TargetUiState {
        val game = start(Level.INTERMEDIATE).step(25, Operation.PLUS, 6)
        return TargetUiState.of(game, chosen = 0, operation = Operation.TIMES)
    }

    /** The day's Advanced, with one step made. */
    private fun advancedUnderWay(): TargetUiState =
        TargetUiState.of(start(Level.ADVANCED).step(75, Operation.MINUS, 25))

    private fun given(game: TargetState, dayToPlay: Level? = null, practice: Boolean = false) =
        TargetUiState.of(Target.giveUp(game), dayToPlay = dayToPlay, practice = practice)

    @Test
    fun `the day's Base, as it opens`() {
        draw(TargetUiState.of(start(Level.BASE)))
        compose.onNodeWithContentDescription("Target · #28").assertIsDisplayed()
        compose.onNodeWithContentDescription("Target: 13").assertIsDisplayed()
        compose.onNodeWithText("Reach the target. Each number once; not all are needed.").assertIsDisplayed()
        // Three operations at the base level, and nothing to undo yet.
        compose.onNodeWithContentDescription("plus").assertIsDisplayed()
        compose.onNodeWithContentDescription("minus").assertIsDisplayed()
        compose.onNodeWithContentDescription("times").assertIsDisplayed()
        compose.onNodeWithContentDescription("divided by").assertDoesNotExist()
        compose.onNodeWithTag(GameTags.UNDO).assertIsNotEnabled()
        compose.onNodeWithTag(GameTags.START_AGAIN).assertIsNotEnabled()
        compose.onNodeWithTag(GameTags.HELP).assertIsEnabled()
        compose.onNodeWithTag(GameTags.GIVE_UP).assertIsEnabled()
        compose.onNodeWithTag(GameTags.STEPS).assertDoesNotExist()
        compose.assertAccessible()
        compose.writeScreenshot("target-base")
    }

    @Test
    fun `a game in the middle reads its numbers, its choice and its steps`() {
        draw(intermediateUnderWay())
        compose.onNodeWithContentDescription("Target: 176").assertIsDisplayed()
        compose.onNodeWithContentDescription("31, chosen").assertIsDisplayed()
        compose.onNodeWithContentDescription("times, chosen").assertIsDisplayed()
        compose.onNodeWithContentDescription("divided by").assertIsDisplayed()
        compose.onNodeWithContentDescription("25 plus 6 makes 31").assertIsDisplayed()
        compose.onNodeWithTag(GameTags.UNDO).assertIsEnabled()
        compose.onNodeWithTag(GameTags.START_AGAIN).assertIsEnabled()
        compose.assertAccessible()
        compose.writeScreenshot("target-intermediate")
    }

    @Test
    fun `every touch is asked of the model`() {
        draw(intermediateUnderWay())
        compose.onNodeWithTag(GameTags.tile("n1")).performClick()
        compose.onNodeWithTag(GameTags.operation(Operation.DIVIDED.name)).performClick()
        compose.onNodeWithTag(GameTags.UNDO).performClick()
        compose.onNodeWithTag(GameTags.START_AGAIN).performClick()
        compose.onNodeWithTag(GameTags.HELP).performClick()
        compose.onNodeWithTag(GameTags.GIVE_UP).performClick()
        compose.onNodeWithText("Advanced").performClick()
        compose.onNodeWithTag(GameTags.BACK).performClick()
        assertThat(touched).containsExactly(
            "number 1",
            "operation DIVIDED",
            "undo",
            "start again",
            "help",
            "give up",
            "level ADVANCED",
            "back",
        ).inOrder()
    }

    @Test
    fun `the day's Advanced`() {
        draw(advancedUnderWay())
        compose.onNodeWithContentDescription("Target: 336").assertIsDisplayed()
        compose.onNodeWithContentDescription("75 minus 25 makes 50").assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("target-advanced")
    }

    @Test
    fun `a refusal says why on the line`() {
        val game = start(Level.INTERMEDIATE)
        draw(TargetUiState.of(game, chosen = 4, said = Said(TargetLine.NotWhole(25, 6), id = 1, places = listOf(4, 0))))
        compose.onNodeWithTag(GameTags.LINE).assertTextEquals("25 ÷ 6 is not a whole number.")
        compose.assertAccessible()
        compose.writeScreenshot("target-refused")
    }

    @Test
    fun `the help names a step, and the player plays it`() {
        val (counted, help) = Target.help(start(Level.INTERMEDIATE))
        val equation = (help as TargetHelp.Next).equation
        draw(TargetUiState.of(counted, said = Said(TargetLine.Help(equation), id = 1)))
        compose.onNodeWithTag(GameTags.LINE)
            .assertTextEquals("Try ${equation.larger} ${sign(equation.operation)} ${equation.smaller}.")
        compose.writeScreenshot("target-help")
    }

    @Test
    fun `one number left says what to do`() {
        val one = start(Level.BASE).step(3, Operation.PLUS, 4).step(7, Operation.PLUS, 4).step(11, Operation.PLUS, 8)
        draw(TargetUiState.of(one))
        compose.onNodeWithTag(GameTags.LINE).assertTextEquals("One number left. Undo a step, or start again.")
        compose.writeScreenshot("target-one-left")
    }

    @Test
    fun `a number found, the shortest way, with the day's next level`() {
        draw(TargetUiState.of(intermediateWon(), dayToPlay = Level.ADVANCED))
        compose.onNodeWithText("That’s the number.").assertIsDisplayed()
        compose.onNodeWithText("2 × 2 × 2 × 2 × 11").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Built in 3 steps.").performScrollTo().assertIsDisplayed()
        // Found the shortest way: no other way is shown.
        compose.onNodeWithText("One way to reach it:").assertDoesNotExist()
        compose.onNodeWithText("Play Advanced").performScrollTo().performClick()
        compose.onNodeWithText("Play it again, as practice").performScrollTo().performClick()
        compose.onNodeWithText("Another one").assertDoesNotExist()
        compose.onNodeWithTag(GameTags.OPERATIONS).assertDoesNotExist()
        assertThat(touched).containsExactly("level ADVANCED", "practice").inOrder()
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-found")
    }

    @Test
    fun `a number found a longer way, with help, is shown a shortest one`() {
        val won = start(Level.BASE).step(4, Operation.PLUS, 4).step(8, Operation.PLUS, 8).step(16, Operation.MINUS, 3)
        draw(TargetUiState.of(won.copy(helps = 1)))
        compose.onNodeWithText("Built in 3 steps, with one help.").performScrollTo().assertIsDisplayed()
        val shortest = checkNotNull(Target.shortestWay(won.setup))
        compose.onNodeWithText(
            if (shortest.size ==
                1
            ) {
                "The shortest way takes one step:"
            } else {
                "The shortest way takes ${shortest.size} steps:"
            },
        ).performScrollTo().assertIsDisplayed()
        // 13 is a prime: no line of factors under it.
        compose.onNodeWithTag(GameTags.END_NUMBER).assertTextEquals("13")
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-found-longer")
    }

    @Test
    fun `a game given up is told the target and one way to it`() {
        draw(given(start(Level.ADVANCED).step(75, Operation.MINUS, 25), dayToPlay = Level.INTERMEDIATE))
        compose.onNodeWithText("The target was 336.").assertIsDisplayed()
        compose.onNodeWithText("One way to reach it:").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Play Intermediate").performScrollTo().assertIsDisplayed()
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-lost")
    }

    @Test
    fun `the day's last level over offers practice alone`() {
        draw(TargetUiState.of(intermediateWon(), dayToPlay = null))
        compose.onNodeWithText("Play it again, as practice").performScrollTo().assertIsDisplayed()
        compose.onNodeWithTag(GameTags.NEXT_LEVEL).assertDoesNotExist()
    }

    @Test
    fun `a practice says so on its line and its card`() {
        draw(TargetUiState.of(intermediateWon(), practice = true, dayToPlay = Level.ADVANCED))
        compose.onNodeWithContentDescription("Target · #28 · practice").assertIsDisplayed()
        compose.onNodeWithText("Practice: the day keeps its first result.").performScrollTo().assertIsDisplayed()
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-practice")
    }

    @Test
    fun `a free game asks whether to leave it, in the operations' place`() {
        val game = Target.start(free(Level.INTERMEDIATE)).let { it.step(it.table[0], Operation.PLUS, it.table[1]) }
        draw(TargetUiState.of(game, asking = true))
        compose.onNodeWithContentDescription("Target · Intermediate").assertIsDisplayed()
        compose.onNodeWithText("Leave this one?").assertIsDisplayed()
        compose.onNodeWithTag(GameTags.OPERATIONS).assertDoesNotExist()
        compose.onNodeWithTag(GameTags.level(Level.BASE)).assertDoesNotExist()
        compose.onNodeWithText("Keep playing").performScrollTo().performClick()
        compose.onNodeWithText("Leave it").performScrollTo().performClick()
        assertThat(touched).containsExactly("keep", "leave").inOrder()
        compose.assertAccessible()
        compose.writeScreenshot("target-free-asked")
    }

    @Test
    fun `a free game left says so, and another is one touch away`() {
        val game = Target.start(free(Level.BASE)).let { it.step(it.table[0], Operation.PLUS, it.table[1]) }
        draw(TargetUiState.of(Target.leave(game)))
        compose.onNodeWithText("Left").performScrollTo().assertIsDisplayed()
        compose.onNodeWithText("Another one").performScrollTo().performClick()
        compose.onNodeWithText("Play it again, as practice").assertDoesNotExist()
        assertThat(touched).containsExactly("another")
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-free-left")
    }

    @Test
    fun `dark`() {
        draw(intermediateUnderWay(), dark = true)
        compose.writeScreenshot("target-intermediate-dark")
    }

    @Test
    fun `found, dark`() {
        draw(TargetUiState.of(intermediateWon(), dayToPlay = Level.ADVANCED), dark = true)
        compose.writeScreenshot("target-found-dark")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian`() {
        draw(intermediateUnderWay())
        compose.onNodeWithContentDescription("Bersaglio · #28").assertIsDisplayed()
        compose.onNodeWithContentDescription("Bersaglio: 176").assertIsDisplayed()
        compose.onNodeWithContentDescription("31, scelto").assertIsDisplayed()
        compose.onNodeWithContentDescription("per, scelta").assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("target-intermediate-it")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, a refusal and the end`() {
        draw(TargetUiState.of(start(Level.INTERMEDIATE), said = Said(TargetLine.NotWhole(25, 6), id = 1)))
        compose.onNodeWithTag(GameTags.LINE).assertTextEquals("25 ÷ 6 non dà un numero intero.")
        compose.writeScreenshot("target-refused-it")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, a game given up`() {
        draw(given(start(Level.ADVANCED), dayToPlay = Level.INTERMEDIATE))
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-lost-it")
    }

    @Test
    @Config(qualifiers = "it-rIT-w411dp-h891dp-xxhdpi")
    fun `in Italian, a number found`() {
        draw(TargetUiState.of(intermediateWon(), dayToPlay = Level.ADVANCED))
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-found-it")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish`() {
        draw(intermediateUnderWay())
        compose.onNodeWithContentDescription("Diana · #28").assertIsDisplayed()
        compose.onNodeWithContentDescription("31, elegido").assertIsDisplayed()
        compose.assertAccessible()
        compose.writeScreenshot("target-intermediate-es")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, a game given up and a number found`() {
        draw(given(start(Level.ADVANCED), dayToPlay = Level.INTERMEDIATE))
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-lost-es")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, a number found`() {
        draw(TargetUiState.of(intermediateWon(), dayToPlay = Level.ADVANCED))
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-found-es")
    }

    @Test
    @Config(qualifiers = "es-rES-w411dp-h891dp-xxhdpi")
    fun `in Spanish, a free game asked about`() {
        val game = Target.start(free(Level.ADVANCED)).let { it.step(it.table[0], Operation.PLUS, it.table[1]) }
        draw(TargetUiState.of(game, asking = true))
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-free-asked-es")
    }

    @Test
    @Config(qualifiers = "en-rGB-w320dp-h568dp-xhdpi")
    fun `six numbers are whole on a 320dp phone`() {
        draw(TargetUiState.of(start(Level.ADVANCED), chosen = 5, operation = Operation.TIMES))
        val width = compose.onRoot().fetchSemanticsNode().boundsInRoot.width
        val tiles = (0 until 6).map { compose.onNodeWithTag(GameTags.tile("n$it")).fetchSemanticsNode().boundsInRoot }
        tiles.forEach {
            assertThat(it.left).isAtLeast(0f)
            assertThat(it.right).isAtMost(width)
        }
        // No two tiles stand on each other.
        for (a in tiles.indices) {
            for (b in a + 1 until tiles.size) assertThat(tiles[a].overlaps(tiles[b])).isFalse()
        }
        // Each of the four operations keeps a finger's room.
        compose.assertAccessible()
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-advanced-320")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `on a small phone at twice the text size`() {
        draw(intermediateUnderWay())
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-large-text")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `a number found, at twice the text size`() {
        draw(TargetUiState.of(intermediateWon(), dayToPlay = Level.ADVANCED))
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-found-large-text")
    }

    @Test
    @Config(qualifiers = "en-rGB-w360dp-h640dp-xhdpi", fontScale = 2f)
    fun `the question, at twice the text size`() {
        val game = Target.start(free(Level.BASE)).let { it.step(it.table[0], Operation.PLUS, it.table[1]) }
        draw(TargetUiState.of(game, asking = true))
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-free-asked-large-text")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `on an open foldable`() {
        draw(advancedUnderWay())
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-foldable")
    }

    @Test
    @Config(qualifiers = "en-rGB-w841dp-h701dp-xxhdpi")
    fun `a number found, on an open foldable`() {
        draw(TargetUiState.of(intermediateWon(), dayToPlay = Level.ADVANCED))
        compose.walkPage(hasTestTag(GameTags.PAGE), "target-found-foldable")
    }
}
