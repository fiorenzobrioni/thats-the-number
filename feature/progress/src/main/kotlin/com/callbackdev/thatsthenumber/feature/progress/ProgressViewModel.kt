package com.callbackdev.thatsthenumber.feature.progress

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.DayTicker
import com.callbackdev.thatsthenumber.core.data.LatticeRepository
import com.callbackdev.thatsthenumber.core.data.ProgressRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.SlideRepository
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.model.GameRecord
import com.callbackdev.thatsthenumber.core.model.LatticeRecord
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.SlideRecord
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
 * are now, Slide's and the Lattice's among them, never kept, off the main thread (the shortest ways are the solver's to
 * find).
 *
 * The game, Slide's mode and the level looked at are the page's saved state, never stored, so a page the system
 * took away comes back on them. Today is [DayTicker]'s, collected only while the page is seen
 * (`WhileSubscribed`): at midnight a streak that ended is drawn ended; a milestone's day is read in
 * the phone's zone through [DailyCalendar], anew each time.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProgressViewModel @Inject constructor(
    ticker: DayTicker,
    progress: ProgressRepository,
    slides: SlideRepository,
    lattices: LatticeRepository,
    settings: SettingsRepository,
    private val calendar: Provider<DailyCalendar>,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    /** What the player chose on the page, as it is saved. */
    private val held: Flow<ProgressChoice> = combine(
        savedState.getStateFlow<String?>(GAME, null),
        savedState.getStateFlow<String?>(MODE, null),
        savedState.getStateFlow<String?>(LEVEL, null),
    ) { game, mode, level ->
        ProgressChoice(
            game = game?.let(ProgressGame::valueOf),
            mode = mode?.let(SlideMode::valueOf),
            level = level?.let(Level::valueOf),
        )
    }

    /** Every counted game there is, read together. */
    private class Counted(val games: List<GameRecord>, val slides: List<SlideRecord>, val lattices: List<LatticeRecord>)

    private val counted: Flow<Counted> =
        combine(progress.games, slides.observeCounted(), lattices.observeCounted(), ::Counted)

    /** The page; null until what is kept is read. */
    val state: StateFlow<ProgressUiState?> = ticker.dates
        .flatMapLatest { today ->
            combine(
                counted,
                progress.milestones,
                settings.settings,
                held,
            ) { counted, unlocked, settings, held ->
                val calendar = calendar.get()
                ProgressUiState.of(
                    games = counted.games,
                    slides = counted.slides,
                    lattices = counted.lattices,
                    milestones = unlocked.mapValues { (_, at) -> calendar.dateOf(at) },
                    settings = settings,
                    today = today,
                    choice = held,
                )
            }
        }
        .flowOn(Dispatchers.Default)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), null)

    /** [game]'s statistics shown, at the level held (PLANNING.md §7.17). */
    fun showGame(game: ProgressGame) {
        savedState[GAME] = game.name
    }

    /** Slide's [mode] shown; it stays while another game is looked at. */
    fun showMode(mode: SlideMode) {
        savedState[MODE] = mode.name
    }

    /** The statistics shown at [level]; it stays as the game changes. */
    fun showLevel(level: Level) {
        savedState[LEVEL] = level.name
    }

    private companion object {
        const val GAME = "game"
        const val MODE = "mode"
        const val LEVEL = "level"

        /** A turn of the phone is not a page left: the flows live through it. */
        const val STOP_AFTER_MILLIS = 5_000L
    }
}
