package com.callbackdev.thatsthenumber.feature.game

import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetHelp
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import com.callbackdev.thatsthenumber.core.testing.ReadmePicture
import com.callbackdev.thatsthenumber.core.testing.scrollToFoot
import com.callbackdev.thatsthenumber.core.testing.writeReadmePicture
import com.callbackdev.thatsthenumber.feature.game.riddle.RiddleActions
import com.callbackdev.thatsthenumber.feature.game.riddle.RiddleScreen
import com.callbackdev.thatsthenumber.feature.game.riddle.RiddleUiState
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles
import com.callbackdev.thatsthenumber.feature.game.riddle.Riddles.tried
import com.callbackdev.thatsthenumber.feature.game.target.TargetActions
import com.callbackdev.thatsthenumber.feature.game.target.TargetLine
import com.callbackdev.thatsthenumber.feature.game.target.TargetScreen
import com.callbackdev.thatsthenumber.feature.game.target.TargetUiState
import com.callbackdev.thatsthenumber.feature.game.target.Targets
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The README's pictures of Target and the Riddle (`docs/screenshots`), of the games of 14 January
 * 2027, daily #28, played through the real engine.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ReadmePicture.PHONE)
class ReadmeScreenshots {
    @get:Rule val compose = createComposeRule()

    @Before
    fun onlyOnRequest() = ReadmePicture.onlyOnRequest()

    private fun draw(state: TargetUiState) {
        compose.setContent { ThatsTheNumberTheme { TargetScreen(state, TargetActions()) } }
    }

    private fun draw(state: RiddleUiState, dark: Boolean = false) {
        compose.setContent { ThatsTheNumberTheme(darkTheme = dark) { RiddleScreen(state, RiddleActions()) } }
    }

    private fun won(vararg milestones: Milestone) =
        TargetUiState.of(Targets.intermediateWon(), dayToPlay = Level.ADVANCED, milestones = milestones.toList())

    /** Today's Intermediate as it opens, the help asked. */
    @Test
    fun target() {
        val (counted, help) = Target.help(Targets.start(Level.INTERMEDIATE))
        draw(TargetUiState.of(counted, said = Said(TargetLine.Help((help as TargetHelp.Next).equation), id = 1)))
        compose.writeReadmePicture("target")
    }

    /** The same one reached, by a shortest way. */
    @Test
    fun targetFound() {
        draw(won())
        compose.writeReadmePicture("target-found")
    }

    /** Its end, down to the number's card, on a day both games are won. */
    @Test
    fun card() {
        draw(won(Milestone.BOTH_IN_A_DAY))
        compose.scrollToFoot(hasTestTag(GameTags.PAGE))
        compose.writeReadmePicture("card")
    }

    /** Today's Base Riddle two attempts in: the board folded, a number crossed out. */
    @Test
    fun riddle() {
        draw(RiddleUiState.of(Riddles.start(Level.BASE).tried(50, 20), crossed = setOf(24)))
        compose.writeReadmePicture("riddle")
    }

    /** The Advanced one, its number being typed. */
    @Test
    fun riddleTyped() {
        draw(RiddleUiState.of(Riddles.start(Level.ADVANCED).tried(550, 950), typed = "93"))
        compose.writeReadmePicture("riddle-typed")
    }

    /** The Base one found, on a dark page. */
    @Test
    fun dark() {
        val found = Riddles.start(Level.BASE).tried(50, 20, 31)
        draw(RiddleUiState.of(found, dayToPlay = Level.INTERMEDIATE), dark = true)
        compose.writeReadmePicture("dark")
    }
}
