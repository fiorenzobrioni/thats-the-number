package com.callbackdev.thatsthenumber.widget.config

import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.model.WidgetLook
import com.callbackdev.thatsthenumber.core.testing.ReadmePicture
import com.callbackdev.thatsthenumber.core.testing.writeReadmePicture
import com.callbackdev.thatsthenumber.widget.WidgetSamples
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

/**
 * The README's picture of the home-screen card (`docs/screenshots`): its settings page on a dark
 * phone, the real card above its choices.
 */
@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(qualifiers = ReadmePicture.PHONE)
class ReadmeScreenshots {
    @get:Rule val compose = createComposeRule()

    @Before
    fun onlyOnRequest() = ReadmePicture.onlyOnRequest()

    @Test
    fun homeCard() {
        compose.setContent {
            ThatsTheNumberTheme(darkTheme = true) {
                WidgetConfigScreen(
                    look = WidgetLook(),
                    preview = WidgetSamples.model(),
                    placed = null,
                    onLook = {},
                    onOpacityDrag = {},
                    onOpacityDone = {},
                    onDone = {},
                )
            }
        }
        compose.writeReadmePicture("home-card")
    }
}
