package com.callbackdev.thatsthenumber.feature.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.DayTicker
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.LatticeRepository
import com.callbackdev.thatsthenumber.core.data.NewFree
import com.callbackdev.thatsthenumber.core.data.ProgressRepository
import com.callbackdev.thatsthenumber.core.data.SavedGame
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.data.SlideRepository
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.domain.notebook.Notebook
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.Level
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

/**
 * The start page (PLANNING.md §7.11, §7.12): today's Target and Riddle and the streaks, the calendar
 * of the dailies with a day opened, free play; and the games they open, begun or taken up.
 *
 * The change of day is seen live by [DayTicker], collected only while the page is on screen
 * (`WhileSubscribed`): nothing runs while it is not (PLANNING.md §9), and at midnight the page is
 * the new day's, drawn at rest. The Notebook's card is read from the counted games, so a number
 * met is on it when the player comes back (§7.11). The calendar's month and the day opened are kept in
 * [SavedStateHandle], so a page the system took away comes back on them.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    ticker: DayTicker,
    private val games: GameRepository,
    private val slides: SlideRepository,
    private val lattices: LatticeRepository,
    private val settings: SettingsRepository,
    progress: ProgressRepository,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    /** The month turned to, and the day opened with its counted games. */
    private val calendar: Flow<Calendar> = combine(
        savedState.getStateFlow<String?>(MONTH, null),
        savedState.getStateFlow<String?>(OPENED, null),
    ) { month, opened -> month?.let(YearMonth::parse) to opened?.let(LocalDate::parse) }
        .flatMapLatest { (month, opened) ->
            val played = if (opened == null) flowOf(emptyList()) else games.dailies(opened)
            played.map { Calendar(month, opened, it) }
        }

    /**
     * What free play reads, each game's free game under way and the kind begun last; and the
     * Notebook, for its card.
     */
    private val kept: Flow<Kept> = combine(
        games.freeUnderWay(),
        games.latestFreeKind(),
        progress.games,
    ) { underWay, latest, records -> Kept(underWay.mapValues { it.value.state }, latest, Notebook.of(records)) }

    /** The page; null until what is kept is read. */
    val state: StateFlow<HomeUiState?> = ticker.dates
        .flatMapLatest { date ->
            combine(
                // Every counted game to today: the streaks reach back past a month, and the
                // calendar turns to any month of the archive without asking again.
                games.counted(Dailies.FIRST, date),
                games.dailies(date),
                settings.settings,
                kept,
                combine(calendar, slides.dayGames(date), lattices.observeLadder(), ::Triple),
            ) { counted, todays, settings, kept, (calendar, slides, ladder) ->
                HomeUiState.of(
                    date = date,
                    counted = counted,
                    todays = todays,
                    settings = settings,
                    freeUnderWay = kept.underWay,
                    latestFree = kept.latest,
                    month = calendar.month,
                    opened = calendar.opened,
                    openedGames = calendar.games,
                    notebook = kept.notebook,
                    slides = slides.map { it.state },
                    ladder = ladder,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), null)

    private var opening: Job? = null

    /**
     * [kind]'s counted game of [level] on [date], begun now if it was not: today's from its row or
     * the card's button, a day's from the calendar. [date] and [level] are the ones the page showed
     * when it was touched, so a touch a moment after midnight opens what was touched.
     */
    fun openDaily(kind: GameKind, level: Level, date: LocalDate, onOpened: (GameKind, Long) -> Unit) = open {
        onOpened(kind, games.dailyGame(kind, level, date))
    }

    /** [kind]'s free game under way taken up, whatever its level (PLANNING.md §4.6). */
    fun takeUpFree(kind: GameKind, onOpened: (GameKind, Long) -> Unit) = open {
        onOpened(kind, games.freeGame(kind, settings.current().level(kind)).id)
    }

    /**
     * A new free game of [kind] at its level (PLANNING.md §4.6): drawn, a game never played giving
     * way; or, over a game with a move, that game opened with the question whether to leave it
     * ([onAsk]).
     */
    fun newFree(kind: GameKind, onOpened: (GameKind, Long) -> Unit, onAsk: (GameKind, Long) -> Unit) = open {
        when (val next = games.newFreeGame(kind, settings.current().level(kind))) {
            is NewFree.Drawn -> onOpened(kind, next.id)
            is NewFree.Tried -> onAsk(kind, next.id)
        }
    }

    /** [kind]'s level, kept at a touch: free play's, and the day's too (Open 37). */
    fun setLevel(kind: GameKind, level: Level) {
        viewModelScope.launch { settings.setLevel(kind, level) }
    }

    /** The calendar turned to [month]; a day opened in another month closes. */
    fun showMonth(month: YearMonth) {
        savedState[MONTH] = month.toString()
        savedState[OPENED] = null
    }

    /** [date] opened under the calendar; touched again, it closes (PLANNING.md §7.12). */
    fun toggleDay(date: LocalDate) {
        savedState[OPENED] = if (savedState.get<String?>(OPENED) == date.toString()) null else date.toString()
    }

    /** One game opened at a time: a second touch while the first is opening opens nothing more. */
    private fun open(block: suspend () -> Unit) {
        if (opening?.isActive == true) return
        opening = viewModelScope.launch { block() }
    }

    private data class Kept(val underWay: Map<GameKind, GameState>, val latest: GameKind?, val notebook: Notebook)

    private data class Calendar(val month: YearMonth?, val opened: LocalDate?, val games: List<SavedGame>)

    private companion object {
        const val MONTH = "month"
        const val OPENED = "opened"

        /** A turn of the phone is not a page left: the flows live through it. */
        const val STOP_AFTER_MILLIS = 5_000L
    }
}
