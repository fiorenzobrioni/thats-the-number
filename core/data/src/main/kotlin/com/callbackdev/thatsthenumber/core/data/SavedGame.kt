package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.model.GameState
import java.time.LocalDate

/**
 * A game as it is kept: its row's id, the game played again from its moves (given up or left, when
 * it was), the local date it was started on, as the phone said it then, and for a daily whether it
 * is the day's counted game (0) or a practice replay (1, 2…).
 */
data class SavedGame(val id: Long, val state: GameState, val startedOn: LocalDate, val practice: Int = 0)
