package com.callbackdev.thatsthenumber.core.domain.game

import com.callbackdev.thatsthenumber.core.domain.riddle.Riddle
import com.callbackdev.thatsthenumber.core.domain.target.Target
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.GameState
import com.callbackdev.thatsthenumber.core.model.RiddleState
import com.callbackdev.thatsthenumber.core.model.TargetState

/**
 * What every game does, whatever its kind (PLANNING.md §4.4): begun, and left. The moves are each
 * game's own ([Target], [Riddle]).
 */
object Games {
    /** A game of [setup]'s kind not yet played. */
    fun start(setup: GameSetup): GameState = when (setup.kind) {
        GameKind.TARGET -> Target.start(setup)
        GameKind.RIDDLE -> Riddle.start(setup)
    }

    /**
     * A free game left (PLANNING.md §4.4, §4.6): ended as lost while under way, counted as missed.
     * A daily is never left; a game with no move gives way instead and leaves no trace.
     */
    fun leave(state: GameState): GameState = when (state) {
        is TargetState -> Target.leave(state)
        is RiddleState -> Riddle.leave(state)
    }
}
