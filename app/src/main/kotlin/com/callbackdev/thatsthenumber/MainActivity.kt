package com.callbackdev.thatsthenumber

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.callbackdev.thatsthenumber.core.data.FirstRunRepository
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
 * and the default dress until the player chooses otherwise, on the settings page to come. It opens
 * on the first run while the phone has not been through it (PLANNING.md §4.17), else on the start
 * page.
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var settings: SettingsRepository

    @Inject lateinit var firstRun: FirstRunRepository

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            // Nothing is drawn until the settings are read: a page in the wrong dress, then the
            // right one, is worse than the window's own ground for a moment.
            val chosen by settings.settings.collectAsStateWithLifecycle(initialValue = null)
            // Asked once an activity: the shell's first page. Once the run is behind the phone, a
            // page the shell restores is where the player was, whatever this says.
            val firstRunDue by produceState<Boolean?>(null) { value = firstRun.due() }
            val current = chosen ?: return@setContent
            val due = firstRunDue ?: return@setContent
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
                    ThatsTheNumberRoot(firstRunDue = due)
                }
            }
        }
    }
}
