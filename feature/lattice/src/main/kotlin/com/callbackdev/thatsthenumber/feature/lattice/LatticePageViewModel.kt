package com.callbackdev.thatsthenumber.feature.lattice

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.LatticeRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.domain.lattice.LatticeLadder
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.Level
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * The Lattice's page (PLANNING.md §7.27): the ladder read as it changes, the number and the level
 * looked at, which are the page's own and never a setting, and each grid's door.
 *
 * Opened on a [number] (the Notebook's door, §7.16), it is as if that number had been touched here:
 * once, so a grid played after it moves the page to itself, and a page the system took away comes
 * back where it was.
 */
@HiltViewModel(assistedFactory = LatticePageViewModel.Factory::class)
class LatticePageViewModel @AssistedInject constructor(
    @Assisted private val number: Int?,
    private val savedState: SavedStateHandle,
    private val lattices: LatticeRepository,
    private val settings: SettingsRepository,
) : ViewModel() {
    @AssistedFactory
    interface Factory {
        fun create(number: Int?): LatticePageViewModel
    }

    private val choice = MutableStateFlow(kept())

    /** The choice, the number the page was opened on chosen first: it is never drawn on another. */
    private val chosen: Flow<LadderChoice?> = flow {
        if (number != null && choice.value == null) {
            touch(number, LatticePageUiState.of(lattices.observeLadder().first()))
        }
        emitAll(choice)
    }

    /** The page; null until what is kept is read. */
    val state: StateFlow<LatticePageUiState?> = combine(
        lattices.observeLadder(),
        chosen,
        settings.settings.map { it.latticeNotes }.distinctUntilChanged(),
        LatticePageUiState::of,
    ).stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_MILLIS), null)

    private var opening: Job? = null

    /** Another number of the ladder: at the level the page is on, where the number has it, else its highest. */
    fun chooseNumber(number: Int) {
        touch(number, state.value ?: return)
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

    private fun touch(number: Int, page: LatticePageUiState) =
        choose(LadderChoice(number, LatticeLadder.nearest(number, page.level), page.lastPlayed))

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
