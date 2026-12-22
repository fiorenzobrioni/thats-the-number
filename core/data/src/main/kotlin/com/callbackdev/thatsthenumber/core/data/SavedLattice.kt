package com.callbackdev.thatsthenumber.core.data

import com.callbackdev.thatsthenumber.core.model.LatticeState
import java.time.LocalDate

/**
 * A game of the Lattice as it is kept: its row's id, the grid played again from its moves, the local
 * date it was started on, and whether it is the grid's counted game (0) or a practice replay (1, 2…).
 */
data class SavedLattice(val id: Long, val state: LatticeState, val startedOn: LocalDate, val practice: Int = 0)
