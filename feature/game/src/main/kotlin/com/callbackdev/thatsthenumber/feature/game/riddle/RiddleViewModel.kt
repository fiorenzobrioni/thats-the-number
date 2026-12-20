package com.callbackdev.thatsthenumber.feature.game.riddle

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.callbackdev.thatsthenumber.core.data.FirstRunRepository
import com.callbackdev.thatsthenumber.core.data.GameRepository
import com.callbackdev.thatsthenumber.core.data.SettingsRepository
import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.riddle.RiddlePlay
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.RiddleState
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
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * One game of the Riddle on screen (PLANNING.md §4.3, §7.4): a number touched on the board or
 * typed on the keypad made into an attempt through the engine, each attempt saved as it is made, a
 * refusal said and costing nothing. What every game's page does alike is [GameModel]'s.
 *
 * The digits typed, the toggle and the numbers crossed out live in [SavedStateHandle], so a page
 * the system took away comes back with them; the numbers crossed out are the page's alone, never
 * stored with the game (PLANNING.md §4.3).
 *
 * The player's first Riddle says its rules as it meets them (PLANNING.md §4.17): whether this one is
 * that is read as the page opens, and the page is drawn once it is known, so its line stands at rest;
 * its end, won or lost, ends them for good.
 */
@HiltViewModel(assistedFactory = RiddleViewModel.Factory::class)
class RiddleViewModel @AssistedInject constructor(
    @Assisted gameId: Long,
    @Assisted askToLeave: Boolean,
    savedState: SavedStateHandle,
    games: GameRepository,
    settings: SettingsRepository,
    private val firstRun: FirstRunRepository,
) : GameModel<RiddleState>(gameId, askToLeave, savedState, games, settings, GameKind.RIDDLE, RiddleState::class.java) {
    @AssistedFactory
    interface Factory {
        fun create(gameId: Long, askToLeave: Boolean): RiddleViewModel
    }

    private val typed = MutableStateFlow(savedState.get<String>(TYPED).orEmpty())
    private val crossOut = MutableStateFlow(savedState.get<Boolean>(CROSS_OUT) ?: false)
    private val crossed = MutableStateFlow(savedState.get<IntArray>(CROSSED)?.toSet().orEmpty())
    private val said = MutableStateFlow<Said<RiddleLine>?>(null)

    /** Whether this Riddle says the first lines; null until it is read. */
    private val teaching = MutableStateFlow<Boolean?>(null)

    init {
        viewModelScope.launch {
            val due = firstRun.riddleLinesDue()
            teaching.value = due
            if (!due) return@launch
            // The first Riddle over, by an attempt or left: its lines are said no more.
            game.first { it?.state?.status?.finished == true }
            firstRun.riddleLinesDone()
        }
    }

    /** The page; null until the game is read. */
    val state: StateFlow<RiddleUiState?> = combine(
        combine(game, typed, crossOut, crossed, teaching) { game, typed, crossOut, crossed, teaching ->
            Hand(game.takeIf { teaching != null }, typed, crossOut, crossed, teaching == true)
        },
        said,
        asking,
        dayToPlay,
        reached,
    ) { hand, said, asking, dayToPlay, milestones ->
        hand.game?.let {
            RiddleUiState.of(
                game = it.state,
                typed = hand.typed,
                crossOut = hand.crossOut,
                crossed = hand.crossed,
                said = said,
                practice = it.practice,
                asking = asking,
                dayToPlay = dayToPlay,
                milestones = milestones,
                teaching = hand.teaching,
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    /**
     * A number touched on the board (PLANNING.md §7.4): played; or, while "Cross out" is on, crossed
     * out or back, which plays nothing. A number the directions rule out, or one tried, is not
     * crossed: the board says it already.
     */
    fun touchNumber(number: Int) {
        val kept = playable() ?: return
        if (crossOut.value) {
            val state = kept.state
            if (number in Riddle.bounds(state) && number !in state.attempts) {
                setCrossed(if (number in crossed.value) crossed.value - number else crossed.value + number)
            }
            return
        }
        attempt(kept, number)
    }

    /** "Cross out", on or off. */
    fun toggleCrossOut() {
        playable() ?: return
        setCrossOut(!crossOut.value)
    }

    /**
     * A digit typed on the keypad, or on a hardware keyboard: three at the most, and never a 0
     * first, so what is typed is always a number of the range.
     */
    fun type(digit: Int) {
        val kept = playable() ?: return
        if (!Riddle.rules(kept.state.setup).typed || digit !in 0..9) return
        val now = typed.value
        if (now.length >= RiddleUiState.DIGITS || (now.isEmpty() && digit == 0)) return
        setTyped(now + digit)
    }

    /** The last digit typed taken away. */
    fun delete() {
        playable() ?: return
        if (typed.value.isNotEmpty()) setTyped(typed.value.dropLast(1))
    }

    /** "Try": the number typed played, once its three digits are there. */
    fun enter() {
        val kept = playable() ?: return
        val number = typed.value.takeIf { it.length == RiddleUiState.DIGITS }?.toIntOrNull() ?: return
        attempt(kept, number)
    }

    override fun atRest() {
        setTyped("")
        setCrossOut(false)
        said.value = null
    }

    private fun attempt(kept: Kept<RiddleState>, number: Int) {
        when (val play = Riddle.play(kept.state, number)) {
            is RiddlePlay.Refused -> {
                val line = RiddleLine.of(play.refusal, number) ?: return
                said.value = Said(line, nextMoment(), listOf(number))
            }

            is RiddlePlay.Accepted -> {
                said.value = null
                setTyped("")
                if (number in crossed.value) setCrossed(crossed.value - number)
                if (play.state.status.finished) setCrossOut(false)
                moved(kept, play.state)
            }
        }
    }

    private fun setTyped(digits: String) {
        typed.value = digits
        savedState[TYPED] = digits
    }

    private fun setCrossOut(on: Boolean) {
        crossOut.value = on
        savedState[CROSS_OUT] = on
    }

    private fun setCrossed(numbers: Set<Int>) {
        crossed.value = numbers
        savedState[CROSSED] = numbers.sorted().toIntArray()
    }

    /** What the hand holds on the way to an attempt, with the game it holds it over. */
    private data class Hand(
        val game: Kept<RiddleState>?,
        val typed: String,
        val crossOut: Boolean,
        val crossed: Set<Int>,
        val teaching: Boolean,
    )

    private companion object {
        const val TYPED = "typed"
        const val CROSS_OUT = "cross_out"
        const val CROSSED = "crossed"
    }
}
