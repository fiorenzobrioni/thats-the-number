package com.callbackdev.thatsthenumber.feature.progress

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.DayTicker
import com.callbackdev.thatsthenumber.core.data.ProgressRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject
import javax.inject.Provider

/**
 * The progress page (PLANNING.md §4.8, §7.17): every figure computed from the counted games as they
 * are now, never kept, off the main thread (the shortest ways are the solver's to find).
 *
 * The game and the level looked at are the page's saved state, never stored, so a page the system
 * took away comes back on them. Today is [DayTicker]'s, collected only while the page is seen
 * (`WhileSubscribed`): at midnight a streak that ended is drawn ended; a milestone's day is read in
 * the phone's zone through [DailyCalendar], anew each time.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProgressViewModel @Inject constructor(
    ticker: DayTicker,
    progress: ProgressRepository,
    settings: SettingsRepository,
    private val calendar: Provider<DailyCalendar>,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    /** What the player chose on the page, as it is saved. */
    private val held: Flow<Pair<GameKind?, Level?>> = combine(
        savedState.getStateFlow<String?>(KIND, null),
        savedState.getStateFlow<String?>(LEVEL, null),
    ) { kind, level -> kind?.let(GameKind::valueOf) to level?.let(Level::valueOf) }

    /** The page; null until what is kept is read. */
    val state: StateFlow<ProgressUiState?> = ticker.dates
        .flatMapLatest { today ->
            combine(progress.games, progress.milestones, settings.settings, held) { games, unlocked, settings, held ->
                val calendar = calendar.get()
                ProgressUiState.of(
                    games = games,
                    milestones = unlocked.mapValues { (_, at) -> calendar.dateOf(at) },
                    settings = settings,
                    today = today,
                    kind = held.first,
                    level = held.second,
                )
            }
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), null)

    /** [kind]'s statistics shown, at the level held (PLANNING.md §7.17). */
    fun showKind(kind: GameKind) {
        savedState[KIND] = kind.name
    }

    /** The statistics shown at [level]; it stays as the game changes. */
    fun showLevel(level: Level) {
        savedState[LEVEL] = level.name
    }

    private companion object {
        const val KIND = "kind"
        const val LEVEL = "level"

        /** A turn of the phone is not a page left: the flows live through it. */
        const val STOP_AFTER_MILLIS = 5_000L
    }
}
