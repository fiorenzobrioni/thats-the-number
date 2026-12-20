package com.callbackdev.thatsthenumber.shell

import androidx.lifecycle.ViewModel
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.model.GameKind
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject
import javax.inject.Provider

/** What the shell asks of the games itself: a game of today a card's row opened (PLANNING.md §8). */
@HiltViewModel
class ShellViewModel @Inject constructor(
    private val games: GameRepository,
    private val settings: SettingsRepository,
    private val calendar: Provider<DailyCalendar>,
) : ViewModel() {
    /**
     * [kind]'s counted game of today at the player's level, begun now if it was not, as the start
     * page's row begins it: its id.
     */
    suspend fun openToday(kind: GameKind): Long =
        games.dailyGame(kind, settings.current().level(kind), calendar.get().today())
}
