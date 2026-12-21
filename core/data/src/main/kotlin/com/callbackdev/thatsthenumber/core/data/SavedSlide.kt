package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.model.SlideState
import java.time.LocalDate

/**
 * A Slide game as it is kept: its row's id, the game played again from its pushes, the local date it
 * was started on, and for a day's whether it is the counted game (0) or a practice replay (1, 2…).
 */
data class SavedSlide(val id: Long, val state: SlideState, val startedOn: LocalDate, val practice: Int = 0)
