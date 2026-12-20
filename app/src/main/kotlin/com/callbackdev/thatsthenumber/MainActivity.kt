package com.callbackdev.thatsthenumber

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.designsystem.sound.Feel
import com.callbackdev.thatsthenumber.core.designsystem.sound.LocalFeel
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.model.Motion
import com.callbackdev.thatsthenumber.core.model.ThemeMode
import com.callbackdev.thatsthenumber.shell.ThatsTheNumberRoot
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

/**
 * The one activity, edge to edge, in the appearance the settings keep: the phone's light or dark
 * and the default dress until the player chooses otherwise, on the settings page to come.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var settings: SettingsRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Nothing is drawn until the settings are read: a page in the wrong dress, then the
            // right one, is worse than the window's own ground for a moment.
            val chosen by settings.settings.collectAsStateWithLifecycle(initialValue = null)
            val current = chosen ?: return@setContent
            ThatsTheNumberTheme(
                darkTheme = when (current.themeMode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                },
                palette = current.palette,
                font = current.font,
                // Less is a fade everywhere, full is every movement; as the phone, its own (§7.7).
                reducedMotion = when (current.motion) {
                    Motion.SYSTEM -> null
                    Motion.LESS -> true
                    Motion.FULL -> false
                },
            ) {
                // The sounds and the vibration, each under its switch (PLANNING.md §7.7).
                CompositionLocalProvider(LocalFeel provides Feel(sound = current.sound, haptics = current.haptics)) {
                    ThatsTheNumberRoot()
                }
            }
        }
    }
}
