package com.callbackdev.thatsthenumber.feature.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.NewFree
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Game
import com.callbackdev.thatsthenumber.core.domain.scripts.game.Play
import com.callbackdev.thatsthenumber.core.domain.scripts.script.NumberScript
import com.callbackdev.thatsthenumber.core.domain.scripts.script.Roman
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.scripts.GameState
import com.callbackdev.thatsthenumber.core.model.scripts.Script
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
 * a page the system took away comes back with them and Delete still takes the last. So does the
 * question whether to leave a free number (PLANNING.md §7.14): asked once, when the page was opened
 * to [askToLeave] it, and answered once, whatever the phone does in between.
 *
 * A game not yet tried takes Hard as the settings have it when it is opened (PLANNING.md §4.4); one
 * with a row keeps the rule it began with. What comes after a game over is begun with the settings
 * as they are then: the script's level and Hard.
 */
@HiltViewModel(assistedFactory = GameViewModel.Factory::class)
class GameViewModel @AssistedInject constructor(
    @Assisted private val gameId: Long,
    @Assisted askToLeave: Boolean,
    private val savedState: SavedStateHandle,
    private val games: GameRepository,
    private val settings: SettingsRepository,
) : ViewModel() {
    @AssistedFactory
    interface Factory {
        fun create(gameId: Long, askToLeave: Boolean): GameViewModel
    }

    private val game = MutableStateFlow<Kept?>(null)
    private val typed = MutableStateFlow(savedState.get<IntArray>(TYPED)?.toList().orEmpty())
    private val refusal = MutableStateFlow<Refused?>(null)
    private var refusals = 0
    private val asking = MutableStateFlow(savedState.get<Boolean>(ASKING) ?: askToLeave)
    private val gone = MutableStateFlow(false)
    private val nextGame = MutableStateFlow<NextGame?>(null)
    private var opening = false
    private val saving = Mutex()

    /** The page; null until the game is read. */
    val state: StateFlow<GameUiState?> = combine(game, typed, refusal, asking) { game, typed, refusal, asking ->
        game?.let { GameUiState.of(it.state, typed, refusal?.what, refusal?.id ?: 0, it.practice, asking) }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** True when there is no such game: the page has nothing to show, and goes back. */
    val missing: StateFlow<Boolean> = gone.asStateFlow()

    /** The game begun from the end card, once it is: the page gives it its place. */
    val next: StateFlow<NextGame?> = nextGame.asStateFlow()

    init {
        viewModelScope.launch {
            games.takeUp(gameId, settings.current().hard)
            val saved = games.load(gameId)
            if (saved == null) {
                gone.value = true
                return@launch
            }
            // Keys kept from before the page was taken away, for a game that has since ended.
            if (saved.state.status.finished) setTyped(emptyList())
            game.value = Kept(saved.state, saved.practice > 0)
            // Only a free number under way with a row is asked about; anything else, never again.
            val state = saved.state
            val canLeave = state.setup.mode == GameMode.FREE && !state.status.finished && state.rows.isNotEmpty()
            if (asking.value && !canLeave) setAsking(false)
        }
    }

    /** "Keep playing": the question goes, and the game is played where it was. */
    fun keep() = setAsking(false)

    /**
     * "Leave it" (PLANNING.md §4.3, §4.14): the free number under way is kept as lost, its rows as
     * they were, and the page shows its end card.
     */
    fun leave() {
        val current = game.value ?: return
        if (!asking.value) return
        setAsking(false)
        viewModelScope.launch {
            val left = withContext(NonCancellable) {
                saving.withLock {
                    games.leave(gameId)
                    games.load(gameId)
                }
            } ?: return@launch
            setTyped(emptyList())
            refusal.value = null
            game.value = current.copy(state = left.state)
        }
    }

    /**
     * What comes next, from the end card (PLANNING.md §7.14): a day's game over is played again as
     * practice; a free game over gives way to the script's next number at its level as it is set now.
     * Should another free number of the script be under way already, it is opened with its question.
     */
    fun playNext() {
        val setup = game.value?.state?.takeIf { it.status.finished }?.setup ?: return
        if (opening) return
        opening = true
        viewModelScope.launch {
            // The last row is written before the day is asked for its result.
            saving.withLock { }
            val now = settings.current()
            nextGame.value = when (setup.mode) {
                GameMode.DAILY -> NextGame(games.practiceGame(setup.script, checkNotNull(setup.date), now.hard))

                GameMode.FREE -> when (val drawn = games.newFreeGame(setup.script, now.level(setup.script), now.hard)) {
                    is NewFree.Drawn -> NextGame(drawn.id)
                    is NewFree.Tried -> NextGame(drawn.id, askToLeave = true)
                }
            }
        }
    }

    /** A key of the keyboard, by its tile; quiet when the row is full, or for a 0 that would start a number. */
    fun type(key: Int) {
        val current = game.value?.state ?: return
        if (current.status.finished || asking.value) return
        setTyped(NumberScript.of(current.setup).type(typed.value, key, current.setup))
    }

    /**
     * A character from a hardware keyboard: a digit, or a numeral's letter in either case. In
     * Factors the primes of one digit are typed; the others have no key of their own on it. False
     * when the character is not a key of this game.
     */
    fun typeChar(char: Char): Boolean {
        val current = game.value?.state ?: return false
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
        if (typed.value.isEmpty() || game.value?.state?.status?.finished != false || asking.value) return
        setTyped(typed.value.dropLast(1))
    }

    /**
     * Enter: nothing until the row is full; then the row is played, refused with its reason or
     * accepted and saved.
     */
    fun enter() {
        val kept = game.value ?: return
        val current = kept.state
        val keys = typed.value
        if (current.status.finished || asking.value || keys.size < current.setup.tiles) return
        when (val play = Game.play(current, keys)) {
            is Play.Refused -> {
                val what = RefusalUi.of(play.refusal, NumberScript.of(current.setup).arrange(keys), current.setup)
                refusals += 1
                refusal.value = what?.let { Refused(it, refusals) }
            }

            is Play.Accepted -> {
                refusal.value = null
                game.value = kept.copy(state = play.state)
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

    private fun setAsking(ask: Boolean) {
        asking.value = ask
        savedState[ASKING] = ask
    }

    /** The game as it was read, and whether it is a day's practice replay: the rows do not say it. */
    private data class Kept(val state: GameState, val practice: Boolean)

    /** A refusal and its number: the same row refused again is a new refusal, said and felt again. */
    private data class Refused(val what: RefusalUi, val id: Int)

    private companion object {
        const val TYPED = "typed"
        const val ASKING = "asking"
    }
}

/** A game begun from the end card: its id, and whether its page asks first whether to leave it. */
data class NextGame(val id: Long, val askToLeave: Boolean = false)
