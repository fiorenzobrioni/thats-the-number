package com.callbackdev.thatsthenumber.feature.onboarding

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.FirstRunRepository
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import javax.inject.Inject

/**
 * The first run's model (PLANNING.md §4.17, §7.20): the level page's choice kept as both games'
 * level, and the run's end, which begins the guided game, or does not, and marks the run done
 * either way. What page the run stands on is the page's own, kept through the process gone.
 */
@HiltViewModel
class OnboardingViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val games: GameRepository,
    private val firstRun: FirstRunRepository,
) : ViewModel() {
    private val finishing = MutableStateFlow(false)

    /** True once the run's end is asked for: its buttons take no second touch. */
    val isFinishing: StateFlow<Boolean> = finishing.asStateFlow()

    /**
     * "Continue" on the level page (Open 59): [level] becomes both games' level. From then each is
     * its own, in Settings, on a daily's page and in free play.
     */
    fun keepLevel(level: Level) {
        viewModelScope.launch {
            withContext(NonCancellable) {
                settings.setLevel(GameKind.TARGET, level)
                settings.setLevel(GameKind.RIDDLE, level)
            }
        }
    }

    /**
     * The run's end: the guided game begun or taken up when [guided], the first run done; then
     * [onDone] hears the guided game's id, or null for the start page ("I know how to play").
     */
    fun finish(guided: Boolean, onDone: (Long?) -> Unit) {
        if (finishing.value) return
        finishing.value = true
        viewModelScope.launch {
            val id = withContext(NonCancellable) {
                val id = if (guided) games.guidedGame() else null
                firstRun.done()
                id
            }
            onDone(id)
        }
    }
}
