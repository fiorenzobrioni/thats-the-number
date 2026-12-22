package com.callbackdev.thatsthenumber.feature.onboarding

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.testing.ReadmePicture
import com.callbackdev.thatsthenumber.core.testing.writeReadmePicture
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The README's picture of the first run (`docs/screenshots`): its welcome.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ReadmePicture.PHONE)
class ReadmeScreenshots {
    @get:Rule val compose = createComposeRule()

    @Before
    fun onlyOnRequest() = ReadmePicture.onlyOnRequest()

    @Test
    fun firstRun() {
        compose.setContent {
            ThatsTheNumberTheme { OnboardingScreen(OnboardingStep.WELCOME, Level.INTERMEDIATE, OnboardingActions()) }
        }
        compose.writeReadmePicture("first-run")
    }
}
