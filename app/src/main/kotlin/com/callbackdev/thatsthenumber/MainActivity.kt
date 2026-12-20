package com.callbackdev.thatsthenumber

import android.content.Intent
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
import com.callbackdev.thatsthenumber.core.data.TodayDoor
import com.callbackdev.thatsthenumber.core.designsystem.sound.Feel
import com.callbackdev.thatsthenumber.core.designsystem.sound.LocalFeel
import com.callbackdev.thatsthenumber.core.designsystem.theme.ThatsTheNumberTheme
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Motion
import com.callbackdev.thatsthenumber.core.model.ThemeMode
import com.callbackdev.thatsthenumber.shell.ThatsTheNumberRoot
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.MutableStateFlow
import javax.inject.Inject

/**
 * The one activity, edge to edge, in the appearance the settings keep: the phone's light or dark
 * and the default dress until the player chooses otherwise, on the settings page to come. It opens
 * on the first run while the phone has not been through it (PLANNING.md §4.17), else on the start
 * page. A row of the home-screen card opens its game of today (`TodayDoor`, PLANNING.md §8), at a
 * cold start and when the app is already open (`singleTask`).
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    @Inject lateinit var settings: SettingsRepository

    @Inject lateinit var firstRun: FirstRunRepository

    private val todayRequest = MutableStateFlow<GameKind?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        // A page restored after the system took the process away is not asked again.
        if (savedInstanceState == null) takeRequest(intent)
        setContent {
            val request by todayRequest.collectAsStateWithLifecycle()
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
                    ThatsTheNumberRoot(
                        firstRunDue = due,
                        todayRequest = request,
                        onTodayRequestHandled = { todayRequest.value = null },
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        takeRequest(intent)
    }

    /** The game of today a card's row asked for, once per touch. */
    private fun takeRequest(intent: Intent?) {
        val kind = TodayDoor.kindOf(intent) ?: return
        intent?.removeExtra(TodayDoor.EXTRA_TODAY_GAME)
        todayRequest.value = kind
    }
}
