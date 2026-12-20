package com.callbackdev.thatsthenumber.feature.game

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.NewFree
import com.callbackdev.thatsthenumber.core.data.SavedGame
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Milestone
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * What the two games' pages do alike (PLANNING.md §4.4 to §4.6, §7.5): the game read from the
 * database, every move saved as it is made, one after the other; the question whether to leave a
 * free game, asked once and kept in [SavedStateHandle]; the day's levels, a practice and another
 * free game begun from the page, once. What a move is, and what is chosen or typed on the way to
 * one, is each game's own.
 *
 * @param S the game's state, of the [kind] this page plays.
 */
@OptIn(ExperimentalCoroutinesApi::class)
abstract class GameModel<S : GameState>(
    private val gameId: Long,
    askToLeave: Boolean,
    protected val savedState: SavedStateHandle,
    protected val games: GameRepository,
    private val settings: SettingsRepository,
    private val kind: GameKind,
    private val type: Class<S>,
) : ViewModel() {
    /** The game as it was read and played since; null until it is read. */
    protected val game = MutableStateFlow<Kept<S>?>(null)

    /** Whether the page asks if this free game is to be left (PLANNING.md §7.5). */
    protected val asking = MutableStateFlow(savedState.get<Boolean>(ASKING) ?: askToLeave)
    private val gone = MutableStateFlow(false)
    private val nextGame = MutableStateFlow<NextGame?>(null)
    private var opening = false
    private val saving = Mutex()
    private var moments = 0

    /**
     * The milestones this page's moves unlocked (PLANNING.md §4.8, §7.5), said on its end card;
     * kept through a turn of the phone, and gone with the page: a game opened later says none.
     */
    protected val reached = MutableStateFlow(
        savedState.get<ArrayList<String>>(MILESTONES).orEmpty().mapNotNull { name ->
            Milestone.entries.firstOrNull { it.name == name }
        },
    )

    /** The day's nearest level still to play, once the game is read and while it is a daily. */
    protected val dayToPlay: Flow<Level?> = game.map { it?.state?.setup }.flatMapLatest { setup ->
        val date = setup?.date
        if (setup == null || setup.mode != GameMode.DAILY || date == null) {
            flowOf(null)
        } else {
            games.dailies(date).map { counted -> nearestToPlay(kind, setup.level, counted) }
        }
    }

    /** True when there is no such game: the page has nothing to show, and goes back. */
    val missing: StateFlow<Boolean> = gone.asStateFlow()

    /** The game begun from this page, once it is: the page gives it this one's place. */
    val next: StateFlow<NextGame?> = nextGame.asStateFlow()

    init {
        // Only what this class holds is touched here: a game's own fields are not made yet.
        viewModelScope.launch {
            val saved = games.load(gameId)
            val state = saved?.state?.takeIf(type::isInstance)?.let(type::cast)
            if (saved == null || state == null) {
                gone.value = true
                return@launch
            }
            game.value = Kept(state, saved.practice > 0)
            // Only a free game under way with a move is asked about; anything else, never again.
            if (asking.value && !canLeave(state)) setAsking(false)
        }
    }

    /** "Keep playing": the question goes, and the game is played where it was. */
    fun keep() = setAsking(false)

    /** "Leave it" (PLANNING.md §4.4): the free game under way is kept as lost and left. */
    fun leave() {
        val kept = game.value ?: return
        if (!asking.value) return
        setAsking(false)
        viewModelScope.launch {
            val left = withContext(NonCancellable) {
                saving.withLock {
                    games.leave(gameId)
                    games.load(gameId)
                }
            }?.state?.takeIf(type::isInstance)?.let(type::cast) ?: return@launch
            atRest()
            game.value = kept.copy(state = left)
        }
    }

    /**
     * One of the day's levels (PLANNING.md §7.3, §7.5): the day's counted game at [level], begun if
     * it was not, and the level kept as the player's. The one on screen asks nothing.
     */
    fun playLevel(level: Level) {
        val kept = game.value ?: return
        val date = kept.state.setup.date ?: return
        if (level == kept.state.setup.level && !kept.practice) return
        open {
            settings.setLevel(kind, level)
            NextGame(games.dailyGame(kind, level, date))
        }
    }

    /** "Play it again, as practice": a replay of the day's game at this level. */
    fun playPractice() {
        val setup = game.value?.state?.takeIf { it.status.finished }?.setup ?: return
        val date = setup.date ?: return
        open { NextGame(games.practiceGame(kind, setup.level, date)) }
    }

    /**
     * "Another one" (PLANNING.md §4.6): the next free game at the level as it is set now. Should
     * another be under way with a move, it is opened with its question.
     */
    fun playAnother() {
        val setup = game.value?.state?.takeIf { it.status.finished }?.setup ?: return
        if (setup.mode != GameMode.FREE) return
        open {
            when (val drawn = games.newFreeGame(kind, settings.current().level(kind))) {
                is NewFree.Drawn -> NextGame(drawn.id)
                is NewFree.Tried -> NextGame(drawn.id, askToLeave = true)
            }
        }
    }

    /** Whether a move can be made now: the game read, not over, and no question asked over it. */
    protected fun playable(): Kept<S>? = game.value?.takeIf { !it.state.status.finished && !asking.value }

    /** The game moved to [state], and saved. */
    protected fun moved(kept: Kept<S>, state: S) {
        game.value = kept.copy(state = state)
        save(state)
    }

    /**
     * A move is kept even if the page is left before it is written, and the moves are written in
     * order. The milestones the move unlocked, when it ended the game, are kept to be said.
     */
    protected fun save(state: S) {
        viewModelScope.launch {
            val unlocked = withContext(NonCancellable) { saving.withLock { games.save(gameId, state) } }
            if (unlocked.isNotEmpty()) {
                val all = (reached.value + unlocked).distinct().sortedBy { it.ordinal }
                reached.value = all
                savedState[MILESTONES] = ArrayList(all.map { it.name })
            }
        }
    }

    /** The next moment's number: the same refusal twice is two moments, said and felt twice. */
    protected fun nextMoment(): Int = ++moments

    /** What is chosen, typed or said on the way to a move is let go: the game left, say. */
    protected abstract fun atRest()

    private fun canLeave(state: S): Boolean =
        state.setup.mode == GameMode.FREE && !state.status.finished && state.moves > 0

    /** A game begun from here, once: a second touch before it has opened begins nothing more. */
    private fun open(begin: suspend () -> NextGame) {
        if (opening) return
        opening = true
        viewModelScope.launch {
            // The last move is written before the day is asked for anything.
            saving.withLock { }
            nextGame.value = begin()
        }
    }

    private fun setAsking(ask: Boolean) {
        asking.value = ask
        savedState[ASKING] = ask
    }

    /** The game as it was read, and whether it is a day's practice replay: the moves do not say it. */
    protected data class Kept<S>(val state: S, val practice: Boolean)

    private companion object {
        const val ASKING = "asking"
        const val MILESTONES = "milestones"
    }
}

/**
 * The day's level of [kind] still to play nearest to [played] (PLANNING.md §7.5): the levels above
 * it first, the nearest first, then the ones below. A level is still to play when its counted game
 * is not over.
 */
internal fun nearestToPlay(kind: GameKind, played: Level, counted: List<SavedGame>): Level? {
    val over = counted
        .filter { it.state.setup.kind == kind && it.state.status.finished }
        .map { it.state.setup.level }
        .toSet()
    val above = Level.entries.filter { it > played }
    val below = Level.entries.filter { it < played }.reversed()
    return (above + below).firstOrNull { it !in over }
}
