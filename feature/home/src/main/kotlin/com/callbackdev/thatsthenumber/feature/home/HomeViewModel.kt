package com.callbackdev.thatsthenumber.feature.home

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.DayTicker
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.NewFree
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.domain.scripts.daily.Dailies
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.scripts.Script
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth
import javax.inject.Inject

/**
 * The start page (PLANNING.md §7.12, §7.13): today's three numbers and the streaks, the calendar of
 * the dailies with a day opened, free play and Hard; and the games they open, begun or taken up.
 *
 * The change of day is seen live by [DayTicker], collected only while the page is on screen
 * (`WhileSubscribed`): nothing runs while it is not (PLANNING.md §9), and at midnight the page is
 * the new day's, drawn at rest. The calendar's month and the day opened are kept in
 * [SavedStateHandle], so a page the system took away comes back on them.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class HomeViewModel @Inject constructor(
    ticker: DayTicker,
    private val games: GameRepository,
    private val settings: SettingsRepository,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    private val calendar = combine(
        savedState.getStateFlow<String?>(MONTH, null),
        savedState.getStateFlow<String?>(OPENED, null),
    ) { month, opened -> month?.let(YearMonth::parse) to opened?.let(LocalDate::parse) }

    /** The page; null until what is kept is read. */
    val state: StateFlow<HomeUiState?> = ticker.dates
        .flatMapLatest { date ->
            combine(
                // Every counted game to today: the streaks reach back past a month, and the
                // calendar turns to any month of the archive without asking again.
                games.counted(Dailies.FIRST, date),
                settings.settings,
                games.freeUnderWay(),
                games.latestFreeScript(),
                calendar,
            ) { counted, settings, free, latest, (month, opened) ->
                HomeUiState.of(
                    date = date,
                    counted = counted,
                    settings = settings,
                    freeUnderWay = free.mapValues { it.value.state },
                    latestFree = latest,
                    month = month,
                    opened = opened,
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), null)

    private var opening: Job? = null

    /**
     * [script]'s counted game of [date], begun now if it was not: today's from its row, or a day's
     * from the calendar. [date] is the one the page showed when it was touched, so a touch a moment
     * after midnight opens what was touched.
     */
    fun openDaily(script: Script, date: LocalDate, onOpened: (Long) -> Unit) = open {
        onOpened(games.dailyGame(script, date))
    }

    /** [script]'s free game under way taken up (PLANNING.md §4.14). */
    fun takeUpFree(script: Script, onOpened: (Long) -> Unit) = open {
        val current = settings.current()
        onOpened(games.freeGame(script, current.level(script), current.hard).id)
    }

    /**
     * A new number of [script] at its level (PLANNING.md §4.14): drawn, a game never tried giving
     * way; or, over a game with a row, that game opened with the question whether to leave it
     * ([onAsk]).
     */
    fun newFree(script: Script, onOpened: (Long) -> Unit, onAsk: (Long) -> Unit) = open {
        val current = settings.current()
        when (val next = games.newFreeGame(script, current.level(script), current.hard)) {
            is NewFree.Drawn -> onOpened(next.id)
            is NewFree.Tried -> onAsk(next.id)
        }
    }

    /** Free play's level of [script], kept at a touch (PLANNING.md §4.13). */
    fun setLevel(script: Script, level: Level) {
        viewModelScope.launch { settings.setLevel(script, level) }
    }

    fun setHard(hard: Boolean) {
        viewModelScope.launch { settings.setHard(hard) }
    }

    /** The calendar turned to [month]; a day opened in another month closes. */
    fun showMonth(month: YearMonth) {
        savedState[MONTH] = month.toString()
        savedState[OPENED] = null
    }

    /** [date] opened under the calendar; touched again, it closes (PLANNING.md §7.13). */
    fun toggleDay(date: LocalDate) {
        savedState[OPENED] = if (savedState.get<String?>(OPENED) == date.toString()) null else date.toString()
    }

    /** One game opened at a time: a second touch while the first is opening opens nothing more. */
    private fun open(block: suspend () -> Unit) {
        if (opening?.isActive == true) return
        opening = viewModelScope.launch { block() }
    }

    private companion object {
        const val MONTH = "month"
        const val OPENED = "opened"

        /** A turn of the phone is not a page left: the flows live through it. */
        const val STOP_AFTER_MILLIS = 5_000L
    }
}
