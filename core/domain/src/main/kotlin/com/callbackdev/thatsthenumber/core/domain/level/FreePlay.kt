package com.callbackdev.thatsthenumber.core.domain.level

import com.callbackdev.thatsthenumber.core.domain.daily.Puzzles
import com.callbackdev.thatsthenumber.core.model.GameKind
import com.callbackdev.thatsthenumber.core.model.GameMode
import com.callbackdev.thatsthenumber.core.model.GameSetup
import com.callbackdev.thatsthenumber.core.model.Level

/**
 * Free play (PLANNING.md §4.6): as many games as the player likes, at the level chosen, the same
 * puzzles on every phone and in every version until the app is whole (Phase 8).
 *
 * Which game is the n-th is the data's to count (every free game of the kind at the level it holds,
 * begun or ended, left ones included); what the n-th is, is decided here alone: Target's base level
 * from its free order, round and round, everything else from its generator with the free seed.
 */
object FreePlay {
    /** The [n]-th free game of [kind] at [level], counted from 0. */
    fun setup(kind: GameKind, level: Level, n: Int): GameSetup {
        require(n >= 0) { "a free game is counted from 0" }
        return GameSetup(
            kind = kind,
            mode = GameMode.FREE,
            level = level,
            date = null,
            dailyNumber = null,
            puzzle = Puzzles.of(kind, level, GameMode.FREE, n.toLong()),
        )
    }
}
