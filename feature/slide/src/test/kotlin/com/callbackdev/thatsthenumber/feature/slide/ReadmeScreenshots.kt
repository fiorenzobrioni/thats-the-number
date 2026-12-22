package com.callbackdev.thatsthenumber.feature.slide

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.testing.ReadmePicture
import com.callbackdev.thatsthenumber.core.testing.writeReadmePicture
import com.callbackdev.thatsthenumber.feature.slide.SlideGame.play
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The README's pictures of Slide (`docs/screenshots`), of the games of 14 January 2027, #28.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ReadmePicture.PHONE)
class ReadmeScreenshots {
    @get:Rule val compose = createComposeRule()

    @Before
    fun onlyOnRequest() = ReadmePicture.onlyOnRequest()

    private fun draw(state: SlideUiState) {
        compose.setContent { ThatsTheNumberTheme { SlideScreen(state, SlideActions()) } }
    }

    /** Its page, the day half played. */
    @Test
    fun slide() {
        val state = SlidePages.page(day = SlidePages.half(), counted = SlidePages.records())
        compose.setContent { ThatsTheNumberTheme { SlidePageScreen(state, SlidePageActions()) } }
        compose.writeReadmePicture("slide")
    }

    /** The day's Advanced Problem, two pushes in. */
    @Test
    fun problem() {
        val game = SlideGame.problem()
        draw(SlideUiState.of(game.play(*checkNotNull(game.setup.way).take(2).toTypedArray())))
        compose.writeReadmePicture("slide-problem")
    }

    /** The day's Advanced Quotients, as it opens. */
    @Test
    fun quotients() {
        draw(SlideUiState.of(SlideGame.quotients()))
        compose.writeReadmePicture("slide-quotients")
    }
}
