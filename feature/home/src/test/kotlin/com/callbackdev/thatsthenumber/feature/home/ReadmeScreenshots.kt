package com.callbackdev.thatsthenumber.feature.home

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.testing.ReadmePicture
import com.callbackdev.thatsthenumber.core.testing.writeReadmePicture
import com.callbackdev.thatsthenumber.feature.home.Scenes.firstWeek
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The README's picture of the start page (`docs/screenshots`), on Wednesday 23 December 2026, the
 * first week of the dailies played and today half done.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ReadmePicture.PHONE)
class ReadmeScreenshots {
    @get:Rule val compose = createComposeRule()

    @Before
    fun onlyOnRequest() = ReadmePicture.onlyOnRequest()

    @Test
    fun start() {
        compose.setContent {
            ThatsTheNumberTheme {
                HomeScreen(
                    state = firstWeek,
                    onDaily = { _, _, _ -> },
                    onMonth = {},
                    onDay = {},
                    onLevel = { _, _ -> },
                    onTakeUpFree = {},
                    onNewFree = {},
                    onNotebook = {},
                    onProgress = {},
                    onSettings = {},
                    onSlide = {},
                    onLattice = {},
                )
            }
        }
        compose.writeReadmePicture("start")
    }
}
