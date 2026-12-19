package com.callbackdev.thatsthenumber.feature.game.target

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.NewFree
import com.callbackdev.thatsthenumber.core.data.SavedGame
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetHelp
import com.callbackdev.thatsthenumber.core.domain.target.TargetPlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.Level
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.TargetStep
import com.callbackdev.thatsthenumber.feature.game.NextGame
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

/**
 * One game of Target on screen (PLANNING.md §4.2, §7.3): the touches made into steps through the
 * engine, every step, undo, start again, help and give up saved as it is made, one after the
 * other, a refusal said and costing nothing. The game is the database's: taken up from its steps,
 * wherever it was left.
 *
 * The number chosen and the operation held live in [SavedStateHandle], so a page the system took
 * away comes back with them. So does the question whether to leave a free game (PLANNING.md §7.5):
 * asked once, when the page was opened to [askToLeave] it, and answered once.
 *
 * The day's levels (PLANNING.md §7.3): a level touched on a daily's page opens the day's game at
 * that level, begun if it was not, and is kept as the player's (Open 37). What comes after a game
 * over is begun with the settings as they are then.
 */
@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel(assistedFactory = TargetViewModel.Factory::class)
class TargetViewModel @AssistedInject constructor(
    @Assisted private val gameId: Long,
    @Assisted askToLeave: Boolean,
    private val savedState: SavedStateHandle,
    private val games: GameRepository,
    private val settings: SettingsRepository,
) : ViewModel() {
    @AssistedFactory
    interface Factory {
        fun create(gameId: Long, askToLeave: Boolean): TargetViewModel
    }

    private val game = MutableStateFlow<Kept?>(null)
    private val chosen = MutableStateFlow(savedState.get<Int>(CHOSEN)?.takeIf { it >= 0 })
    private val operation = MutableStateFlow(savedState.get<String>(OPERATION)?.let(::operationOf))
    private val said = MutableStateFlow<Said?>(null)
    private var moments = 0
    private val asking = MutableStateFlow(savedState.get<Boolean>(ASKING) ?: askToLeave)
    private val gone = MutableStateFlow(false)
    private val nextGame = MutableStateFlow<NextGame?>(null)
    private var opening = false
    private val saving = Mutex()

    /** The day's nearest level still to play, once the game is read and while it is a daily. */
    private val dayToPlay = game.map { it?.state?.setup }.flatMapLatest { setup ->
        val date = setup?.date
        if (setup == null || setup.mode != GameMode.DAILY || date == null) {
            flowOf(null)
        } else {
            games.dailies(date).map { counted -> nearestToPlay(setup.level, counted) }
        }
    }

    /** The page; null until the game is read. */
    val state: StateFlow<TargetUiState?> = combine(
        combine(game, chosen, operation) { game, chosen, operation -> Triple(game, chosen, operation) },
        said,
        asking,
        dayToPlay,
    ) { (game, chosen, operation), said, asking, dayToPlay ->
        game?.let {
            TargetUiState.of(
                game = it.state,
                chosen = chosen,
                operation = operation,
                said = said,
                practice = it.practice,
                asking = asking,
                dayToPlay = dayToPlay,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /** True when there is no such game: the page has nothing to show, and goes back. */
    val missing: StateFlow<Boolean> = gone.asStateFlow()

    /** The game begun from this page, once it is: the page gives it this one's place. */
    val next: StateFlow<NextGame?> = nextGame.asStateFlow()

    init {
        viewModelScope.launch {
            val saved = games.load(gameId)
            val state = saved?.state as? TargetState
            if (saved == null || state == null) {
                gone.value = true
                return@launch
            }
            if (state.status.finished) choose(null, null)
            game.value = Kept(state, saved.practice > 0)
            // Only a free game under way with a step is asked about; anything else, never again.
            val canLeave = state.setup.mode == GameMode.FREE && !state.status.finished && state.steps.isNotEmpty()
            if (asking.value && !canLeave) setAsking(false)
        }
    }

    /**
     * A number touched (PLANNING.md §7.3): with a number chosen and an operation held, the step is
     * played, its result chosen in the second's place; with no operation, the choice moves to it;
     * the number chosen touched again lets it go.
     */
    fun touchNumber(place: Int) {
        val kept = game.value ?: return
        val current = kept.state
        if (current.status.finished || asking.value || place !in current.table.indices) return
        if (said.value?.line == TargetLine.ChooseFirst) said.value = null
        val first = chosen.value
        val held = operation.value
        when {
            first == place -> choose(null, null)
            first == null || held == null -> choose(place, null)
            else -> play(kept, TargetStep(first, held, place))
        }
    }

    /**
     * An operation touched: held until the next number is touched, let go when touched again. With
     * no number chosen the line says to choose one first.
     */
    fun touchOperation(touched: Operation) {
        val current = game.value?.state ?: return
        if (current.status.finished || asking.value) return
        if (touched !in Target.rules(current.setup).operations) return
        if (chosen.value == null) {
            say(TargetLine.ChooseFirst)
            return
        }
        choose(chosen.value, touched.takeIf { it != operation.value })
    }

    /** Undo: the last step taken away. */
    fun undo() = change { Target.undo(it) }

    /** Start again: every step taken away; the helps asked stay counted. */
    fun startAgain() = change { Target.startAgain(it) }

    /** Give up: the game ends lost, and its end card shows a shortest way. */
    fun giveUp() = change { Target.giveUp(it) }

    /** The help (PLANNING.md §4.2): the first step of a shortest way from the table, said; counted, never played. */
    fun help() {
        val kept = game.value ?: return
        if (kept.state.status.finished || asking.value) return
        val (counted, help) = Target.help(kept.state)
        game.value = kept.copy(state = counted)
        say(
            when (help) {
                is TargetHelp.Next -> TargetLine.Help(help.equation)
                TargetHelp.Unreachable -> TargetLine.Unreachable
            },
        )
        save(counted)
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
            }?.state as? TargetState ?: return@launch
            choose(null, null)
            said.value = null
            game.value = kept.copy(state = left)
        }
    }

    /**
     * One of the day's levels (PLANNING.md §7.3, §7.5): the day's counted game at [level], begun if
     * it was not, and the level kept as the player's. The one on screen asks nothing.
     */
    fun playLevel(level: Level) {
        val setup = game.value?.state?.setup ?: return
        val date = setup.date ?: return
        if (level == setup.level && !(game.value?.practice ?: false)) return
        open {
            settings.setLevel(GameKind.TARGET, level)
            NextGame(games.dailyGame(GameKind.TARGET, level, date))
        }
    }

    /** "Play it again, as practice": a replay of the day's game at this level. */
    fun playPractice() {
        val setup = game.value?.state?.takeIf { it.status.finished }?.setup ?: return
        val date = setup.date ?: return
        open { NextGame(games.practiceGame(GameKind.TARGET, setup.level, date)) }
    }

    /**
     * "Another one" (PLANNING.md §4.6): the next free game at the level as it is set now. Should
     * another be under way with a step, it is opened with its question.
     */
    fun playAnother() {
        val setup = game.value?.state?.takeIf { it.status.finished }?.setup ?: return
        if (setup.mode != GameMode.FREE) return
        open {
            when (val drawn = games.newFreeGame(GameKind.TARGET, settings.current().level(GameKind.TARGET))) {
                is NewFree.Drawn -> NextGame(drawn.id)
                is NewFree.Tried -> NextGame(drawn.id, askToLeave = true)
            }
        }
    }

    private fun play(kept: Kept, step: TargetStep) {
        when (val play = Target.play(kept.state, step)) {
            is TargetPlay.Refused -> {
                val line = TargetLine.of(play.refusal) ?: return
                say(line, listOf(step.first, step.second))
            }

            is TargetPlay.Accepted -> {
                said.value = null
                game.value = kept.copy(state = play.state)
                // The result stands in the second's place, and is chosen: a chain goes on from it.
                val made = if (step.first < step.second) step.second - 1 else step.second
                if (play.state.status.finished) choose(null, null) else choose(made, null)
                save(play.state)
            }
        }
    }

    /** The game changed by [move], at rest: nothing chosen, nothing said. Nothing done is nothing saved. */
    private fun change(move: (TargetState) -> TargetState) {
        val kept = game.value ?: return
        if (kept.state.status.finished || asking.value) return
        val next = move(kept.state)
        if (next == kept.state) return
        choose(null, null)
        said.value = null
        game.value = kept.copy(state = next)
        save(next)
    }

    /** A move is kept even if the page is left before it is written, and the moves are written in order. */
    private fun save(state: TargetState) {
        viewModelScope.launch {
            withContext(NonCancellable) { saving.withLock { games.save(gameId, state) } }
        }
    }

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

    private fun say(line: TargetLine, places: List<Int> = emptyList()) {
        moments += 1
        said.value = Said(line, moments, places)
    }

    private fun choose(place: Int?, held: Operation?) {
        chosen.value = place
        operation.value = held
        savedState[CHOSEN] = place ?: -1
        savedState[OPERATION] = held?.name
    }

    private fun setAsking(ask: Boolean) {
        asking.value = ask
        savedState[ASKING] = ask
    }

    /** The game as it was read, and whether it is a day's practice replay: the steps do not say it. */
    private data class Kept(val state: TargetState, val practice: Boolean)

    private companion object {
        const val CHOSEN = "chosen"
        const val OPERATION = "operation"
        const val ASKING = "asking"

        fun operationOf(name: String): Operation? = Operation.entries.firstOrNull { it.name == name }
    }
}

/**
 * The day's level still to play nearest to [played] (PLANNING.md §7.5): the levels above it first,
 * the nearest first, then the ones below. A level is still to play when its counted game is not over.
 */
internal fun nearestToPlay(played: Level, counted: List<SavedGame>): Level? {
    val over = counted
        .filter { it.state.setup.kind == GameKind.TARGET && it.state.status.finished }
        .map { it.state.setup.level }
        .toSet()
    val above = Level.entries.filter { it > played }
    val below = Level.entries.filter { it < played }.reversed()
    return (above + below).firstOrNull { it !in over }
}
