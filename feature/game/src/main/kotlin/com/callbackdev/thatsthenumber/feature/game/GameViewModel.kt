package com.callbackdev.thatsthenumber.feature.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.domain.game.Game
import com.callbackdev.thatsthenumber.core.domain.game.Play
import com.callbackdev.thatsthenumber.core.domain.script.NumberScript
import com.callbackdev.thatsthenumber.core.domain.script.Roman
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.Script
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * One game on screen (PLANNING.md §4.3, §7.3): the keys typed, the rows played through the engine,
 * every row accepted saved as it is played, one after the other, a refusal said and costing nothing. The game is
 * the database's: taken up from its rows, wherever it was left.
 *
 * What a refusal says stays on the page while the row is put right (the nearest squares are read
 * as the next is typed), and goes when a row is played or refused anew.
 *
 * The keys typed and not yet played live in [SavedStateHandle], in the order they were pressed, so
 * a page the system took away comes back with them and Delete still takes the last.
 */
@HiltViewModel(assistedFactory = GameViewModel.Factory::class)
class GameViewModel @AssistedInject constructor(
    @Assisted private val gameId: Long,
    private val savedState: SavedStateHandle,
    private val games: GameRepository,
) : ViewModel() {
    @AssistedFactory
    interface Factory {
        fun create(gameId: Long): GameViewModel
    }

    private val game = MutableStateFlow<GameState?>(null)
    private val typed = MutableStateFlow(savedState.get<IntArray>(TYPED)?.toList().orEmpty())
    private val refusal = MutableStateFlow<Refused?>(null)
    private var refusals = 0
    private val gone = MutableStateFlow(false)
    private val saving = Mutex()

    /** The page; null until the game is read. */
    val state: StateFlow<GameUiState?> = combine(game, typed, refusal) { game, typed, refusal ->
        game?.let { GameUiState.of(it, typed, refusal?.what, refusal?.id ?: 0) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** True when there is no such game: the page has nothing to show, and goes back. */
    val missing: StateFlow<Boolean> = gone.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = games.load(gameId)
            if (saved == null) {
                gone.value = true
                return@launch
            }
            // Keys kept from before the page was taken away, for a game that has since ended.
            if (saved.state.status.finished) setTyped(emptyList())
            game.value = saved.state
        }
    }

    /** A key of the keyboard, by its tile; quiet when the row is full, or for a 0 that would start a number. */
    fun type(key: Int) {
        val current = game.value ?: return
        if (current.status.finished) return
        setTyped(NumberScript.of(current.setup).type(typed.value, key, current.setup))
    }

    /**
     * A character from a hardware keyboard: a digit, or a numeral's letter in either case. In
     * Factors the primes of one digit are typed; the others have no key of their own on it. False
     * when the character is not a key of this game.
     */
    fun typeChar(char: Char): Boolean {
        val current = game.value ?: return false
        val key = when (current.setup.script) {
            Script.FACTORS, Script.DIGITS -> char.digitToIntOrNull()
            Script.NUMERALS -> Roman.LETTERS.indexOf(char.uppercaseChar()).takeIf { it >= 0 }
        }
        if (key == null || key !in NumberScript.of(current.setup).keys) return false
        type(key)
        return true
    }

    /** Delete: the key typed last is taken away. */
    fun delete() {
        if (typed.value.isEmpty() || game.value?.status?.finished != false) return
        setTyped(typed.value.dropLast(1))
    }

    /**
     * Enter: nothing until the row is full; then the row is played, refused with its reason or
     * accepted and saved.
     */
    fun enter() {
        val current = game.value ?: return
        val keys = typed.value
        if (current.status.finished || keys.size < current.setup.tiles) return
        when (val play = Game.play(current, keys)) {
            is Play.Refused -> {
                val what = RefusalUi.of(play.refusal, NumberScript.of(current.setup).arrange(keys), current.setup)
                refusals += 1
                refusal.value = what?.let { Refused(it, refusals) }
            }

            is Play.Accepted -> {
                refusal.value = null
                game.value = play.state
                setTyped(emptyList())
                // A row played is kept even if the page is left before it is written.
                viewModelScope.launch {
                    withContext(NonCancellable) { saving.withLock { games.save(gameId, play.state) } }
                }
            }
        }
    }

    private fun setTyped(keys: List<Int>) {
        typed.value = keys
        savedState[TYPED] = keys.toIntArray()
    }

    /** A refusal and its number: the same row refused again is a new refusal, said and felt again. */
    private data class Refused(val what: RefusalUi, val id: Int)

    private companion object {
        const val TYPED = "typed"
    }
}
