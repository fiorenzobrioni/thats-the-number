package com.callbackdev.thatsthenumber.shell

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.domain.daily.DailyCalendar
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Level
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Provider

/**
 * The provisional way into today's Target and Riddle at a level (PLANNING.md §15, Open 41): the day's game,
 * begun if it was not, opened on its page. The date is read at the touch, so a page left open
 * past midnight opens the new day's game. The start page of the two games takes its place with
 * Phase 1's step 6.
 */
@HiltViewModel
class StartViewModel @Inject constructor(
    private val games: GameRepository,
    private val calendar: Provider<DailyCalendar>,
) : ViewModel() {
    private var opening = false

    /** Opens today's game of [kind] at [level]; a second touch while the first is opening does nothing. */
    fun open(kind: GameKind, level: Level, onOpen: (Long) -> Unit) {
        if (opening) return
        opening = true
        viewModelScope.launch {
            try {
                onOpen(games.dailyGame(kind, level, calendar.get().today()))
            } finally {
                opening = false
            }
        }
    }
}
