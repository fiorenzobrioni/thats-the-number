package com.callbackdev.thatsthenumber.feature.game.target

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.domain.target.TargetHelp
import com.callbackdev.thatsthenumber.core.domain.target.TargetPlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.Operation
import com.callbackdev.thatsthenumber.core.model.TargetState
import com.callbackdev.thatsthenumber.core.model.TargetStep
import com.callbackdev.thatsthenumber.feature.game.GameModel
import com.callbackdev.thatsthenumber.feature.game.Said
import dagger.assisted.Assisted
import dagger.assisted.AssistedFactory
import dagger.assisted.AssistedInject
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

/**
 * One game of Target on screen (PLANNING.md §4.2, §7.3): the touches made into steps through the
 * engine, every step, undo, start again, help and give up saved as it is made, one after the
 * other, a refusal said and costing nothing. The game is the database's: taken up from its steps,
 * wherever it was left; what every game's page does alike is [GameModel]'s.
 *
 * The number chosen and the operation held live in [SavedStateHandle], so a page the system took
 * away comes back with them.
 */
@HiltViewModel(assistedFactory = TargetViewModel.Factory::class)
class TargetViewModel @AssistedInject constructor(
    @Assisted gameId: Long,
    @Assisted askToLeave: Boolean,
    savedState: SavedStateHandle,
    games: GameRepository,
    settings: SettingsRepository,
) : GameModel<TargetState>(gameId, askToLeave, savedState, games, settings, GameKind.TARGET, TargetState::class.java) {
    @AssistedFactory
    interface Factory {
        fun create(gameId: Long, askToLeave: Boolean): TargetViewModel
    }

    private val chosen = MutableStateFlow(savedState.get<Int>(CHOSEN)?.takeIf { it >= 0 })
    private val operation = MutableStateFlow(savedState.get<String>(OPERATION)?.let(::operationOf))
    private val said = MutableStateFlow<Said<TargetLine>?>(null)

    /**
     * The last touch was a step refused, and nothing was touched since: the guided game says why
     * it cost nothing (PLANNING.md §4.17). The line keeps the refusal; this goes with the next touch.
     */
    private val refused = MutableStateFlow(false)

    /** The page; null until the game is read. */
    val state: StateFlow<TargetUiState?> = combine(
        combine(game, chosen, operation, refused, ::Hand),
        said,
        asking,
        dayToPlay,
        reached,
    ) { hand, said, asking, dayToPlay, milestones ->
        hand.game?.let {
            TargetUiState.of(
                game = it.state,
                chosen = hand.chosen,
                operation = hand.operation,
                said = said,
                practice = it.practice,
                asking = asking,
                dayToPlay = dayToPlay,
                milestones = milestones,
                refused = hand.refused,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /**
     * A number touched (PLANNING.md §7.3): with a number chosen and an operation held, the step is
     * played, its result chosen in the second's place; with no operation, the choice moves to it;
     * the number chosen touched again lets it go.
     */
    fun touchNumber(place: Int) {
        val kept = playable() ?: return
        if (place !in kept.state.table.indices) return
        refused.value = false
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
        val kept = playable() ?: return
        if (touched !in Target.rules(kept.state.setup).operations) return
        refused.value = false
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
        val kept = playable() ?: return
        refused.value = false
        val (counted, help) = Target.help(kept.state)
        say(
            when (help) {
                is TargetHelp.Next -> TargetLine.Help(help.equation)
                TargetHelp.Unreachable -> TargetLine.Unreachable
            },
        )
        moved(kept, counted)
    }

    override fun atRest() {
        choose(null, null)
        said.value = null
        refused.value = false
    }

    private fun play(kept: Kept<TargetState>, step: TargetStep) {
        when (val play = Target.play(kept.state, step)) {
            is TargetPlay.Refused -> {
                val line = TargetLine.of(play.refusal) ?: return
                say(line, listOf(step.first, step.second))
                refused.value = true
            }

            is TargetPlay.Accepted -> {
                said.value = null
                // The result stands in the second's place, and is chosen: a chain goes on from it.
                val made = if (step.first < step.second) step.second - 1 else step.second
                if (play.state.status.finished) choose(null, null) else choose(made, null)
                moved(kept, play.state)
            }
        }
    }

    /** The game changed by [move], at rest: nothing chosen, nothing said. Nothing done is nothing saved. */
    private fun change(move: (TargetState) -> TargetState) {
        val kept = playable() ?: return
        val next = move(kept.state)
        if (next == kept.state) return
        atRest()
        moved(kept, next)
    }

    private fun say(line: TargetLine, places: List<Int> = emptyList()) {
        said.value = Said(line, nextMoment(), places)
    }

    private fun choose(place: Int?, held: Operation?) {
        chosen.value = place
        operation.value = held
        savedState[CHOSEN] = place ?: -1
        savedState[OPERATION] = held?.name
    }

    /** What the hand holds on the way to a step, with the game it holds it over. */
    private data class Hand(
        val game: Kept<TargetState>?,
        val chosen: Int?,
        val operation: Operation?,
        val refused: Boolean,
    )

    private companion object {
        const val CHOSEN = "chosen"
        const val OPERATION = "operation"

        fun operationOf(name: String): Operation? = Operation.entries.firstOrNull { it.name == name }
    }
}
