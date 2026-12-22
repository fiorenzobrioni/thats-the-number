package com.callbackdev.thatsthenumber.feature.lattice

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.LatticeRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.Level
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The Lattice's page (PLANNING.md §7.27): the ladder read as it changes, the number and the level
 * looked at, which are the page's own and never a setting, and each grid's door.
 */
@HiltViewModel
class LatticePageViewModel @Inject constructor(
    private val savedState: SavedStateHandle,
    private val lattices: LatticeRepository,
    private val settings: SettingsRepository,
) : ViewModel() {
    private val choice = MutableStateFlow(kept())

    /** The page; null until what is kept is read. */
    val state: StateFlow<LatticePageUiState?> = combine(
        lattices.observeLadder(),
        choice,
        settings.settings.map { it.latticeNotes }.distinctUntilChanged(),
        LatticePageUiState::of,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MILLIS), null)

    private var opening: Job? = null

    /** Another number of the ladder: at the level the page is on, where the number has it, else its highest. */
    fun chooseNumber(number: Int) {
        val page = state.value ?: return
        choose(LadderChoice(number, LatticeLadder.nearest(number, page.level), page.lastPlayed))
    }

    fun chooseLevel(level: Level) {
        val page = state.value ?: return
        choose(LadderChoice(page.number, level, page.lastPlayed))
    }

    /** Who writes the notes, kept at a touch: the setting every grid is played by (PLANNING.md §4.11). */
    fun setNotes(notes: LatticeNotes) {
        viewModelScope.launch { settings.setLatticeNotes(notes) }
    }

    /**
     * The grid of [number] at [level] and [place]: to play, begun now if it was never opened; to take up;
     * or solved, on its end. One is opened at a time.
     */
    fun open(number: Int, level: Level, place: Int, onOpen: (Long) -> Unit) {
        if (opening?.isActive == true) return
        opening = viewModelScope.launch { onOpen(lattices.grid(number, level, place)) }
    }

    private fun choose(chosen: LadderChoice) {
        choice.value = chosen
        savedState[NUMBER] = chosen.number
        savedState[LEVEL] = chosen.level.name
        savedState[AFTER] = chosen.after
    }

    private fun kept(): LadderChoice? {
        val number = savedState.get<Int>(NUMBER) ?: return null
        val level = Level.entries.firstOrNull { it.name == savedState.get<String>(LEVEL) } ?: return null
        return LadderChoice(number, level, savedState[AFTER] ?: 0L)
    }

    private companion object {
        const val NUMBER = "number"
        const val LEVEL = "level"
        const val AFTER = "after"

        /** A turn of the phone is not a page left. */
        const val STOP_MILLIS = 5_000L
    }
}
