package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.model.GameState
import java.time.LocalDate

/**
 * A game as it is kept: its row's id, the game played again from its rows, and the local date it
 * was started on, as the phone said it then.
 */
data class SavedGame(val id: Long, val state: GameState, val startedOn: LocalDate)
