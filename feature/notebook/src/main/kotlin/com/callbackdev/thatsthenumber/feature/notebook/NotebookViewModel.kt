package com.callbackdev.thatsthenumber.feature.notebook

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.LatticeRepository
import com.callbackdev.thatsthenumber.core.data.ProgressRepository
import com.callbackdev.thatsthenumber.core.domain.notebook.Notebook
import com.callbackdev.thatsthenumber.core.model.NumberFact
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

/**
 * The Notebook (PLANNING.md §4.14, §7.16), computed every time from the counted games: a game that
 * ends is in it at once, and a restore brings it back with the games.
 *
 * What the page holds is its saved state, never stored: the hundred shown, the number opened, the
 * lens and the find field, so a page the system took away comes back on them. Until the player
 * turns a hundred or touches a number, the page shows the number met last ([NotebookUiState.of]).
 */
@HiltViewModel
class NotebookViewModel @Inject constructor(
    progress: ProgressRepository,
    lattices: LatticeRepository,
    private val savedState: SavedStateHandle,
) : ViewModel() {
    /** What the player did on the page, as it is saved. */
    private val held: Flow<Held> = combine(
        savedState.getStateFlow<Int?>(HUNDRED, null),
        savedState.getStateFlow<Int?>(OPENED, null),
        savedState.getStateFlow<String?>(LENS, null),
        savedState.getStateFlow(QUERY, ""),
        savedState.getStateFlow<Int?>(MISSING, null),
    ) { hundred, opened, lens, query, missing ->
        Held(hundred, opened, lens?.let(NumberFact::valueOf), query, missing)
    }

    /** The Lattice's grids solved, a number each: what the door under a card says (PLANNING.md §7.16). */
    private val solved: Flow<Map<Int, Int>> = lattices.observeLadder()
        .map { ladder -> ladder.filter { it.solved }.groupingBy { it.number }.eachCount() }
        .distinctUntilChanged()

    /** The page; null until the games are read. */
    val state: StateFlow<NotebookUiState?> = combine(
        progress.games.map(Notebook::of),
        held,
        solved,
    ) { notebook, held, solved ->
        NotebookUiState.of(notebook, held.hundred, held.opened, held.lens, held.query, held.missing, solved)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), null)

    /** The hundred turned to; the number opened closes, as a day does when the calendar's month turns. */
    fun turn(hundred: Int) {
        savedState[HUNDRED] = hundred
        savedState[OPENED] = null
    }

    /** [number] opened under the key; touched again, it closes (PLANNING.md §7.16). */
    fun toggle(number: Int) {
        val now = state.value ?: return
        savedState[HUNDRED] = now.page.hundred
        savedState[OPENED] = if (now.opened?.number == number) null else number
    }

    /** [fact] chosen as the lens; chosen again, it lets go. One at a time. */
    fun lens(fact: NumberFact) {
        savedState[LENS] = if (savedState.get<String?>(LENS) == fact.name) null else fact.name
    }

    /** The find field typed into: only what a number of the notebook can be is kept. */
    fun type(text: String) {
        savedState[QUERY] = NotebookUiState.typed(text)
        savedState[MISSING] = null
    }

    /**
     * The number typed looked for: its hundred turned to and the number opened, the field emptied;
     * or, not met, the line under the field says so. Returns whether it was found.
     */
    fun find(): Boolean {
        val now = state.value ?: return false
        val number = now.query.toIntOrNull() ?: return false
        val hundred = now.find(number)
        if (hundred == null) {
            savedState[MISSING] = number
            return false
        }
        savedState[HUNDRED] = hundred
        savedState[OPENED] = number
        savedState[QUERY] = ""
        savedState[MISSING] = null
        return true
    }

    private data class Held(
        val hundred: Int?,
        val opened: Int?,
        val lens: NumberFact?,
        val query: String,
        val missing: Int?,
    )

    private companion object {
        const val HUNDRED = "hundred"
        const val OPENED = "opened"
        const val LENS = "lens"
        const val QUERY = "query"
        const val MISSING = "missing"

        /** A turn of the phone is not a page left: the flows live through it. */
        const val STOP_AFTER_MILLIS = 5_000L
    }
}
