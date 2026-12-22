package com.callbackdev.thatsthenumber.feature.lattice

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.page.PageTags
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeSpot
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.testing.ReadmePicture
import com.callbackdev.thatsthenumber.core.testing.writeReadmePicture
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.filled
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.grid
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.noted
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.open
import com.callbackdev.thatsthenumber.feature.lattice.LatticeGame.solved
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The README's pictures of the Lattice (`docs/screenshots`), of the seventh grid of 12 at the
 * intermediate level.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ReadmePicture.PHONE)
class ReadmeScreenshots {
    @get:Rule val compose = createComposeRule()

    @Before
    fun onlyOnRequest() = ReadmePicture.onlyOnRequest()

    private fun draw(state: LatticeUiState) {
        compose.setContent { ThatsTheNumberTheme { LatticeScreen(state, LatticeActions()) } }
    }

    /** Its page, half the ladder climbed. */
    @Test
    fun lattices() {
        val state = LatticePageUiState.of(LatticePages.half())
        compose.setContent { ThatsTheNumberTheme { LatticePageScreen(state, LatticePageActions()) } }
        compose.writeReadmePicture("lattices")
    }

    /** The grid half filled, with a few notes and a cell chosen. */
    @Test
    fun lattice() {
        val state = grid().filled(17).noted(5)
        draw(LatticeUiState.of(state, chosen = state.open().first()))
        compose.writeReadmePicture("lattice")
    }

    /** The same one solved, down to its next. */
    @Test
    fun end() {
        draw(LatticeUiState.of(grid().solved(), next = LatticeSpot(12, Level.INTERMEDIATE, 7)))
        compose.onNodeWithTag(PageTags.NEXT_ONWARD).performScrollTo()
        compose.writeReadmePicture("lattice-end")
    }
}
