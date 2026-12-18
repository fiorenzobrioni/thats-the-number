package com.callbackdev.thatsthenumber.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.DayTicker
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.SavedGame
import com.callbackdev.thatsthenumber.core.domain.daily.Dailies
import com.callbackdev.thatsthenumber.core.model.GameStatus
import com.callbackdev.thatsthenumber.core.model.Script
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate
import javax.inject.Inject

/** How a daily stands (PLANNING.md §7.9). */
sealed interface DailyState {
    /** No row played yet, whether the game was opened or not. */
    data object ToPlay : DailyState

    data object UnderWay : DailyState

    data class Found(val attempts: Int) : DailyState

    data object Missed : DailyState

    companion object {
        /** The state of a day's game from what is kept of it, if anything. */
        fun of(saved: SavedGame?): DailyState {
            val game = saved?.state
            return when {
                game == null || game.rows.isEmpty() -> ToPlay
                game.status == GameStatus.WON -> Found(game.attemptsUsed)
                game.status == GameStatus.LOST -> Missed
                else -> UnderWay
            }
        }
    }
}

/** A script's daily on the start page: its number, #n, and how it stands. */
data class DailyUi(val script: Script, val number: Int, val state: DailyState)

/**
 * The start page: the date, and its dailies, one a script. A date before the first daily has none.
 */
data class StartUiState(val date: LocalDate, val dailies: List<DailyUi>)

/**
 * The provisional start page (PLANNING.md §7.9): today's three dailies and how each stands, read
 * while the page is on screen. The date is the phone's, and changes under the page at midnight.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class StartViewModel @Inject constructor(ticker: DayTicker, private val games: GameRepository) : ViewModel() {
    /** The page; null until the day's games are read. */
    val state: StateFlow<StartUiState?> = ticker.dates
        .flatMapLatest { date ->
            games.dailies(date).map { kept ->
                StartUiState(
                    date,
                    Dailies.on(date).map {
                        DailyUi(it.script, checkNotNull(it.dailyNumber), DailyState.of(kept[it.script]))
                    },
                )
            }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), null)

    /**
     * The id of [script]'s game of [date], the date the page showed when it was touched: started
     * now if it was not. A game begun before midnight stays its own day's.
     */
    suspend fun open(script: Script, date: LocalDate): Long = games.dailyGame(script, date)

    private companion object {
        /** A turn of the phone is not a page left: the flows live through it. */
        const val STOP_AFTER_MILLIS = 5_000L
    }
}
