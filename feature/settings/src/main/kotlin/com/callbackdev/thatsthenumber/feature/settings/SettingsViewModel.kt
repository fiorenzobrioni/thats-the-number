package com.callbackdev.thatsthenumber.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.HomeScreenCards
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.model.AppFont
import com.callbackdev.thatsthenumber.core.model.AppPalette
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.LatticeNotes
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Motion
import com.callbackdev.thatsthenumber.core.model.SlideMode
import com.callbackdev.thatsthenumber.core.model.ThemeMode
import com.callbackdev.thatsthenumber.core.model.UserSettings
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * The settings page's model (PLANNING.md §7.22): what the player chose, read from the settings
 * file the whole app reads, and every choice written there at once. The app's language is the
 * system's (its per-app page, opened by the route), never kept here; the home-screen card is the
 * launcher's, asked through [HomeScreenCards] (PLANNING.md §8).
 *
 * Its state is collected only while the page is (`WhileSubscribed`): nothing runs for a page that
 * is not seen (PLANNING.md §9).
 */
@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settings: SettingsRepository,
    private val games: GameRepository,
    private val cards: HomeScreenCards,
) : ViewModel() {
    val state: StateFlow<UserSettings?> = settings.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_AFTER_MILLIS), null)

    private fun write(block: suspend SettingsRepository.() -> Unit) {
        viewModelScope.launch { settings.block() }
    }

    /** A game's level: the one today's game opens at and free play is played at (Open 37). */
    fun setLevel(kind: GameKind, level: Level) = write { setLevel(kind, level) }

    /** The level of Slide's Problems or of Quotients: the one Slide's page keeps too (§4.10). */
    fun setLevel(mode: SlideMode, level: Level) = write { setLevel(mode, level) }

    /** Who writes the Lattice's notes: the choice the Lattice's page keeps too (§4.11). */
    fun setLatticeNotes(notes: LatticeNotes) = write { setLatticeNotes(notes) }

    fun setSound(on: Boolean) = write { setSound(on) }

    fun setHaptics(on: Boolean) = write { setHaptics(on) }

    fun setMotion(motion: Motion) = write { setMotion(motion) }

    fun setTheme(mode: ThemeMode) = write { setThemeMode(mode) }

    fun setPalette(palette: AppPalette) = write { setPalette(palette) }

    fun setFont(font: AppFont) = write { setFont(font) }

    /**
     * "Play the first game again" (PLANNING.md §4.17, §7.23): the guided game under way taken up,
     * or one begun anew, and [open]ed by its id. Counted nowhere, whatever comes of it.
     */
    fun playGuided(open: (Long) -> Unit) {
        viewModelScope.launch { open(games.guidedGame()) }
    }

    /** Where the home-screen card stands now: asked again each time the page comes back. */
    fun homeCard(): HomeCard = when {
        cards.placed() -> HomeCard.PLACED
        cards.canPin() -> HomeCard.ADD
        else -> HomeCard.BY_HAND
    }

    /** "Add the card": the launcher asked to place it; it asks the player, and says nothing back here. */
    fun addCard() {
        cards.pin()
    }

    private companion object {
        /** A turn of the phone keeps the state; a page left for good lets it go. */
        const val STOP_AFTER_MILLIS = 5_000L
    }
}
